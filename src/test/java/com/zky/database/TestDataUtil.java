package com.zky.database;

import java.util.List;

import com.zky.database.domain.dto.AuthorDto;
import com.zky.database.domain.dto.BookDto;
import com.zky.database.domain.entities.AuthorEntity;
import com.zky.database.domain.entities.BookEntity;

public class TestDataUtil {

    private TestDataUtil() {
    }

    // ─── AuthorEntity helpers ────────────────────────────────────────────────

    /** Single author without ID (for POST / create tests). */
    public static AuthorEntity createTestAuthorA() {
        return AuthorEntity.builder()
            .name("Abigail Rose")
            .age(80)
            .build();
    }

    /** A second distinct author without ID. */
    public static AuthorEntity createTestAuthorB() {
        return AuthorEntity.builder()
            .name("Thomas Cronin")
            .age(44)
            .build();
    }

    /** A third distinct author without ID. */
    public static AuthorEntity createTestAuthorC() {
        return AuthorEntity.builder()
            .name("Kuzan Lazuli")
            .age(32)
            .build();
    }

    /** List of three authors (no IDs) — useful for pagination tests. */
    public static List<AuthorEntity> createTestAuthors() {
        return List.of(createTestAuthorA(), createTestAuthorB(), createTestAuthorC());
    }

    /** Author Dto — no ID (for POST requests). */
    public static AuthorDto createTestAuthorDtoA() {
        return AuthorDto.builder()
            .name("Abigail Rose")
            .age(80)
            .build();
    }

    /** Author Dto with a specific ID (for PUT / PATCH / link-to-existing tests). */
    public static AuthorDto createTestAuthorDtoWithId(Long id) {
        return AuthorDto.builder()
            .id(id)
            .name("Abigail Rose")
            .age(80)
            .build();
    }

    /** Author Dto for partial update — only name, no age. */
    public static AuthorDto createPatchAuthorDto() {
        return AuthorDto.builder()
            .name("Updated Name Only")
            .build();
    }

    // ─── BookEntity helpers ──────────────────────────────────────────────────

    public static BookEntity createTestBookA(AuthorEntity author) {
        return BookEntity.builder()
            .isbn("978-1-2345-6789-0")
            .title("Shadow of the Day")
            .author(author)
            .build();
    }

    public static BookEntity createTestBookB(AuthorEntity author) {
        return BookEntity.builder()
            .isbn("978-1-2345-6789-1")
            .title("The Ember Throne")
            .author(author)
            .build();
    }

    public static BookEntity createTestBookC(AuthorEntity author) {
        return BookEntity.builder()
            .isbn("978-1-2345-6789-2")
            .title("Hollow Kingdom")
            .author(author)
            .build();
    }

    /** List of three books (no authors) — useful for pagination tests (author set separately). */
    public static List<BookEntity> createTestBooks(AuthorEntity author) {
        return List.of(createTestBookA(author), createTestBookB(author), createTestBookC(author));
    }

    // ─── BookDto helpers ─────────────────────────────────────────────────────

    /** Book Dto — no author (books can exist without one). */
    public static BookDto createTestBookDtoNoAuthor() {
        return BookDto.builder()
            .isbn("978-1-2345-6789-0")
            .title("Shadow of the Day")
            .build();
    }

    /** Book Dto with an inline new author (no ID → should auto-create author). */
    public static BookDto createTestBookDtoWithNewAuthor() {
        AuthorDto newAuthor = AuthorDto.builder()
            .name("Kuzan Lazuli")
            .age(32)
            .build();
        return BookDto.builder()
            .isbn("978-1-2345-6789-0")
            .title("The Hazards 1")
            .author(newAuthor)
            .build();
    }

    /** Book Dto with author identified only by ID (link without updating author). */
    public static BookDto createTestBookDtoLinkAuthorById(Long authorId) {
        AuthorDto authorRef = AuthorDto.builder()
            .id(authorId)
            .build();
        return BookDto.builder()
            .isbn("978-1-2345-6789-0")
            .title("The Hazards 1")
            .author(authorRef)
            .build();
    }

    /** Book Dto with author ID + updated fields (link AND update author). */
    public static BookDto createTestBookDtoUpdateAuthor(Long authorId) {
        AuthorDto authorUpdate = AuthorDto.builder()
            .id(authorId)
            .name("Updated Kuzan")
            .age(99)
            .build();
        return BookDto.builder()
            .isbn("978-1-2345-6789-0")
            .title("The Hazards 1")
            .author(authorUpdate)
            .build();
    }

    /** Same ISBN as bookA, updated title — for repository update tests. */
    public static BookEntity updateTestBookA(AuthorEntity author) {
        return BookEntity.builder()
            .isbn("978-1-2345-6789-0")
            .title("Shadow of the Day — Revised")
            .author(author)
            .build();
    }
}
