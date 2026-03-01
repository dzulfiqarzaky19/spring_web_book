package com.zky.database.services.impl;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.zky.database.domain.entities.AuthorEntity;
import com.zky.database.domain.entities.BookEntity;
import com.zky.database.repositories.AuthorRepository;
import com.zky.database.repositories.BookRepository;
import com.zky.database.services.BookService;

@Service
public class BookServiceImpl implements BookService {

    private BookRepository bookRepository;
    private AuthorRepository authorRepository;

    public BookServiceImpl(BookRepository bookRepository, AuthorRepository authorRepository) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
    }

    @Override
    public BookEntity createUpdateBook(String isbn, BookEntity book) {
        book.setIsbn(isbn);
        resolveAuthor(book);
        return bookRepository.save(book);
    }

    @Override
    public Page<BookEntity> findAll(Pageable pageable) {
        return bookRepository.findAll(pageable);
    }

    @Override
    public Optional<BookEntity> findById(String isbn) {
        return bookRepository.findById(isbn);
    }

    @Override
    public boolean exists(String isbn) {
        return bookRepository.existsById(isbn);
    }

    @Override
    public void deleteBook(String isbn) {
        bookRepository.deleteById(isbn);
    }

 
    private void resolveAuthor(BookEntity book) {
        AuthorEntity authorFromRequest = book.getAuthor();
        if (authorFromRequest != null && authorFromRequest.getId() != null) {
            AuthorEntity managedAuthor = authorRepository.findById(authorFromRequest.getId())
                    .orElseThrow(() -> new RuntimeException("Author not found with id: " + authorFromRequest.getId()));

            if (authorFromRequest.getName() != null) managedAuthor.setName(authorFromRequest.getName());
            if (authorFromRequest.getAge() != null) managedAuthor.setAge(authorFromRequest.getAge());

            book.setAuthor(managedAuthor);
        }
    }
}
