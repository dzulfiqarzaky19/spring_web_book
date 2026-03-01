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
import com.zky.database.domain.dto.AuthorDto;
import com.zky.database.domain.entities.AuthorEntity;
import com.zky.database.repositories.AuthorRepository;
import com.zky.database.repositories.BookRepository;
import com.zky.database.services.AuthorService;

@SpringBootTest
@ExtendWith(SpringExtension.class)
@AutoConfigureMockMvc
public class AuthorControllerIntegrationTest {

    private final MockMvc mockMvc;
    private final ObjectMapper objectMapper;
    private final AuthorService authorService;
    private final AuthorRepository authorRepository;
    private final BookRepository bookRepository;

    @Autowired
    public AuthorControllerIntegrationTest(MockMvc mockMvc,
                                            AuthorService authorService,
                                            AuthorRepository authorRepository,
                                            BookRepository bookRepository) {
        this.mockMvc = mockMvc;
        this.objectMapper = new ObjectMapper();
        this.authorService = authorService;
        this.authorRepository = authorRepository;
        this.bookRepository = bookRepository;
    }

    @BeforeEach
    public void setUp() {
        bookRepository.deleteAll();
        authorRepository.deleteAll();
    }

    // ─── POST /authors ───────────────────────────────────────────────────────

    @Test
    public void testCreateAuthor_Returns201AndBody() throws Exception {
        AuthorDto dto = TestDataUtil.createTestAuthorDtoA();
        String json = objectMapper.writeValueAsString(dto);

        mockMvc.perform(post("/authors")
                .contentType(APPLICATION_JSON)
                .content(json))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").isNumber())
            .andExpect(jsonPath("$.name").value(dto.getName()))
            .andExpect(jsonPath("$.age").value(dto.getAge()));
    }

    @Test
    public void testCreateAuthor_WithExistingId_Returns409Conflict() throws Exception {
        AuthorEntity saved = authorService.createAuthor(TestDataUtil.createTestAuthorA());

        AuthorDto dto = TestDataUtil.createTestAuthorDtoWithId(saved.getId());
        String json = objectMapper.writeValueAsString(dto);

        mockMvc.perform(post("/authors")
                .contentType(APPLICATION_JSON)
                .content(json))
            .andExpect(status().isConflict());
    }

    // ─── GET /authors ─────────────────────────────────────────────────────────

