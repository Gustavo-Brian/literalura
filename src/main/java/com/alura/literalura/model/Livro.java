package com.alura.literalura.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "livros")
public class Livro {
    @Id
    private Long id;
    private Long gutendexId;
    private String titulo;
    private String idioma;
    private Integer contagemDownload;

    @ManyToMany
    @JoinTable(name = "livro_autores",
            joinColumns = @JoinColumn(name = "livro_id"),
            inverseJoinColumns = @JoinColumn(name = "autor_id"))
    private Set<Autor> autores = new HashSet<>();

    public void adicionarAutor(Autor autor) {
        autores.add(autor);
    }

    public Long getGutendexId() {
        return gutendexId;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getIdioma() {
        return idioma;
    }

    public Integer getContagemDownload() {
        return contagemDownload;
    }
}
