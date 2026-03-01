package com.zky.database.services;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.zky.database.domain.entities.AuthorEntity;

public interface AuthorService {
    AuthorEntity createAuthor(AuthorEntity author);

    Page<AuthorEntity> findAll(Pageable pageable);

    Optional<AuthorEntity> findOne(Long id);

    boolean exists(Long id);

    AuthorEntity updateAuthor(Long id, AuthorEntity author);

    AuthorEntity partialUpdateAuthor(Long id, AuthorEntity authorEntity);

    void deleteAuthor(Long id);
}
