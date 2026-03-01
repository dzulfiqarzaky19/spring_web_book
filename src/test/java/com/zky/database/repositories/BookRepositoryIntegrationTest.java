package com.zky.database.repositories;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import com.zky.database.TestDataUtil;
import com.zky.database.domain.entities.AuthorEntity;
import com.zky.database.domain.entities.BookEntity;

@SpringBootTest
@ExtendWith(SpringExtension.class)
public class BookRepositoryIntegrationTest {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;

    @Autowired
    public BookRepositoryIntegrationTest(BookRepository bookRepository,
                                         AuthorRepository authorRepository) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
    }

    // ─── Create & Read ───────────────────────────────────────────────────────

    @Test
    @DirtiesContext
    public void testCreateOneBookAndRecall() {
        AuthorEntity author = authorRepository.save(TestDataUtil.createTestAuthorA());
        BookEntity book = TestDataUtil.createTestBookA(author);

        BookEntity saved = bookRepository.save(book);

        Optional<BookEntity> result = bookRepository.findById(saved.getIsbn());

        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(saved);
    }

    @Test
    @DirtiesContext
    public void testCreateMultipleBooksAndRecall() {
        AuthorEntity author = authorRepository.save(TestDataUtil.createTestAuthorA());

        BookEntity savedA = bookRepository.save(TestDataUtil.createTestBookA(author));
        BookEntity savedB = bookRepository.save(TestDataUtil.createTestBookB(author));
        BookEntity savedC = bookRepository.save(TestDataUtil.createTestBookC(author));

        Iterable<BookEntity> all = bookRepository.findAll();

        assertThat(all).hasSize(3).contains(savedA, savedB, savedC);
    }

    @Test
    @DirtiesContext
    public void testCreateBookWithoutAuthor() {
        // Books can be saved without an author
        BookEntity book = TestDataUtil.createTestBookA(null);
        BookEntity saved = bookRepository.save(book);

        Optional<BookEntity> result = bookRepository.findById(saved.getIsbn());

        assertThat(result).isPresent();
        assertThat(result.get().getAuthor()).isNull();
    }

    // ─── Update ──────────────────────────────────────────────────────────────

    @Test
    @DirtiesContext
    public void testUpdateBook_TitleChanged() {
        AuthorEntity author = authorRepository.save(TestDataUtil.createTestAuthorA());
        bookRepository.save(TestDataUtil.createTestBookA(author));

        // Save with same ISBN, different title — acts as upsert
        BookEntity updated = bookRepository.save(TestDataUtil.updateTestBookA(author));

        Optional<BookEntity> result = bookRepository.findById(updated.getIsbn());

        assertThat(result).isPresent();
        assertThat(result.get().getTitle()).isEqualTo(updated.getTitle());
    }

    @Test
    @DirtiesContext
    public void testUpdateBook_AuthorChanged() {
        AuthorEntity authorA = authorRepository.save(TestDataUtil.createTestAuthorA());
        AuthorEntity authorB = authorRepository.save(TestDataUtil.createTestAuthorB());

        bookRepository.save(TestDataUtil.createTestBookA(authorA));

        // Save same ISBN linked to authorB now
        BookEntity updated = bookRepository.save(TestDataUtil.createTestBookA(authorB));

        Optional<BookEntity> result = bookRepository.findById(updated.getIsbn());

        assertThat(result).isPresent();
        assertThat(result.get().getAuthor().getId()).isEqualTo(authorB.getId());
    }

    // ─── Delete ──────────────────────────────────────────────────────────────

    @Test
    @DirtiesContext
    public void testDeleteBook() {
        AuthorEntity author = authorRepository.save(TestDataUtil.createTestAuthorA());
        BookEntity book = bookRepository.save(TestDataUtil.createTestBookA(author));

        bookRepository.deleteById(book.getIsbn());

        Optional<BookEntity> result = bookRepository.findById(book.getIsbn());
        assertThat(result).isEmpty();
    }

    @Test
    @DirtiesContext
    public void testDeleteBook_DoesNotDeleteAuthor() {
        AuthorEntity author = authorRepository.save(TestDataUtil.createTestAuthorA());
        BookEntity book = bookRepository.save(TestDataUtil.createTestBookA(author));

        bookRepository.deleteById(book.getIsbn());

        // Author should still exist after book is deleted
        Optional<AuthorEntity> result = authorRepository.findById(author.getId());
        assertThat(result).isPresent();
    }
}
