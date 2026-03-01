# Spring Boot Book & Author API

A RESTful Spring Boot API for managing **Authors** and **Books**, built as a learning project. Demonstrates layered architecture, JPA relationships, partial updates, pagination, and comprehensive integration testing.

---

## Tech Stack

| Component | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4.x |
| ORM | Spring Data JPA / Hibernate |
| DB (Production) | PostgreSQL (Docker) |
| DB (Testing) | H2 in-memory (`MODE=PostgreSQL`) |
| Mapping | ModelMapper |
| Boilerplate | Lombok |
| Serialisation | Jackson 3.x (`tools.jackson`) |
| Testing | JUnit 5, MockMvc |

---

## Getting Started

```bash
# Run with a local PostgreSQL instance configured in application.properties
./mvnw spring-boot:run

# Run all tests (uses H2 — no external DB needed)
./mvnw clean test
```

---

## API Reference

### Author Endpoints

| Method | Path | Description |
|---|---|---|
| `POST` | `/authors` | Create a new author. Returns `409 Conflict` if a body with an existing ID is sent. |
| `GET` | `/authors?page=0&size=10` | Paginated list of all authors. |
| `GET` | `/authors/{id}` | Get a single author. Returns `404` if not found. |
| `PUT` | `/authors/{id}` | Full update — replaces all fields. Returns `404` if not found. |
| `PATCH` | `/authors/{id}` | Partial update — only updates fields present in the request body. Returns `404` if not found. |
| `DELETE` | `/authors/{id}` | Delete an author. Returns `404` if not found, `204 No Content` on success. |

### Book Endpoints

| Method | Path | Description |
|---|---|---|
| `PUT` | `/books/{isbn}` | **Upsert** — creates if ISBN doesn't exist, updates if it does. Returns `201` or `200`. Also creates/updates the linked author if provided. |
| `GET` | `/books?page=0&size=10` | Paginated list of all books. |
| `GET` | `/books/{isbn}` | Get a single book. Returns `404` if not found. |
| `DELETE` | `/books/{isbn}` | Delete a book. Returns `404` if not found, `204 No Content` on success. |

#### PUT /books/{isbn} — Author scenarios

| Author in request body | Result |
|---|---|
| No author field | Book saved with no author |
| `{ "name": "New", "age": 30 }` (no ID) | New author created, ID auto-generated |
| `{ "id": 2 }` | Book linked to author 2, author data unchanged |
| `{ "id": 2, "name": "New Name" }` | Book linked to author 2, author name updated |

---

## Architecture

### 1. Layered Architecture

```
HTTP Request
    ↓
┌─────────────────┐
│   Controllers   │  Handles HTTP, maps to/from DTOs
├─────────────────┤
│    Services     │  Business logic, orchestration
├─────────────────┤
│  Repositories   │  Data access (Spring Data JPA)
├─────────────────┤
│    Database     │  PostgreSQL (prod) / H2 (test)
└─────────────────┘
```

### 2. Entity / DTO Split

| Package | What it is | Lifecycle |
|---|---|---|
| `entities/` | JPA-managed classes, map to DB tables | Managed by Hibernate |
| `dto/` | Plain Java classes for API input/output | Never touches the DB |

Decouples the API contract from the database schema.

### 3. Repository Pattern

Repositories extend both `CrudRepository` and `PagingAndSortingRepository`:

```java
public interface BookRepository extends CrudRepository<BookEntity, String>,
                                         PagingAndSortingRepository<BookEntity, String> {}
```

### 4. Service Interface + Implementation

```
services/
  AuthorService.java          ← interface (contract)
  BookService.java            ← interface (contract)
  impl/AuthorServiceImpl.java ← @Service (implementation)
  impl/BookServiceImpl.java   ← @Service (implementation)
```

Controllers depend on the abstraction — easy to mock in tests.

### 5. Generic Mapper

```java
public interface Mapper<A, B> {
    B mapTo(A a);
    A mapFrom(B b);
}
```

Backed by **ModelMapper**. Controllers never touch the mapping library directly.

### 6. PUT as Upsert (Book)

```java
boolean exists = bookService.exists(isbn);
BookEntity saved = bookService.createUpdateBook(isbn, bookEntity);
return exists ? 200 OK : 201 Created;
```

The ISBN comes from the **URL path** — it can't be overwritten by the request body.

### 7. PATCH as Partial Update (Author)

```java
// Only applies non-null fields from the request body
Optional.ofNullable(authorEntity.getName()).ifPresent(existingAuthor::setName);
Optional.ofNullable(authorEntity.getAge()).ifPresent(existingAuthor::setAge);
```

`PUT` replaces everything; `PATCH` only touches what you send.

### 8. resolveAuthor Pattern

