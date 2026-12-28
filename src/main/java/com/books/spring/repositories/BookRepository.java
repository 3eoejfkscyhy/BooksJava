package com.books.spring.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.books.spring.models.Book;
@Repository 
public interface BookRepository extends JpaRepository<Book, String> {}
