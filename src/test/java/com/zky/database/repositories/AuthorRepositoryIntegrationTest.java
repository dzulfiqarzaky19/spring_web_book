package com.zky.database.repositories;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import com.zky.database.TestDataUtil;
import com.zky.database.domain.entities.AuthorEntity;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ExtendWith(SpringExtension.class)
public class AuthorRepositoryIntegrationTest {

    private final AuthorRepository authorRepository;

    @Autowired
    public AuthorRepositoryIntegrationTest(AuthorRepository authorRepository) {
        this.authorRepository = authorRepository;
    }

    // ─── Create & Read ───────────────────────────────────────────────────────

    @Test
    @DirtiesContext
    public void testCreateOneAuthorAndRecall() {
        AuthorEntity author = TestDataUtil.createTestAuthorA();
        AuthorEntity saved = authorRepository.save(author);

        Optional<AuthorEntity> result = authorRepository.findById(saved.getId());

        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(saved);
    }

    @Test
    @DirtiesContext
    public void testCreateMultipleAuthorsAndRecall() {
        AuthorEntity authorA = authorRepository.save(TestDataUtil.createTestAuthorA());
        AuthorEntity authorB = authorRepository.save(TestDataUtil.createTestAuthorB());
        AuthorEntity authorC = authorRepository.save(TestDataUtil.createTestAuthorC());

        Iterable<AuthorEntity> all = authorRepository.findAll();

        assertThat(all).hasSize(3).contains(authorA, authorB, authorC);
    }

    // ─── Update ──────────────────────────────────────────────────────────────

    @Test
    @DirtiesContext
    public void testAuthorIsUpdated() {
        // Save initial author
        AuthorEntity author = authorRepository.save(TestDataUtil.createTestAuthorA());

        // Update it in-place — keep the same ID, change fields
        author.setName("Updated Name");
        author.setAge(99);
        authorRepository.save(author);

        Optional<AuthorEntity> result = authorRepository.findById(author.getId());

        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("Updated Name");
        assertThat(result.get().getAge()).isEqualTo(99);
    }

    // ─── Delete ──────────────────────────────────────────────────────────────

    @Test
    @DirtiesContext
    public void testAuthorCanBeDeleted() {
        AuthorEntity saved = authorRepository.save(TestDataUtil.createTestAuthorA());

        authorRepository.deleteById(saved.getId());

        Optional<AuthorEntity> result = authorRepository.findById(saved.getId());
        assertThat(result).isEmpty();
    }

    // ─── Custom query ─────────────────────────────────────────────────────────

    @Test
    @DirtiesContext
    public void testFindByAgeLessThan_ReturnsOnlyMatchingAuthors() {
        // A=80, B=44, C=32 — only B and C are less than 50
        authorRepository.save(TestDataUtil.createTestAuthorA()); // age 80 — excluded
        AuthorEntity savedB = authorRepository.save(TestDataUtil.createTestAuthorB()); // age 44 — included
        AuthorEntity savedC = authorRepository.save(TestDataUtil.createTestAuthorC()); // age 32 — included

        Iterable<AuthorEntity> result = authorRepository.findByAgeLessThan(50);

        assertThat(result).hasSize(2).contains(savedB, savedC);
    }

    @Test
    @DirtiesContext
    public void testFindByAgeLessThan_NoMatches_ReturnsEmpty() {
        authorRepository.save(TestDataUtil.createTestAuthorA()); // age 80

        Iterable<AuthorEntity> result = authorRepository.findByAgeLessThan(10);

        assertThat(result).isEmpty();
    }
}
