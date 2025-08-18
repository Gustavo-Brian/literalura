package com.alura.literalura.client;

import com.alura.literalura.dto.LivroDTO;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;

@Component
public class GutendexCliente {

    private static final String API_URL = "https://gutendex.com/books/";
    private final HttpClient cliente;
    private final ObjectMapper objectMapper;

    public GutendexCliente() {
        this.cliente = HttpClient.newHttpClient();
        this.objectMapper = new ObjectMapper();
    }

    public List<LivroDTO> buscarLivrosPorTitulo(String titulo) {
        String url = API_URL + "?search=" + titulo.replace(" ", "%20");
        HttpRequest requisicao = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        try {
            HttpResponse<String> resposta = cliente.send(requisicao, HttpResponse.BodyHandlers.ofString());
            JsonNode rootNode = objectMapper.readTree(resposta.body());
            JsonNode resultados = rootNode.path("results");
            List<LivroDTO> livros = new ArrayList<>();
            for (JsonNode livroNode : resultados) {
                livros.add(objectMapper.treeToValue(livroNode, LivroDTO.class));
            }
            return livros;
        } catch (Exception e) {
            System.err.println("Erro ao buscar livros na API: " + e.getMessage());
            return new ArrayList<>();
        }
    }
}