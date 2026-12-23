package com.alura.literalura.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Locale;

public record LivroDTO(long id,
                       @JsonProperty("title") String titulo,
                       @JsonProperty("authors") List<AutorDTO> autores,
                       @JsonProperty("languages") List<String> idiomas,
                       @JsonProperty(value = "download_count", required = true) int downloads) {
    public LivroDTO {
        titulo = texto(titulo, 2000);
        if (id <= 0 || downloads < 0 || autores == null || autores.size() > 100
                || idiomas == null || idiomas.stream().anyMatch(i -> i == null || !i.matches("[a-zA-Z]{2,3}"))) {
            throw new IllegalArgumentException("Dados do livro inválidos");
        }
        autores = List.copyOf(autores);
        idiomas = idiomas.stream().map(i -> i.toLowerCase(Locale.ROOT)).toList();
    }

    static String texto(String valor, int limite) {
        if (valor == null || valor.isBlank() || valor.length() > limite) {
            throw new IllegalArgumentException("Texto inválido");
        }
        String linha = valor.replaceAll("[\\r\\n\\t]+", " ").strip();
        if (linha.matches("(?s).*[\\p{Cc}\\p{Cf}\\p{Zl}\\p{Zp}].*")) {
            throw new IllegalArgumentException("Caractere de controle");
        }
        return linha;
    }
}
