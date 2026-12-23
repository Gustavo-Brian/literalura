package com.alura.literalura.service;

import com.alura.literalura.dto.AutorDTO;
import com.alura.literalura.dto.LivroDTO;
import com.alura.literalura.model.Livro;
import com.alura.literalura.repository.AutorRepository;
import com.alura.literalura.repository.LivroRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
public class LivroService {
    private final LivroRepository livros;
    private final AutorRepository autores;

    public LivroService(LivroRepository livros, AutorRepository autores) {
        this.livros = livros;
        this.autores = autores;
    }

    @Transactional
    public boolean importar(LivroDTO dto) {
        String idioma = dto.idiomas().isEmpty() ? null : dto.idiomas().get(0);
        if (livros.inserir(dto.id(), dto.titulo(), idioma, dto.downloads()) == 0) {
            return false;
        }
        Livro livro = livros.findByGutendexId(dto.id());
        // Acquire shared author keys in the same order across concurrent imports.
        for (AutorDTO autor : dto.autores().stream().distinct().sorted(ORDEM).toList()) {
            autores.inserir(autor.nome(), autor.nascimento(), autor.morte());
            livro.adicionarAutor(autores.findByNomeAndAnoNascimentoAndAnoMorte(
                    autor.nome(), autor.nascimento(), autor.morte()));
        }
        return true;
    }

    private static final Comparator<AutorDTO> ORDEM = Comparator.comparing(AutorDTO::nome)
            .thenComparing(AutorDTO::nascimento, Comparator.nullsLast(Integer::compareTo))
            .thenComparing(AutorDTO::morte, Comparator.nullsLast(Integer::compareTo));

    public List<Livro> listarTodosLivros() {
        return livros.findAllByOrderByTituloAscGutendexIdAsc();
    }

    public List<Livro> listarLivrosPorIdioma(String idioma) {
        return livros.findByIdiomaOrderByTituloAscGutendexIdAsc(idioma);
    }
}
