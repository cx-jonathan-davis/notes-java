# notes-java

A small Spring Boot + H2 "Notes" app. It exists to be a **clean baseline** for Checkmarx
scanning: intentionally vulnerable PRs get opened against it later, and every finding they
produce should be attributable to the PR rather than to this starting point.

Sibling repos `notes-python` and `notes-node` implement the same routes, so a vulnerability
introduced here has a direct counterpart in the other two.

## Running it

```bash
./mvnw spring-boot:run       # http://127.0.0.1:8081
```

No system Maven install is needed — the Maven Wrapper downloads it on first run. Requires
Java 21+.

The H2 database is in-memory and re-seeded on every start. Demo account: `demo` / `demo-password`.

> **Port 8081, not 8080.** The usual Spring Boot default was already taken on the machine this
> was built on, and 8081 also keeps all three sample apps on distinct ports
> (Python 5000, Node 3000, Java 8081). Change `server.port` in `application.properties` if you
> prefer.

## Routes

| Route | Purpose |
|---|---|
| `GET /` | List all notes, plus the "add note" form |
| `GET /notes/{id}` | View a single note |
| `POST /notes` | Create a note (`title`, `body`) |
| `GET /search?q=` | Search titles and bodies |
| `GET /login`, `POST /login` | Session login |
| `POST /logout` | Invalidate the session |
| `GET /attachments/**` | Serve a file from `uploads/` |
| `GET /health` | Liveness probe |

## Seams for vulnerability injection

Each route below is written securely *now*. The right-hand column is where a later PR would
introduce the corresponding flaw — listed so the three language repos stay in sync.

| Seam | File / method | Currently | Flaw a PR would introduce |
|---|---|---|---|
| SQL | `NoteRepository.search()` | Bound `?` parameters, wildcards in the value | SQL injection via string concatenation |
| SQL | `NoteRepository.findById()` | Bound `?` parameter | SQL injection on the id |
| HTML | `templates/index.html`, `note.html` | `th:text` (escapes) | Stored XSS by switching to `th:utext` |
| Filesystem | `AttachmentController.serve()` | Normalizes, then checks `startsWith(root)` | Path traversal by dropping the containment check |
| Secrets | `application.properties` | No credentials committed | Hardcoded datasource password / API key |
| Crypto | `AuthController.submit()` | `BCryptPasswordEncoder.matches` | `MessageDigest.getInstance("MD5")` comparison |
| Config | `application.properties` | Stack traces and messages suppressed | `server.error.include-stacktrace=always`, H2 console exposed |

## Why it is written this way

- **Parameterized statements everywhere.** Column lists are constants; every user-supplied
  value is bound. No SQL string is built from request data.
- **`th:text` throughout.** Thymeleaf escapes by default; no `th:utext` appears anywhere.
- **Path containment before read.** `AttachmentController` normalizes the resolved path and
  confirms it still starts with the uploads root *before* opening it, so `../` and absolute
  paths both fail closed. Tomcat rejects encoded slashes ahead of that as a second layer.
- **No committed secrets.** The demo account's password is hashed at startup by `DataSeeder`
  rather than checked in as a literal in `data.sql`.
- **Only `spring-security-crypto`, not the full security starter** — the hand-rolled login is
  what makes the auth seam legible.
- **Current dependency versions** (Spring Boot 4.1.1), so the SCA baseline starts clean.
