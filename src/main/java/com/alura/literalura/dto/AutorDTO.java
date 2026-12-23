package com.alura.literalura.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AutorDTO(@JsonProperty("name") String nome,
                       @JsonProperty("birth_year") Integer nascimento,
                       @JsonProperty("death_year") Integer morte) {
    public AutorDTO {
        nome = LivroDTO.texto(nome, 400);
        if (nascimento != null && morte != null && nascimento > morte) {
            throw new IllegalArgumentException("Datas inconsistentes");
        }
    }
}
