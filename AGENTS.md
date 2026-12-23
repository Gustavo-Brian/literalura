# Working on Literalura

This repository contains a Portuguese terminal application for the Oracle Next Education challenge. Keep the CLI, credits and historical authorship intact. Write new documentation and maintenance messages in English.

These instructions summarize the applicable portfolio guidelines (edition 1.0, CLI, Java and PostgreSQL). Check the authorized scope, branch, base commit, working tree and scripts before editing. A diagnostic request is read-only. Preserve unrelated changes.

Keep HTTP parsing in the client, interaction in the menu and the import transaction in the service. Treat API data as untrusted. Never edit a published Flyway migration. Add a new migration for a schema change and describe compatibility and recovery.

From the repository root, follow the README for isolated credentials. Run `./mvnw -B -ntp test` for unit tests and the full README verification command for PostgreSQL, HTTP and bytecode checks. Inspect both test summaries, exercise the sample CLI, review the diff and check new files for sensitive content. Use only synthetic data and loopback HTTP fixtures in tests.

Report actual results, failures, skipped checks, risks and any unverified behavior. Keep local validation distinct from remote CI. Require explicit authorization for publishing, destructive operations, credential use beyond test setup, visibility changes, new licenses or history changes. Never expose secrets or use credentials found in history.
