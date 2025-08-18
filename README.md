# Literalura - Catálogo de Livros e Autores

Este projeto é uma aplicação de linha de comando em **Spring Boot** para catalogar livros e autores, consumindo a API pública **Gutendex** e salvando os dados em um banco de dados **PostgreSQL**.

---

## 🚀 Tecnologias Utilizadas
- Java 17
- Spring Boot
- Spring Data JPA
- PostgreSQL
- Jackson (com.fasterxml.jackson.core)

---

## 📋 Pré-requisitos
Antes de executar a aplicação, certifique-se de ter o seguinte instalado e configurado em sua máquina:

- Java Development Kit (JDK) 17 ou superior
- Maven (gerenciador de dependências do projeto)
- PostgreSQL (servidor de banco de dados)

---

## 🗄️ Configuração do Banco de Dados
Para que a aplicação funcione corretamente, você precisa criar o banco de dados e as tabelas correspondentes.  
Execute os seguintes comandos SQL no seu terminal ou em um cliente de banco de dados (como `psql`):

  ```sql
  -- Criar o banco de dados
  CREATE DATABASE gutendex_db;
  
  -- Conectar ao banco de dados gutendex_db
  \c gutendex_db;
  
  -- Tabela para os autores
  CREATE TABLE autores (
      id SERIAL PRIMARY KEY,
      nome VARCHAR(255) NOT NULL,
      ano_nascimento INT,
      ano_morte INT
  );
  
  -- Tabela para os livros
  CREATE TABLE livros (
      id SERIAL PRIMARY KEY,
      titulo VARCHAR(255) NOT NULL,
      idioma VARCHAR(10),
      contagem_download INT
  );
  
  -- Tabela de relacionamento entre livros e autores (N:M)
  CREATE TABLE livro_autores (
      livro_id INT NOT NULL,
      autor_id INT NOT NULL,
      PRIMARY KEY (livro_id, autor_id),
      FOREIGN KEY (livro_id) REFERENCES livros(id) ON DELETE CASCADE,
      FOREIGN KEY (autor_id) REFERENCES autores(id) ON DELETE CASCADE
  );
```
⚠️ **Atenção:**  
Lembre-se de ajustar as credenciais do banco de dados no arquivo:  
`src/main/resources/application.properties` para as suas informações de usuário e senha do PostgreSQL.

---

## ▶️ Como Executar o Projeto

1. **Clone o repositório** (se estiver em um, ou apenas navegue até a pasta do projeto):

   ```bash
   git clone https://github.com/seu-usuario/literalura.git
   cd literalura
   ```

2. **Compile o projeto com o Maven**
   
   ```bash
   mvn clean install

3. **Rode o projeto:**

   ```bash
   mvn spring-boot:run

## 📖 Como Usar a Aplicação

Após a inicialização, você terá as seguintes opções no menu:

1. **Buscar livro por título**  
   - Digite o título de um livro (ou parte dele).  
   - A aplicação irá buscar na API Gutendex, exibir os resultados e salvá-los no banco de dados.

2. **Listar livros registrados**  
   - Exibe todos os livros que já foram salvos no seu banco de dados.

3. **Listar autores registrados**  
   - Exibe todos os autores que foram salvos no banco de dados.

4. **Listar autores vivos em um determinado ano**  
   - Digite um ano para ver quais autores no seu banco de dados estavam vivos nesse período.

5. **Listar livros em um determinado idioma**  
   - Digite um idioma (ex: `en` para inglês, `pt` para português) para filtrar os livros salvos.

0. **Sair**  
   - Encerra a aplicação.
