package com.alura.literalura.client;

public class FalhaGutendex extends RuntimeException {
    FalhaGutendex(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
