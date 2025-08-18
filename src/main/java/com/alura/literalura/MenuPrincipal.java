package com.alura.literalura;

import com.alura.literalura.client.GutendexCliente;
import com.alura.literalura.dto.LivroDTO;
import com.alura.literalura.model.Autor;
import com.alura.literalura.model.Livro;
import com.alura.literalura.service.AutorService;
import com.alura.literalura.service.LivroService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

@Component
public class MenuPrincipal implements CommandLineRunner {

    @Autowired
    private LivroService livroService;

    @Autowired
    private AutorService autorService;

    @Autowired
    private GutendexCliente gutendexCliente;

    @Override
    public void run(String... args) throws Exception {
        Scanner scanner = new Scanner(System.in);
        int opcao = -1;

        while (opcao != 0) {
            System.out.println("\n--- MENU ---");
            System.out.println("1. Buscar livro por título (da API e salvar no banco)");
            System.out.println("2. Listar livros registrados");
            System.out.println("3. Listar autores registrados");
            System.out.println("4. Listar autores vivos em um determinado ano");
            System.out.println("5. Listar livros em um determinado idioma");
            System.out.println("0. Sair");
            System.out.print("Escolha uma opção: ");

            try {
                opcao = scanner.nextInt();
                scanner.nextLine();
            } catch (java.util.InputMismatchException e) {
                System.out.println("Entrada inválida. Por favor, digite um número.");
                scanner.nextLine();
                continue;
            }

            switch (opcao) {
                case 1:
                    System.out.print("Digite o título do livro: ");
                    String titulo = scanner.nextLine();
                    List<LivroDTO> livrosEncontrados = gutendexCliente.buscarLivrosPorTitulo(titulo);
                    if (!livrosEncontrados.isEmpty()) {
                        livrosEncontrados.forEach(dto -> {
                            Livro livro = new Livro();
                            livro.setTitulo(dto.getTitulo());
                            if (!dto.getIdiomas().isEmpty()) {
                                livro.setIdioma(dto.getIdiomas().get(0));
                            }
                            livro.setContagemDownload(dto.getContagemDownload());

                            List<Autor> autores = dto.getAutores().stream()
                                    .map(autorDTO -> {
                                        Autor autor = new Autor();
                                        autor.setNome(autorDTO.getNome());
                                        autor.setAnoNascimento(autorDTO.getAnoNascimento());
                                        autor.setAnoMorte(autorDTO.getAnoMorte());
                                        return autor;
                                    })
                                    .collect(Collectors.toList());

                            livro.setAutores(autores);
                            livroService.salvarLivro(livro);
                        });
                        System.out.println("Livros salvos com sucesso!");
                    } else {
                        System.out.println("Nenhum livro encontrado.");
                    }
                    break;
                case 2:
                    System.out.println("\n--- Livros Registrados ---");
                    livroService.listarTodosLivros().forEach(livro -> System.out.println("Título: " + livro.getTitulo()));
                    break;
                case 3:
                    System.out.println("\n--- Autores Registrados ---");
                    autorService.listarTodosAutores().forEach(autor -> System.out.println("Nome: " + autor.getNome()));
                    break;
                case 4:
                    System.out.print("Digite o ano: ");
                    try {
                        int ano = scanner.nextInt();
                        scanner.nextLine();
                        System.out.println("\n--- Autores Vivos em " + ano + " ---");
                        autorService.listarAutoresVivosEmAno(ano).forEach(autor -> System.out.println("Nome: " + autor.getNome()));
                    } catch (java.util.InputMismatchException e) {
                        System.out.println("Entrada inválida. Por favor, digite um ano válido.");
                        scanner.nextLine();
                    }
                    break;
                case 5:
                    System.out.print("Digite o idioma: ");
                    String idioma = scanner.nextLine();
                    System.out.println("\n--- Livros em " + idioma + " ---");
                    livroService.listarLivrosPorIdioma(idioma).forEach(livro -> System.out.println("Título: " + livro.getTitulo()));
                    break;
                case 0:
                    System.out.println("Saindo...");
                    break;
                default:
                    System.out.println("Opção inválida.");
            }
        }
        scanner.close();
    }
}