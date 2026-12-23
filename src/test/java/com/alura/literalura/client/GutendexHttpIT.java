package com.alura.literalura.client;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GutendexHttpIT {
    @Test
    void encodesOneQueryParameterAndReadsResults() throws Exception {
        try (var stub = new GutendexStub()) {
            var livros = new GutendexCliente(stub.endpoint(), 3000).buscar("Ação & C++?#");
            assertEquals("search=A%C3%A7%C3%A3o%20%26%20C%2B%2B%3F%23", stub.query);
            assertEquals(2, livros.size());
            assertEquals(41, livros.get(0).id());
            assertEquals("Lia Mar", livros.get(0).autores().get(0).nome());
        }
    }

    @Test
    void timesOutOnSlowResponse() throws Exception {
        try (var stub = new GutendexStub()) {
            var cliente = new GutendexCliente(stub.endpoint(), 100);
            var erro = assertThrows(FalhaGutendex.class, () -> cliente.buscar("lento"));
            assertTrue(erro.getMessage().contains("esgotado"));
        }
    }

    @Test
    void reportsUnavailableServer() throws Exception {
        GutendexCliente cliente;
        try (var stub = new GutendexStub()) {
            cliente = new GutendexCliente(stub.endpoint(), 1000);
        }
        var erro = assertThrows(FalhaGutendex.class, () -> cliente.buscar("mar"));
        assertTrue(erro.getMessage().contains("indisponível"));
    }
}
