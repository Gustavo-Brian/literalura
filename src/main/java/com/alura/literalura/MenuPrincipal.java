package com.alura.literalura;

import com.alura.literalura.client.FalhaGutendex;
import com.alura.literalura.client.GutendexCliente;
import com.alura.literalura.dto.LivroDTO;
import com.alura.literalura.model.Autor;
import com.alura.literalura.model.Livro;
import com.alura.literalura.service.AutorService;
import com.alura.literalura.service.LivroService;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.TransactionException;

import java.io.PrintStream;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import java.util.stream.Collectors;

@Component
public class MenuPrincipal {
    private static final String MENU = """

            Literalura
            1. Buscar no Gutendex e escolher um livro para salvar
            2. Listar livros registrados
            3. Listar autores registrados
            4. Listar autores vivos em um ano
            5. Listar livros por idioma
            0. Sair
            Escolha uma opção:\s""";

    private final LivroService livros;
    private final AutorService autores;
    private final GutendexCliente cliente;

    public MenuPrincipal(LivroService livros, AutorService autores, GutendexCliente cliente) {
        this.livros = livros;
        this.autores = autores;
        this.cliente = cliente;
    }

    public void executar(Scanner entrada, PrintStream saida, PrintStream erros) {
        while (true) {
            saida.print(MENU);
            if (!entrada.hasNextLine()) {
                return;
            }
            try {
                switch (entrada.nextLine().strip()) {
                    case "0" -> { return; }
                    case "1" -> buscar(entrada, saida);
                    case "2" -> mostrarLivros(livros.listarTodosLivros(), saida);
                    case "3" -> mostrarAutores(autores.listarTodosAutores(), saida);
                    case "4" -> {
                        saida.print("Ano (-9999 a 9999): ");
                        String ano = ler(entrada);
                        if (ano.matches("-?[0-9]{1,4}")) {
                            mostrarAutores(autores.listarAutoresVivosEmAno(Integer.parseInt(ano)), saida);
                        } else {
                            saida.println("Ano inválido.");
                        }
                    }
                    case "5" -> {
                        saida.print("Idioma (ex. pt): ");
                        String idioma = ler(entrada);
                        if (idioma.matches("[a-zA-Z]{2,3}")) {
                            mostrarLivros(livros.listarLivrosPorIdioma(idioma.toLowerCase(Locale.ROOT)), saida);
                        } else {
                            saida.println("Idioma inválido.");
                        }
                    }
                    default -> saida.println("Opção inválida.");
                }
            } catch (FalhaGutendex e) {
                erros.println(e.getMessage());
            } catch (DataAccessException | TransactionException e) {
                erros.println("Falha no banco. Verifique o PostgreSQL e consulte o catálogo antes de repetir.");
            }
        }
    }

    private void buscar(Scanner entrada, PrintStream saida) {
        saida.print("Título ou autor (até 200 caracteres): ");
        String termo = ler(entrada);
        if (termo.isBlank() || termo.length() > 200 || termo.matches("(?s).*[\\p{Cc}\\p{Cf}].*")) {
            saida.println("Busca inválida.");
            return;
        }
        List<LivroDTO> resultados = cliente.buscar(termo);
        if (resultados.isEmpty()) {
            saida.println("Nenhum livro encontrado.");
            return;
        }
        for (int i = 0; i < resultados.size(); i++) {
            LivroDTO livro = resultados.get(i);
            String nomes = livro.autores().stream().map(a -> a.nome()).distinct().collect(Collectors.joining(", "));
            saida.printf("%d. #%d %s — %s [%s]%n", i + 1, livro.id(), livro.titulo(), nomes,
                    String.join(", ", livro.idiomas()));
        }
        saida.print("Número para salvar no catálogo local (0 cancela): ");
        String escolha = ler(entrada);
        if (escolha.equals("0") || escolha.isEmpty()) {
            return;
        }
        if (!escolha.matches("[1-9][0-9]?") || Integer.parseInt(escolha) > resultados.size()) {
            saida.println("Seleção inválida. Nada foi salvo.");
            return;
        }
        LivroDTO livro = resultados.get(Integer.parseInt(escolha) - 1);
        saida.println(livros.importar(livro) ? "Livro salvo." : "Livro já registrado.");
    }

    private static String ler(Scanner entrada) {
        return entrada.hasNextLine() ? entrada.nextLine().strip() : "";
    }

    private static void mostrarLivros(List<Livro> lista, PrintStream saida) {
        if (lista.isEmpty()) {
            saida.println("Nenhum livro registrado para esta consulta.");
        }
        for (Livro livro : lista) {
            saida.printf("#%d %s [%s] — %d downloads%n", livro.getGutendexId(), livro.getTitulo(),
                    livro.getIdioma() == null ? "?" : livro.getIdioma(), livro.getContagemDownload());
        }
    }

    private static void mostrarAutores(List<Autor> lista, PrintStream saida) {
        if (lista.isEmpty()) {
            saida.println("Nenhum autor registrado para esta consulta.");
        }
        for (Autor autor : lista) {
            saida.printf("%s (%s – %s)%n", autor.getNome(),
                    autor.getAnoNascimento() == null ? "?" : autor.getAnoNascimento(),
                    autor.getAnoMorte() == null ? "?" : autor.getAnoMorte());
        }
    }
}