`BookEntity` uses `@ManyToOne(cascade = CascadeType.MERGE)`. Before saving a book, `resolveAuthor()` in `BookServiceImpl` loads the author from the DB to give Hibernate a **managed entity**:

```java
private void resolveAuthor(BookEntity book) {
    AuthorEntity fromRequest = book.getAuthor();
    if (fromRequest != null && fromRequest.getId() != null) {
        AuthorEntity managed = authorRepository.findById(fromRequest.getId()).orElseThrow();
        if (fromRequest.getName() != null) managed.setName(fromRequest.getName());
        if (fromRequest.getAge()  != null) managed.setAge(fromRequest.getAge());
        book.setAuthor(managed);
    }
}
```

**Why?** Jackson deserialises JSON into a detached object. `CascadeType.MERGE` on a detached entity throws `StaleObjectStateException`. Loading from DB first gives Hibernate a trusted managed object.

### 9. Pagination

```
GET /books?page=0&size=10&sort=title,asc
GET /authors?page=0&size=5
```

Repository extends `PagingAndSortingRepository`. Controller accepts `Pageable` — Spring MVC binds query params automatically.

### 10. Constructor Injection

All dependencies use constructor injection (not `@Autowired` fields):

```java
public BookServiceImpl(BookRepository bookRepository, AuthorRepository authorRepository) {
    this.bookRepository = bookRepository;
    this.authorRepository = authorRepository;
}
```

Dependencies are explicit, immutable, and testable without Spring.

### 11. Dual Database Strategy

| Environment | Database | Config |
|---|---|---|
| Production | PostgreSQL (Docker) | `src/main/resources/application.properties` |
| Testing | H2 in-memory (`MODE=PostgreSQL`) | `src/test/resources/application.properties` |

---

## Integration Test Strategy

The project has **4 integration test classes**:

| Class | Layer | What is tested |
|---|---|---|
| `AuthorRepositoryIntegrationTest` | Repository | Direct JPA/SQL on `AuthorEntity` |
| `BookRepositoryIntegrationTest` | Repository | Direct JPA/SQL on `BookEntity` |
| `AuthorControllerIntegrationTest` | Controller → Service → DB | All 5 HTTP methods on `/authors` |
| `BookControllerIntegrationTest` | Controller → Service → DB | All 4 HTTP methods on `/books/{isbn}` |

### Test Isolation — `@BeforeEach` over `@DirtiesContext`

Controller tests inject repositories and run `deleteAll()` before each test instead of using `@DirtiesContext(BEFORE_EACH_TEST_METHOD)`:

```java
@BeforeEach
public void setUp() {
    bookRepository.deleteAll();    // books first (FK constraint)
    authorRepository.deleteAll();
}
```

> **Why?** Spring Boot 3+ fails to rebind the H2 `DataSource` when the context is restarted mid-suite. `@BeforeEach` cleanup keeps a single context alive — faster and reliable.

### TestDataUtil

All test data is centralised in `TestDataUtil` (static factory methods, private constructor):

| Method group | Purpose |
|---|---|
| `createTestAuthorA/B/C()` | Three distinct `AuthorEntity` instances |
| `createTestAuthorDtoA()`, `createTestAuthorDtoWithId(id)`, `createPatchAuthorDto()` | DTO variants for POST / conflict / PATCH tests |
| `createTestBookA/B/C(author)` | Three distinct `BookEntity` instances |
| `createTestBookDtoNoAuthor()` | Book with no author |
| `createTestBookDtoWithNewAuthor()` | Book with inline author (no ID → auto-create) |
| `createTestBookDtoLinkAuthorById(id)` | Links to existing author without changing it |
| `createTestBookDtoUpdateAuthor(id)` | Links to existing author and updates its fields |
| `updateTestBookA(author)` | Same ISBN as `bookA`, different title — for upsert tests |
| `createTestAuthors()`, `createTestBooks(author)` | Lists for pagination tests |

---

## Resolved Bugs

All 7 bugs identified during development have been resolved:

| # | Bug | Fix |
|---|---|---|
| 1 | `PATCH` — not a true partial update | `partialUpdateAuthor` service method added |
| 2 | `POST /authors` — NullPointerException on `exists` check | Null guard added |
| 3 | `CascadeType.MERGE` causes `StaleObjectStateException` | `resolveAuthor()` helper added in `BookServiceImpl` |
| 4 | `BookServiceImpl` constructor accepted `AuthorRepository` but never stored it | Now properly stored |
| 5 | Dead `findAll()` overload in `BookService` | Removed |
| 6 | No pagination on `GET /authors` | `Page<AuthorDto>` with `Pageable` added |
| 7 | Status code decision in `createUpdateBook` | Confirmed correct — not a bug |
