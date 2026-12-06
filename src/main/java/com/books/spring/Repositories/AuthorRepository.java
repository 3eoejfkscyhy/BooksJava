package com.books.spring.repositories;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.books.spring.models.Author;

@Repository 
public interface AuthorRepository extends JpaRepository<Author,Long> {

   Optional<Author> findByfirstName(String firstName);
   Optional<Author> findBylastName(String lastName);
   Optional<Author> findByfirstNameAndLastName(String firstName,String lastName);
   Optional<Author> findByAuthorID(Long authorID);
   boolean existsByAuthorID(Long authorID);
}