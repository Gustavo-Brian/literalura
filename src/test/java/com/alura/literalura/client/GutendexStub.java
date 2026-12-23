package com.alura.literalura.client;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CountDownLatch;

/** Local fixture shared by the integration tests and the README walkthrough. */
public final class GutendexStub implements AutoCloseable {
    static final String PAGINA = """
            {"count":2,"results":[
              {"id":41,"title":"Mar Azul","languages":["pt","en"],"download_count":7,
               "authors":[{"name":"Lia Mar","birth_year":1900,"death_year":1980}]},
              {"id":42,"title":"Mar Aberto","languages":["en"],"download_count":3,
               "authors":[{"name":"Lia Mar","birth_year":1900,"death_year":1980}]}
            ]}
            """;
    private final HttpServer server;
    volatile String query;

    GutendexStub() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/books/", exchange -> {
            try (exchange) {
                query = exchange.getRequestURI().getRawQuery();
                if ("search=lento".equals(query)) {
                    try {
                        Thread.sleep(500);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
                String resposta = switch (query) {
                    case "search=vazio" -> "{\"results\":[]}";
                    case "search=invalido" -> "{\"results\":null}";
                    case "search=falha" -> "private error details";
                    default -> PAGINA;
                };
                byte[] bytes = resposta.getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.sendResponseHeaders("search=falha".equals(query) ? 503 : 200, bytes.length);
                exchange.getResponseBody().write(bytes);
            }
        });
        server.start();
    }

    URI endpoint() {
        return URI.create("http://127.0.0.1:" + server.getAddress().getPort() + "/books/");
    }

    @Override
    public void close() {
        server.stop(0);
    }

    public static void main(String[] args) throws Exception {
        try (var stub = new GutendexStub()) {
            System.out.println("export GUTENDEX_LOCAL_PORT=" + stub.endpoint().getPort());
            new CountDownLatch(1).await();
        }
    }
}
