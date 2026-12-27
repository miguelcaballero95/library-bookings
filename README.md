# LibraryBookings

A small library management app written in **plain Java 21**, with no frameworks. It manages books and bookings through two interfaces:

- an interactive **console menu**
- a **JSON REST API** built on the JDK's `HttpServer`

Data is stored in **PostgreSQL** (running in Docker) through **JDBC**.

I built it as a hands-on refresh of core Java. Dependency injection, configuration, data access, transactions, routing, JSON handling, error handling and validation are all written by hand, without frameworks, to understand how each one works. Detailed notes for every concept are in [`STUDY_NOTES.md`](STUDY_NOTES.md).

---

## Features

**Console menu**
| Option | Action |
|---|---|
| 1 | List books sorted by title |
| 2 | Add a book |
| 3 | List books sorted by author, then title |
| 4 | Find a book by id |
| 5 | Search books by author |
| 6 | List authors |
| 7 | Reports: books per author, books by status |
| 8 | Borrow a book |
| 0 | Exit |

**REST API** (port `8080` by default)
| Method | Path | Success | Errors |
|---|---|---|---|
| `GET` | `/books` | `200` list of books sorted by title | `500` |
| `GET` | `/books/{id}` | `200` one book | `400` invalid id, `404` not found |
| `POST` | `/bookings` | `201` booking with due date | `400` invalid/missing data, `404` book not found, `409` book not available |

Any other method returns `405`, and any unknown path returns `404`. Errors always come back as JSON:
```json
{"status":404,"message":"Book with id 99 not found"}
```

---

## Tech stack

- **Java 21** (records, pattern matching, switch expressions, streams)
- **Maven** for the build and dependencies
- **PostgreSQL 18** in **Docker**
- **JDBC** with the PostgreSQL driver
- **Jackson 2** (+ `jsr310` module) for JSON
- **JDK `HttpServer`** (`com.sun.net.httpserver`) for HTTP

---

## Architecture

The app uses a layered architecture. Calls only go **down**, and the model is shared by every layer.

```
  Console (BookController)        HTTP (BookHttpHandler, BookingHttpHandler)
              │                                │
              └───────────────┬────────────────┘
                              ▼
                 Services (BookService, BookingService)        ← business rules
                              ▼
     Repositories (BookRepository, BookingRepository, …)       ← data access
                              ▼
                     PostgreSQL / in-memory

  Shared by all layers: model · exception · validation
  Main: the composition root, which wires every object with constructor injection
```

Design choices:
- **Programming to interfaces.** Services depend on repository *interfaces*, so implementations (in-memory, JDBC, logging decorator) can be swapped without touching the services.
- **Constructor injection.** No class creates its own dependencies; `Main` builds the whole object graph.
- **Errors are handled at the boundaries.** Inner layers throw domain exceptions, and the console and HTTP layers translate them into messages or status codes.
- **DTOs for the API.** Requests and responses are records, separate from the domain model.

---

## Project structure

```
src/main/java/com/miguel/librarybookings/
├── app/          Main (composition root), BookController (console menu)
├── config/       AppConfig (properties file + environment variable overrides)
├── database/     ConnectionFactory (JDBC connections)
├── exception/    BookNotFoundException, BookUnavailableException,
│                 ValidationException, DataAccessException
├── model/        Book, BookStatus, Member, Booking
├── repository/   Repository<T, ID>, BookRepository, BookingRepository, MemberRepository,
│                 InMemory*, Jdbc*, LoggingBookRepository (decorator)
├── service/      BookService, BookingService
├── validation/   @NotBlank annotation, Validator (reflection)
└── web/          JsonHttpHandler (abstract base), BookHttpHandler, BookingHttpHandler,
                  request/response records (DTOs)

src/main/resources/
└── application.properties
```

---

## Getting started

### Prerequisites
- JDK 21 (e.g., via SDKMAN)
- Maven 3.9+
- Docker Desktop

### 1. Start PostgreSQL
```bash
docker run --name library-db \
  -e POSTGRES_USER=library \
  -e POSTGRES_PASSWORD=library \
  -e POSTGRES_DB=library \
  -p 5432:5432 \
  -d postgres:18
```

### 2. Create the schema and seed data
```bash
docker exec -i library-db psql -U library -d library <<'SQL'
CREATE TABLE books (
    id      BIGINT PRIMARY KEY,
    title   VARCHAR(255) NOT NULL,
    author  VARCHAR(255) NOT NULL,
    status  VARCHAR(20)  NOT NULL DEFAULT 'AVAILABLE'
);

CREATE TABLE bookings (
    id          BIGSERIAL PRIMARY KEY,
    book_id     BIGINT NOT NULL REFERENCES books(id),
    member_id   BIGINT NOT NULL,
    start_date  DATE   NOT NULL,
    due_date    DATE   NOT NULL
);

INSERT INTO books (id, title, author) VALUES
  (1, 'Clean Code', 'Robert C. Martin'),
  (2, 'Effective Java', 'Joshua Bloch'),
  (3, 'Refactoring', 'Martin Fowler'),
  (4, 'Patterns of Enterprise Application Architecture', 'Martin Fowler'),
  (5, 'Domain-Driven Design', 'Eric Evans');
SQL
```

### 3. Configure
`src/main/resources/application.properties`:
```properties
db.url=jdbc:postgresql://localhost:5432/library
db.user=library
db.password=library
server.port=8080
```
Any key can be overridden with an environment variable: uppercase it and replace dots with underscores (`db.password` → `DB_PASSWORD`).

### 4. Run
```bash
mvn compile exec:java -Dexec.mainClass=com.miguel.librarybookings.app.Main
```
(or `mvn compile exec:java` if `exec-maven-plugin` is configured with the main class in `pom.xml`, or the Run button in VS Code)

The console menu starts and the HTTP server listens on port `8080` at the same time.

---

## API examples

```bash
# List all books
curl -i http://localhost:8080/books

# Get one book
curl -i http://localhost:8080/books/1

# Borrow a book
curl -i -X POST http://localhost:8080/bookings \
  -H "Content-Type: application/json" \
  -d '{"bookId": 2, "memberId": 1}'
```
Response:
```
HTTP/1.1 201 Created
Content-Type: application/json

{"bookId":2,"memberId":1,"dueDate":"2027-01-10"}
```

---

## Useful commands

```bash
docker stop library-db / docker start library-db        # stop/start the database
docker exec -it library-db psql -U library -d library   # open a SQL shell
mvn dependency:tree                                     # inspect dependencies
mvn clean                                               # delete build output
```

---

## Limitations (by design)

This is a learning project, not production software:
- Members aren't stored in the database (the member repository is in-memory), so any member id is accepted.
- There's no authentication, connection pooling or automated tests.
- The JDK `HttpServer` is used for learning purposes only.