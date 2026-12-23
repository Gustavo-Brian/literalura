package com.alura.literalura.repository;

import com.alura.literalura.model.Autor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

import java.util.List;

public interface AutorRepository extends Repository<Autor, Long> {
    @Modifying
    @Query(nativeQuery = true, value = """
            INSERT INTO autores (nome, ano_nascimento, ano_morte)
            VALUES (:nome, :nascimento, :morte)
            ON CONFLICT (nome, ano_nascimento, ano_morte) DO NOTHING
            """)
    void inserir(String nome, Integer nascimento, Integer morte);

    Autor findByNomeAndAnoNascimentoAndAnoMorte(String nome, Integer nascimento, Integer morte);

    List<Autor> findAllByOrderByNomeAscIdAsc();

    @Query("""
            SELECT a FROM Autor a WHERE a.anoNascimento <= :ano
            AND (a.anoMorte IS NULL OR a.anoMorte >= :ano)
            ORDER BY a.nome, a.id
            """)
    List<Autor> findAutoresVivosEmAno(int ano);
}
