package com.alura.literalura.service;

import com.alura.literalura.model.Autor;
import com.alura.literalura.repository.AutorRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AutorService {
    private final AutorRepository autores;

    public AutorService(AutorRepository autores) {
        this.autores = autores;
    }

    public List<Autor> listarTodosAutores() {
        return autores.findAllByOrderByNomeAscIdAsc();
    }

    public List<Autor> listarAutoresVivosEmAno(int ano) {
        return autores.findAutoresVivosEmAno(ano);
    }
}
