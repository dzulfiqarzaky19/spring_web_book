package com.zky.database.controllers;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;

import tools.jackson.databind.ObjectMapper;
import com.zky.database.TestDataUtil;
import com.zky.database.domain.dto.BookDto;
import com.zky.database.domain.entities.AuthorEntity;
import com.zky.database.domain.entities.BookEntity;
import com.zky.database.repositories.AuthorRepository;
import com.zky.database.repositories.BookRepository;
import com.zky.database.services.AuthorService;
import com.zky.database.services.BookService;

@SpringBootTest
@ExtendWith(SpringExtension.class)
@AutoConfigureMockMvc
public class BookControllerIntegrationTest {

    private final MockMvc mockMvc;
    private final ObjectMapper objectMapper;
    private final AuthorService authorService;
    private final BookService bookService;
    private final AuthorRepository authorRepository;
    private final BookRepository bookRepository;

    @Autowired
    public BookControllerIntegrationTest(MockMvc mockMvc,
                                          AuthorService authorService,
                                          BookService bookService,
                                          AuthorRepository authorRepository,
                                          BookRepository bookRepository) {
        this.mockMvc = mockMvc;
        this.objectMapper = new ObjectMapper();
        this.authorService = authorService;
        this.bookService = bookService;
        this.authorRepository = authorRepository;
        this.bookRepository = bookRepository;
    }

    @BeforeEach
    public void setUp() {
        bookRepository.deleteAll();
        authorRepository.deleteAll();
    }

    // ─── PUT /books/{isbn} — CREATE ────────────────────────────────────────

    @Test
    public void testCreateBook_NoAuthor_Returns201AndBody() throws Exception {
        BookDto dto = TestDataUtil.createTestBookDtoNoAuthor();
        String json = objectMapper.writeValueAsString(dto);

        mockMvc.perform(put("/books/" + dto.getIsbn())
                .contentType(APPLICATION_JSON)
                .content(json))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.isbn").value(dto.getIsbn()))
            .andExpect(jsonPath("$.title").value(dto.getTitle()));
    }

    @Test
    public void testCreateBook_WithNewAuthor_Returns201AndCreatesAuthorWithGeneratedId() throws Exception {
        BookDto dto = TestDataUtil.createTestBookDtoWithNewAuthor();
        String json = objectMapper.writeValueAsString(dto);

        mockMvc.perform(put("/books/" + dto.getIsbn())
                .contentType(APPLICATION_JSON)
                .content(json))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.isbn").value(dto.getIsbn()))
            .andExpect(jsonPath("$.title").value(dto.getTitle()))
            .andExpect(jsonPath("$.author.id").isNumber())
            .andExpect(jsonPath("$.author.name").value("Kuzan Lazuli"))
            .andExpect(jsonPath("$.author.age").value(32));
    }

    @Test
    public void testCreateBook_LinkToExistingAuthorById_Returns201AndAuthorUnchanged() throws Exception {
        AuthorEntity existingAuthor = authorService.createAuthor(TestDataUtil.createTestAuthorA());

        BookDto dto = TestDataUtil.createTestBookDtoLinkAuthorById(existingAuthor.getId());
        String json = objectMapper.writeValueAsString(dto);

        mockMvc.perform(put("/books/" + dto.getIsbn())
                .contentType(APPLICATION_JSON)
                .content(json))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.author.id").value(existingAuthor.getId()))
            .andExpect(jsonPath("$.author.name").value(existingAuthor.getName()))
            .andExpect(jsonPath("$.author.age").value(existingAuthor.getAge()));
    }

    @Test
    public void testCreateBook_WithExistingAuthorIdAndUpdatedFields_Returns201AndAuthorIsUpdated() throws Exception {
        AuthorEntity existingAuthor = authorService.createAuthor(TestDataUtil.createTestAuthorA());

        BookDto dto = TestDataUtil.createTestBookDtoUpdateAuthor(existingAuthor.getId());
        String json = objectMapper.writeValueAsString(dto);

        mockMvc.perform(put("/books/" + dto.getIsbn())
                .contentType(APPLICATION_JSON)
                .content(json))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.author.id").value(existingAuthor.getId()))
            .andExpect(jsonPath("$.author.name").value("Updated Kuzan"))
            .andExpect(jsonPath("$.author.age").value(99));
    }

    // ─── PUT /books/{isbn} — UPDATE ───────────────────────────────────────

