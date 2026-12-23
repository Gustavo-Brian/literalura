# Literalura

Search [Gutendex](https://gutendex.com/) by title or author, choose one book and keep a local PostgreSQL catalog. Search for the same book tomorrow and its Project Gutenberg ID still identifies a single record. You can browse saved books and authors while the API is unavailable.

Gustavo Brian built this Portuguese-language CLI for the **Oracle Next Education (ONE)** challenge with Alura. The portfolio revision adds explicit selection, transactional imports and repeatable HTTP and database tests. It runs in a terminal and serves no web endpoints.

### Try the duplicate check

With the [local fixture](#repeatable-demo) running, enter `1`, `Mar`, `1` twice, then `2`. On an empty catalog the key output is:

```text
1. #41 Mar Azul — Lia Mar [pt, en]
2. #42 Mar Aberto — Lia Mar [en]
Livro salvo.
…
Livro já registrado.
…
#41 Mar Azul [pt] — 7 downloads
```

## Run locally

Use a UTF-8 terminal, Bash, JDK 21 (Java 17 bytecode), PostgreSQL 18 with client tools and a running local server. The Maven wrapper downloads Maven 3.9.12. The first build needs access to Maven Central.

```bash
git clone https://github.com/Gustavo-Brian/literalura.git
cd literalura
./mvnw -B -ntp clean package
```

From a shell configured for a **local PostgreSQL administrator**, create a dedicated login and a fresh UTF-8 database once. Choose a new local password at the prompts. The application itself needs no administrator privileges.

```bash
createuser --pwprompt literalura
createdb --encoding=UTF8 --owner=literalura literalura
```

In the application shell, from the repository root:

```bash
export DB_USER=literalura
read -rs -p 'Catalog password: ' DB_PASSWORD && echo
export DB_PASSWORD
java -jar target/literalura-0.0.1-SNAPSHOT.jar
```

Flyway creates the schema on first launch. Choose `1`, enter a title such as `Frankenstein`, then enter the **row number** to save one result or `0` to cancel. The public service may time out or reject requests. A failed search returns to the menu without changing the catalog.

| Option | What to enter | Result |
| --- | --- | --- |
| 1 | Title or author, up to 200 characters | First page only, up to 32 results. Confirm one import. |
| 2 / 3 | Nothing else | Saved books / authors |
| 4 | Year from −9999 to 9999 | Lifetime includes both endpoints. Unknown birth excludes the author. Unknown death leaves the interval open. |
| 5 | Two or three letters, e.g. `PT` | Filter by the first language supplied for each book |
| 0 | Or send EOF | Exit and keep the catalog |

Invalid input leaves the menu usable. Database and network errors go to stderr. Startup failures exit with code 1. Normal exit returns 0.

## Repeatable demo

Use a **separate, empty local catalog** for this walkthrough. Fixture IDs are synthetic and share the catalog's ID space with live books. No public HTTP access is required after the build.

In another terminal at the repository root, run the same JDK HTTP fixture used by the integration tests:

```bash
java src/test/java/com/alura/literalura/client/GutendexStub.java
```

Copy the printed `export GUTENDEX_LOCAL_PORT=…` command into the application shell with the database settings above. Then run:

```bash
printf '1\nMar\n1\n1\nMar\n1\n2\n1\nfalha\n3\n4\n1950\n5\nPT\n0\n' | java -jar target/literalura-0.0.1-SNAPSHOT.jar
printf '2\n0\n' | java -jar target/literalura-0.0.1-SNAPSHOT.jar
```

Expect one insert, a duplicate notice, HTTP 503, and working author and language queries. The second process should still list one book. Search for `vazio` to get an empty page or `invalido` for a malformed response. Other ordinary searches return the two sample books.

Stop the fixture with Ctrl+C. Run `unset GUTENDEX_LOCAL_PORT` to restore public search. Keep the demo database isolated. Stop PostgreSQL through your own local service manager when finished.

## Verify

`./mvnw -B -ntp test` runs unit tests without PostgreSQL. For the complete suite, use the administrator shell once to create an independent test account and database with a different password:

```bash
createuser --pwprompt literalura_test
createdb --encoding=UTF8 --owner=literalura_test literalura_test
```

Run from the repository root in the build shell:

```bash
read -rs -p 'Test password: ' TEST_DB_PASSWORD && echo
export TEST_DB_PASSWORD
./mvnw -B -ntp -DfailIfNoTests=true clean verify dependency:analyze-duplicate \
  com.github.spotbugs:spotbugs-maven-plugin:4.10.5.0:check -Dspotbugs.threshold=High
```

[CI](.github/workflows/verify.yml) runs this check for pull requests and pushes to main. Surefire covers response validation. Failsafe exercises HTTP on loopback, CLI recovery, PostgreSQL constraints, rollback and concurrent imports. See `target/surefire-reports` and `target/failsafe-reports`. Each run creates a unique schema in `literalura_test` and leaves it for inspection. Use disposable test storage. No live API calls are required by the suite.

## Configuration and data

Settings are read from the environment at launch. The CLI and tests connect to PostgreSQL at `127.0.0.1`. No `.env` file is loaded.

| Variable | Value |
| --- | --- |
| `DB_USER`, `DB_PASSWORD` | Required login and password for the `literalura` database |
| `DB_PORT`, `TEST_DB_PORT` | Independent local ports, each defaults to 5432 |
| `TEST_DB_PASSWORD` | Required for integration tests only. Role and database are both `literalura_test`. |
| `GUTENDEX_LOCAL_PORT` | Optional loopback fixture port. Leave unset for HTTPS requests to Gutendex. |

- **Search.** `GutendexCliente` sends the search text to `/books/?search=…`. Avoid private information. Connect and read timeouts are 5 and 15 seconds. Only HTTP 200 with a valid page up to 2 MiB is accepted. The menu previews results before writing.
- **Import.** `LivroService` writes the book, authors and links in one transaction. The [schema](src/main/resources/db/migration/V1__catalog.sql) enforces unique external IDs. A repeated import keeps the first snapshot, including its download count. Only the first language is saved. Missing languages display as `?`.
- **Authors.** Gutendex supplies no author ID. A trimmed name and both years form the key, with matching nulls treated as equal. Identical names and dates can conflate people. Revised metadata can split one person into two records.
- **Existing installations.** The original tables lack external IDs. Preserve the old database and start with a new one. Reimport selected titles after checking their IDs. There is no automatic conversion or downgrade. To return to the original version, use its separate original database.

## Credits and scope

This is Gustavo Brian's educational solution for ONE and Alura. [Gutendex](https://gutendex.com/) provides access to Project Gutenberg metadata. The repository includes synthetic examples and the Apache Maven Wrapper with its original notices. No project-wide open-source license is granted. This portfolio publishes source only.
