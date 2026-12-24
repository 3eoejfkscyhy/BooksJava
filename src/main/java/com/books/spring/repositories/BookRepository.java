package com.books.spring.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.books.spring.models.Book;

import java.util.Optional;


@Repository 
public interface BookRepository extends JpaRepository<Book, String> {

  Optional<Book> findBytitle(String title);

  boolean existsByTitle(String title);

}
