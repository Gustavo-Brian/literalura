package com.alura.literalura.repository;

import com.alura.literalura.model.Livro;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

import java.util.List;

public interface LivroRepository extends Repository<Livro, Long> {
    @Modifying
    @Query(nativeQuery = true, value = """
            INSERT INTO livros (gutendex_id, titulo, idioma, contagem_download)
            VALUES (:id, :titulo, :idioma, :downloads)
            ON CONFLICT (gutendex_id) DO NOTHING
            """)
    int inserir(long id, String titulo, String idioma, int downloads);

    Livro findByGutendexId(long gutendexId);

    List<Livro> findAllByOrderByTituloAscGutendexIdAsc();

    List<Livro> findByIdiomaOrderByTituloAscGutendexIdAsc(String idioma);
}
