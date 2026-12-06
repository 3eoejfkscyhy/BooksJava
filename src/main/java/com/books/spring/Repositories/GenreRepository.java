package com.books.spring.repositories;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.books.spring.models.Genre;

@Repository 
public interface GenreRepository extends JpaRepository<Genre,Long> {

   Optional<Genre> findByGenreName(String genreName);
   Optional<Genre> findByGenreID(Long genreID);

   boolean existsByGenreNameIgnoreCase(String genreName);
   boolean existsByGenreName(String genreName);
}
