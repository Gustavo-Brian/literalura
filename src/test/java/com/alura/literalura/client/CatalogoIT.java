package com.alura.literalura.client;

import com.alura.literalura.MenuPrincipal;
import com.alura.literalura.dto.AutorDTO;
import com.alura.literalura.dto.LivroDTO;
import com.alura.literalura.model.Autor;
import com.alura.literalura.model.Livro;
import com.alura.literalura.service.AutorService;
import com.alura.literalura.service.LivroService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Scanner;
import java.util.UUID;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
class CatalogoIT {
    @Autowired LivroService livros;
    @Autowired AutorService autores;
    @Autowired JdbcTemplate sql;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry props) {
        String schema = "it_" + UUID.randomUUID().toString().replace("-", "");
        int port = Integer.parseInt(System.getenv().getOrDefault("TEST_DB_PORT", "5432"));
        String senha = System.getenv("TEST_DB_PASSWORD");
        if (senha == null || senha.isBlank()) {
            throw new IllegalStateException("Set TEST_DB_PASSWORD for the isolated literalura_test database");
        }
        props.add("spring.datasource.url", () -> "jdbc:postgresql://127.0.0.1:" + port
                + "/literalura_test?currentSchema=" + schema);
        props.add("spring.datasource.username", () -> "literalura_test");
        props.add("spring.datasource.password", () -> senha);
        props.add("spring.flyway.schemas", () -> schema);
    }

    @Test
    void menuImportsOneSelectionAndRecoversFromFailures() throws Exception {
        try (var stub = new GutendexStub()) {
            var menu = new MenuPrincipal(livros, autores, new GutendexCliente(stub.endpoint(), 3000));
            var out = new ByteArrayOutputStream();
            var err = new ByteArrayOutputStream();
            var input = new Scanner("x\n1\n  \n4\nabc\n5\n123\n1\nMar\n0\n1\nMar\n9\n"
                    + "1\nMar\n1\n1\nMar\n1\n1\nfalha\n1\ninvalido\n1\nvazio\n2\n3\n4\n1950\n5\n PT \n1\nMar\n");
            menu.executar(input, stream(out), stream(err));
            assertThat(out.toString(StandardCharsets.UTF_8))
                    .contains("Opção inválida", "Busca inválida", "Ano inválido", "Idioma inválido", "Seleção inválida")
                    .containsOnlyOnce("Livro salvo.").containsOnlyOnce("Livro já registrado.")
                    .containsOnlyOnce("Nenhum livro encontrado.").contains("#41 Mar Azul [pt] — 7 downloads",
                            "Lia Mar (1900 – 1980)");
            assertThat(err.toString(StandardCharsets.UTF_8)).contains("HTTP 503", "Resposta inválida")
                    .doesNotContain("private error details");
            assertThat(livros.listarLivrosPorIdioma("pt")).extracting(Livro::getGutendexId).contains(41L);
            assertThat(livros.listarTodosLivros()).extracting(Livro::getGutendexId).doesNotContain(42L);
        }
    }

    private static PrintStream stream(ByteArrayOutputStream target) {
        return new PrintStream(target, true, StandardCharsets.UTF_8);
    }

    @Test
    void reusesNullableAuthorsButSeparatesNamesakesAndDifferentBookIds() {
        var autor = new AutorDTO("Eva", 1800, null);
        var outro = new AutorDTO("Eva", 1850, 1900);
        var semDatas = new AutorDTO("Eli", null, null);
        livros.importar(livro(51, autor, autor, outro, semDatas));
        livros.importar(livro(52, autor, semDatas));
        assertThat(sql.queryForObject("SELECT count(*) FROM autores WHERE nome IN ('Eva','Eli')", Integer.class))
                .isEqualTo(3);
        assertThat(sql.queryForObject("""
                SELECT count(*) FROM livro_autores la JOIN livros l ON la.livro_id=l.id
                WHERE l.gutendex_id IN (51,52)
                """, Integer.class)).isEqualTo(5);
        assertThat(autores.listarAutoresVivosEmAno(1850)).filteredOn(a -> a.getNome().equals("Eva")).hasSize(2);
        assertThat(autores.listarAutoresVivosEmAno(1900)).filteredOn(a -> a.getNome().equals("Eva")).hasSize(2);
        assertThat(autores.listarAutoresVivosEmAno(1901)).filteredOn(a -> a.getNome().equals("Eva")).hasSize(1);
        assertThat(autores.listarAutoresVivosEmAno(1799)).extracting(Autor::getNome).doesNotContain("Eva", "Eli");
    }

    @Test
    void duplicateDoesNotReplaceExistingMetadataOrAddAuthors() {
        assertThat(livros.importar(livro(61))).isTrue();
        assertThat(livros.importar(new LivroDTO(61, "Outra edição", List.of(new AutorDTO("Nina", null, null)),
                List.of("fr"), 5))).isFalse();
        assertThat(autores.listarTodosAutores()).extracting(Autor::getNome).doesNotContain("Nina");
        assertThat(livros.listarTodosLivros()).filteredOn(l -> l.getGutendexId() == 61)
                .singleElement().satisfies(l -> {
                    assertThat(l.getTitulo()).isEqualTo("Céu");
                    assertThat(l.getIdioma()).isNull();
                    assertThat(l.getContagemDownload()).isZero();
                });
    }

    @Test
    void rollsBackBookAndFirstAuthorOnSecondAuthorFailure() {
        sql.execute("ALTER TABLE autores ADD CONSTRAINT test_failure CHECK (nome <> 'Z-Fail')");
        assertThrows(DataIntegrityViolationException.class, () -> livros.importar(livro(71,
                new AutorDTO("A-First", null, null), new AutorDTO("Z-Fail", null, null))));
        assertThat(livros.listarTodosLivros()).extracting(Livro::getGutendexId).doesNotContain(71L);
        assertThat(autores.listarTodosAutores()).extracting(Autor::getNome).doesNotContain("A-First");
    }

    @Test
    void concurrentImportsCommitOnlyOnce() throws Exception {
        var pool = Executors.newFixedThreadPool(2);
        var inicio = new CyclicBarrier(2);
        try {
            var dto = livro(81, new AutorDTO("Sol", null, null));
            java.util.concurrent.Callable<Boolean> task = () -> {
                inicio.await(5, TimeUnit.SECONDS);
                return livros.importar(dto);
            };
            var left = pool.submit(task);
            var right = pool.submit(task);
            assertThat(List.of(left.get(10, TimeUnit.SECONDS), right.get(10, TimeUnit.SECONDS)))
                    .containsExactlyInAnyOrder(true, false);
            assertThat(autores.listarTodosAutores()).filteredOn(a -> a.getNome().equals("Sol")).hasSize(1);
        } finally {
            pool.shutdownNow();
        }
    }

    private static LivroDTO livro(long id, AutorDTO... autores) {
        return new LivroDTO(id, "Céu", List.of(autores), List.of(), 0);
    }
}