    @Test
    public void testUpdateBook_ExistingIsbn_Returns200() throws Exception {
        BookEntity book = TestDataUtil.createTestBookA(null);
        bookService.createUpdateBook(book.getIsbn(), book);

        BookDto updateDto = BookDto.builder()
            .isbn(book.getIsbn())
            .title("Updated Title")
            .build();
        String json = objectMapper.writeValueAsString(updateDto);

        mockMvc.perform(put("/books/" + book.getIsbn())
                .contentType(APPLICATION_JSON)
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.isbn").value(book.getIsbn()))
            .andExpect(jsonPath("$.title").value("Updated Title"));
    }

    @Test
    public void testUpdateBook_ChangeAuthorToAnotherExistingAuthor() throws Exception {
        AuthorEntity authorA = authorService.createAuthor(TestDataUtil.createTestAuthorA());
        AuthorEntity authorB = authorService.createAuthor(TestDataUtil.createTestAuthorB());

        // Create book linked to authorA
        BookDto createDto = TestDataUtil.createTestBookDtoLinkAuthorById(authorA.getId());
        String createJson = objectMapper.writeValueAsString(createDto);
        mockMvc.perform(put("/books/" + createDto.getIsbn())
                .contentType(APPLICATION_JSON)
                .content(createJson))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.author.id").value(authorA.getId()));

        // Update same ISBN to link to authorB
        BookDto updateDto = TestDataUtil.createTestBookDtoLinkAuthorById(authorB.getId());
        String updateJson = objectMapper.writeValueAsString(updateDto);
        mockMvc.perform(put("/books/" + createDto.getIsbn())
                .contentType(APPLICATION_JSON)
                .content(updateJson))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.author.id").value(authorB.getId()))
            .andExpect(jsonPath("$.author.name").value(authorB.getName()));
    }

    // ─── GET /books ───────────────────────────────────────────────────────

    @Test
    public void testGetBooks_EmptyDatabase_ReturnsEmptyPage() throws Exception {
        mockMvc.perform(get("/books?page=0&size=10"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content").isArray())
            .andExpect(jsonPath("$.content.length()").value(0));
    }

    @Test
    public void testGetBooks_WithPersistedBooks_ReturnsPage() throws Exception {
        AuthorEntity author = authorService.createAuthor(TestDataUtil.createTestAuthorA());
        TestDataUtil.createTestBooks(author).forEach(b -> bookService.createUpdateBook(b.getIsbn(), b));

        mockMvc.perform(get("/books?page=0&size=10"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content.length()").value(3))
            .andExpect(jsonPath("$.totalElements").value(3));
    }

    @Test
    public void testGetBooks_Pagination_ReturnsCorrectSubset() throws Exception {
        AuthorEntity author = authorService.createAuthor(TestDataUtil.createTestAuthorA());
        TestDataUtil.createTestBooks(author).forEach(b -> bookService.createUpdateBook(b.getIsbn(), b));

        mockMvc.perform(get("/books?page=0&size=2"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content.length()").value(2))
            .andExpect(jsonPath("$.totalElements").value(3))
            .andExpect(jsonPath("$.totalPages").value(2));
    }

    // ─── GET /books/{isbn} ────────────────────────────────────────────────

    @Test
    public void testGetBook_ExistingIsbn_Returns200AndBody() throws Exception {
        AuthorEntity author = authorService.createAuthor(TestDataUtil.createTestAuthorA());
        BookEntity book = TestDataUtil.createTestBookA(author);
        bookService.createUpdateBook(book.getIsbn(), book);

        mockMvc.perform(get("/books/" + book.getIsbn()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.isbn").value(book.getIsbn()))
            .andExpect(jsonPath("$.title").value(book.getTitle()))
            .andExpect(jsonPath("$.author.id").value(author.getId()));
    }

    @Test
    public void testGetBook_NonExistingIsbn_Returns404() throws Exception {
        mockMvc.perform(get("/books/ISBN-DOES-NOT-EXIST"))
            .andExpect(status().isNotFound());
    }

    // ─── DELETE /books/{isbn} ─────────────────────────────────────────────

    @Test
    public void testDeleteBook_ExistingIsbn_Returns204() throws Exception {
        BookEntity book = TestDataUtil.createTestBookA(null);
        bookService.createUpdateBook(book.getIsbn(), book);

        mockMvc.perform(delete("/books/" + book.getIsbn()))
            .andExpect(status().isNoContent());
    }

    @Test
    public void testDeleteBook_NonExistingIsbn_Returns404() throws Exception {
        mockMvc.perform(delete("/books/ISBN-DOES-NOT-EXIST"))
            .andExpect(status().isNotFound());
    }

    @Test
    public void testDeleteBook_ThenGetOne_Returns404() throws Exception {
        BookEntity book = TestDataUtil.createTestBookA(null);
        bookService.createUpdateBook(book.getIsbn(), book);

        mockMvc.perform(delete("/books/" + book.getIsbn()))
            .andExpect(status().isNoContent());

        mockMvc.perform(get("/books/" + book.getIsbn()))
            .andExpect(status().isNotFound());
    }

    @Test
    public void testDeleteBook_DoesNotDeleteAuthor() throws Exception {
        AuthorEntity author = authorService.createAuthor(TestDataUtil.createTestAuthorA());
        BookEntity book = TestDataUtil.createTestBookA(author);
        bookService.createUpdateBook(book.getIsbn(), book);

        mockMvc.perform(delete("/books/" + book.getIsbn()))
            .andExpect(status().isNoContent());

        mockMvc.perform(get("/authors/" + author.getId()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(author.getId()));
    }
}
