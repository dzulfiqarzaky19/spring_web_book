package com.zky.database.repositories;

// import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

import com.zky.database.domain.entities.AuthorEntity;

@Repository
public interface AuthorRepository extends CrudRepository<AuthorEntity, Long>, PagingAndSortingRepository<AuthorEntity, Long> {
    public Iterable<AuthorEntity> findByAgeLessThan(int age);

    // @Query("SELECT a FROM Author a WHERE a.age > ?1") // greater than first parameters
    // public Iterable<AuthorEntity> findByAgeGreaterThan(int age);
}