    @Test
    public void testGetAuthors_ReturnsPage_WithPersistedAuthors() throws Exception {
        authorService.createAuthor(TestDataUtil.createTestAuthorA());
        authorService.createAuthor(TestDataUtil.createTestAuthorB());

        mockMvc.perform(get("/authors?page=0&size=10"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content").isArray())
            .andExpect(jsonPath("$.content.length()").value(2))
            .andExpect(jsonPath("$.totalElements").value(2));
    }

    @Test
    public void testGetAuthors_EmptyDatabase_ReturnsEmptyPage() throws Exception {
        mockMvc.perform(get("/authors?page=0&size=10"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content").isArray())
            .andExpect(jsonPath("$.content.length()").value(0));
    }

    @Test
    public void testGetAuthors_Paginated_ReturnsCorrectPage() throws Exception {
        authorService.createAuthor(TestDataUtil.createTestAuthorA());
        authorService.createAuthor(TestDataUtil.createTestAuthorB());
        authorService.createAuthor(TestDataUtil.createTestAuthorC());

        mockMvc.perform(get("/authors?page=0&size=2"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content.length()").value(2))
            .andExpect(jsonPath("$.totalElements").value(3))
            .andExpect(jsonPath("$.totalPages").value(2));
    }

    // ─── GET /authors/{id} ───────────────────────────────────────────────────

    @Test
    public void testGetAuthor_ExistingId_Returns200AndBody() throws Exception {
        AuthorEntity saved = authorService.createAuthor(TestDataUtil.createTestAuthorA());

        mockMvc.perform(get("/authors/" + saved.getId()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(saved.getId()))
            .andExpect(jsonPath("$.name").value(saved.getName()))
            .andExpect(jsonPath("$.age").value(saved.getAge()));
    }

    @Test
    public void testGetAuthor_NonExistingId_Returns404() throws Exception {
        mockMvc.perform(get("/authors/9999"))
            .andExpect(status().isNotFound());
    }

    // ─── PUT /authors/{id} ───────────────────────────────────────────────────

    @Test
    public void testUpdateAuthor_ExistingId_Returns200WithUpdatedBody() throws Exception {
        AuthorEntity saved = authorService.createAuthor(TestDataUtil.createTestAuthorA());

        AuthorDto updateDto = AuthorDto.builder()
            .name("Completely New Name")
            .age(55)
            .build();
        String json = objectMapper.writeValueAsString(updateDto);

        mockMvc.perform(put("/authors/" + saved.getId())
                .contentType(APPLICATION_JSON)
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(saved.getId()))
            .andExpect(jsonPath("$.name").value("Completely New Name"))
            .andExpect(jsonPath("$.age").value(55));
    }

    @Test
    public void testUpdateAuthor_NonExistingId_Returns404() throws Exception {
        AuthorDto dto = TestDataUtil.createTestAuthorDtoA();
        String json = objectMapper.writeValueAsString(dto);

        mockMvc.perform(put("/authors/9999")
                .contentType(APPLICATION_JSON)
                .content(json))
            .andExpect(status().isNotFound());
    }

    // ─── PATCH /authors/{id} ─────────────────────────────────────────────────

    @Test
    public void testPartialUpdateAuthor_OnlyName_Returns200WithOnlyNameChanged() throws Exception {
        AuthorEntity saved = authorService.createAuthor(TestDataUtil.createTestAuthorA());
        int originalAge = saved.getAge();

        AuthorDto patchDto = AuthorDto.builder()
            .name("Patched Name Only")
            .build();
        String json = objectMapper.writeValueAsString(patchDto);

        mockMvc.perform(patch("/authors/" + saved.getId())
                .contentType(APPLICATION_JSON)
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(saved.getId()))
            .andExpect(jsonPath("$.name").value("Patched Name Only"))
            .andExpect(jsonPath("$.age").value(originalAge));
    }

    @Test
    public void testPartialUpdateAuthor_OnlyAge_Returns200WithOnlyAgeChanged() throws Exception {
        AuthorEntity saved = authorService.createAuthor(TestDataUtil.createTestAuthorA());
        String originalName = saved.getName();

        AuthorDto patchDto = AuthorDto.builder()
            .age(99)
            .build();
        String json = objectMapper.writeValueAsString(patchDto);

        mockMvc.perform(patch("/authors/" + saved.getId())
                .contentType(APPLICATION_JSON)
                .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value(originalName))
            .andExpect(jsonPath("$.age").value(99));
    }

    @Test
    public void testPartialUpdateAuthor_NonExistingId_Returns404() throws Exception {
        String json = objectMapper.writeValueAsString(TestDataUtil.createPatchAuthorDto());

        mockMvc.perform(patch("/authors/9999")
                .contentType(APPLICATION_JSON)
                .content(json))
            .andExpect(status().isNotFound());
    }

    // ─── DELETE /authors/{id} ────────────────────────────────────────────────

    @Test
    public void testDeleteAuthor_ExistingId_Returns204() throws Exception {
        AuthorEntity saved = authorService.createAuthor(TestDataUtil.createTestAuthorA());

        mockMvc.perform(delete("/authors/" + saved.getId()))
            .andExpect(status().isNoContent());
    }

    @Test
    public void testDeleteAuthor_NonExistingId_Returns404() throws Exception {
        mockMvc.perform(delete("/authors/9999"))
            .andExpect(status().isNotFound());
    }

    @Test
    public void testDeleteAuthor_ThenGetOne_Returns404() throws Exception {
        AuthorEntity saved = authorService.createAuthor(TestDataUtil.createTestAuthorA());
        Long id = saved.getId();

        mockMvc.perform(delete("/authors/" + id))
            .andExpect(status().isNoContent());

        mockMvc.perform(get("/authors/" + id))
            .andExpect(status().isNotFound());
    }
}
