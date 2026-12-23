CREATE TABLE livros (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    gutendex_id bigint NOT NULL UNIQUE CHECK (gutendex_id > 0),
    titulo varchar(2000) NOT NULL CHECK (btrim(titulo) <> ''),
    idioma varchar(3) CHECK (idioma ~ '^[a-z]{2,3}$'),
    contagem_download integer NOT NULL CHECK (contagem_download >= 0)
);

CREATE TABLE autores (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nome varchar(400) NOT NULL CHECK (btrim(nome) <> ''),
    ano_nascimento integer,
    ano_morte integer,
    CHECK (ano_nascimento <= ano_morte),
    UNIQUE NULLS NOT DISTINCT (nome, ano_nascimento, ano_morte)
);

CREATE TABLE livro_autores (
    livro_id bigint REFERENCES livros(id),
    autor_id bigint REFERENCES autores(id),
    PRIMARY KEY (livro_id, autor_id)
);
