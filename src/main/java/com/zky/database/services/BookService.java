package com.zky.database.services;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.zky.database.domain.entities.BookEntity;

public interface BookService {
    BookEntity createUpdateBook(String isbn, BookEntity book);
    
    Page<BookEntity> findAll(Pageable pageable);

    Optional<BookEntity> findById(String isbn);

    boolean exists(String isbn);

    void deleteBook(String isbn);
}
