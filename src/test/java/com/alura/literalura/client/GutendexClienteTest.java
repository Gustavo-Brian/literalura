package com.alura.literalura.client;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class GutendexClienteTest {
    @ParameterizedTest
    @ValueSource(strings = {"", "null", "{}", "[]", "{", "{\"results\":{}}", "{\"results\":[null]}",
            "{\"results\":[]} null", "{\"results\":[{}]}"})
    void rejectsInvalidPages(String json) {
        assertThrows(FalhaGutendex.class, () -> GutendexCliente.lerPagina(json.getBytes(StandardCharsets.UTF_8)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"\"id\":0", "\"id\":\"1\"", "\"id\":0.5", "\"title\":true", "\"title\":\" \"",
            "\"title\":\"\\u001b[31m\"", "\"languages\":null", "\"languages\":[\"pt-br\"]",
            "\"authors\":[null]", "\"authors\":[{\"name\":\"A\",\"birth_year\":20,\"death_year\":10}]",
            "\"download_count\":-1", "\"download_count\":null"})
    void rejectsInvalidBook(String campo) {
        String key = campo.substring(0, campo.indexOf(':'));
        String valid = "{\"title\":\"Mar\",\"id\":1,\"languages\":[],\"authors\":[],\"download_count\":1}";
        String book = valid.replaceFirst(key + ":[^,}]+", java.util.regex.Matcher.quoteReplacement(campo));
        assertThrows(FalhaGutendex.class, () -> GutendexCliente.lerPagina(
                ("{\"results\":[" + book + "]}").getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    void rejectsMissingDownloads() {
        String json = """
                {"results":[{"id":1,"title":"Mar","languages":[],"authors":[]}]}
                """;
        assertThrows(FalhaGutendex.class, () -> GutendexCliente.lerPagina(json.getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    void boundsBodyBeforeParsing() {
        assertThrows(FalhaGutendex.class, () -> GutendexCliente.lerPagina(new byte[2_097_153]));
    }

    @Test
    void acceptsMissingDatesAndEmptyLists() {
        String page = """
                {"results":[{"id":9,"title":"Mar\\r\\nAzul","authors":[{"name":"Lia"}],
                             "languages":[],"download_count":0,"extra":true}]}
                """;
        var livro = GutendexCliente.lerPagina(page.getBytes(StandardCharsets.UTF_8)).get(0);
        assertEquals("Mar Azul", livro.titulo());
        assertNull(livro.autores().get(0).nascimento());
        assertTrue(livro.idiomas().isEmpty());
    }
}
