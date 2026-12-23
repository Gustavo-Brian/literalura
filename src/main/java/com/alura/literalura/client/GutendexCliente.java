package com.alura.literalura.client;

import com.alura.literalura.dto.LivroDTO;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.MapperFeature;
import tools.jackson.databind.cfg.CoercionAction;
import tools.jackson.databind.cfg.CoercionInputShape;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.type.LogicalType;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;

@Component
public class GutendexCliente {
    private static final int MAX_BYTES = 2 * 1024 * 1024;
    private static final String INVALIDA = "Resposta inválida do Gutendex. Tente outra busca.";
    private static final JsonMapper JSON = JsonMapper.builder()
            .disable(MapperFeature.ALLOW_COERCION_OF_SCALARS)
            .disable(DeserializationFeature.ACCEPT_FLOAT_AS_INT, DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .enable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES, DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
            .withCoercionConfig(LogicalType.Textual, config -> config
                    .setCoercion(CoercionInputShape.Integer, CoercionAction.Fail)
                    .setCoercion(CoercionInputShape.Float, CoercionAction.Fail)
                    .setCoercion(CoercionInputShape.Boolean, CoercionAction.Fail))
            .build();

    private final URI endpoint;
    private final int timeoutMs;

    public GutendexCliente() {
        this(endpointConfigurado(), 15000);
    }

    private static URI endpointConfigurado() {
        String port = System.getenv("GUTENDEX_LOCAL_PORT");
        if (port == null) {
            return URI.create("https://gutendex.com/books/");
        }
        return URI.create("http://127.0.0.1:" + Integer.parseInt(port) + "/books/");
    }

    GutendexCliente(URI endpoint, int timeoutMs) {
        this.endpoint = endpoint;
        this.timeoutMs = timeoutMs;
    }

    public List<LivroDTO> buscar(String termo) {
        String busca = URLEncoder.encode(termo, StandardCharsets.UTF_8).replace("+", "%20");
        try {
            var conexao = (HttpURLConnection) URI.create(endpoint + "?search=" + busca).toURL().openConnection();
            conexao.setConnectTimeout(5000);
            conexao.setReadTimeout(timeoutMs);
            conexao.setInstanceFollowRedirects(false);
            conexao.setRequestProperty("Accept", "application/json");
            conexao.setRequestProperty("User-Agent", "Literalura (+https://github.com/Gustavo-Brian/literalura)");
            try {
                int status = conexao.getResponseCode();
                if (status != 200) {
                    throw new FalhaGutendex("Gutendex retornou HTTP " + status + ". Tente mais tarde.", null);
                }
                try (var corpo = conexao.getInputStream()) {
                    return lerPagina(corpo.readNBytes(MAX_BYTES + 1));
                }
            } finally {
                conexao.disconnect();
            }
        } catch (SocketTimeoutException e) {
            throw new FalhaGutendex("Tempo de espera do Gutendex esgotado. Tente mais tarde.", e);
        } catch (IOException e) {
            throw new FalhaGutendex("Gutendex indisponível. Verifique a conexão.", e);
        }
    }

    static List<LivroDTO> lerPagina(byte[] corpo) {
        if (corpo.length > MAX_BYTES) {
            throw new FalhaGutendex(INVALIDA, null);
        }
        try {
            Pagina pagina = JSON.readValue(corpo, Pagina.class);
            if (pagina == null || pagina.results == null || pagina.results.size() > 32
                    || pagina.results.stream().anyMatch(Objects::isNull)) {
                throw new FalhaGutendex(INVALIDA, null);
            }
            return pagina.results;
        } catch (JacksonException e) {
            throw new FalhaGutendex(INVALIDA, e);
        }
    }

    private record Pagina(List<LivroDTO> results) {}
}
