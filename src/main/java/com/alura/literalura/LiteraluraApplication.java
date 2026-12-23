package com.alura.literalura;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

import java.nio.charset.StandardCharsets;
import java.util.Scanner;

@SpringBootApplication
public class LiteraluraApplication {

    public static void main(String[] args) {
        if (missing("DB_USER") || missing("DB_PASSWORD")) {
            System.err.println("Defina DB_USER e DB_PASSWORD para o PostgreSQL local.");
            System.exit(1);
        }
        if (!validPort("DB_PORT") || !validPort("GUTENDEX_LOCAL_PORT")) {
            System.err.println("DB_PORT e GUTENDEX_LOCAL_PORT devem estar entre 1 e 65535.");
            System.exit(1);
        }

        ConfigurableApplicationContext context;
        try {
            context = SpringApplication.run(LiteraluraApplication.class, args);
        } catch (RuntimeException e) {
            System.err.println("Falha ao iniciar. Verifique o PostgreSQL, DB_PORT, credenciais e esquema.");
            System.exit(1);
            return;
        }
        try (context) {
            Scanner entrada = new Scanner(System.in, StandardCharsets.UTF_8);
            context.getBean(MenuPrincipal.class).executar(entrada, System.out, System.err);
        } catch (RuntimeException e) {
            System.err.println("Erro inesperado. Reinicie e confira o catálogo.");
            System.exit(1);
        }
    }

    private static boolean missing(String key) {
        return System.getenv(key) == null || System.getenv(key).isBlank();
    }

    private static boolean validPort(String key) {
        String port = System.getenv(key);
        return port == null || (port.matches("[1-9][0-9]{0,4}") && Integer.parseInt(port) <= 65535);
    }
}
