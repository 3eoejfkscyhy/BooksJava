package com.books.spring.repositories;

import static org.assertj.core.api.Assertions.assertThat;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase.Replace;

import com.books.spring.models.*;
import com.books.spring.models.Rental.RentalStatus;
import com.books.spring.models.UserBook.Status;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;


@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = Replace.NONE)
public class Genre_RentalRepositoryTests {
    @Autowired
    private GenreRepository genreRepository;
    @Autowired
    private RentalRepository rentalRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private BookRepository bookRepository;

    @Test 
    void findByGenreNameFindsGenreWithThatName()
    {
       genreRepository.save(Genre.builder().genreID(1L).genreName("Cookbook").build());
       genreRepository.save(Genre.builder().genreID(2L).genreName("Manga").build());

       Optional<Genre> foundGenre = genreRepository.findByGenreName("Manga");
       assertThat(foundGenre.isPresent());
       assertEquals(2L, foundGenre.get().getGenreID());
       assertEquals("Manga", foundGenre.get().getGenreName());
       foundGenre = genreRepository.findByGenreName("Novel");
       assertThat(foundGenre.isEmpty());

    }

     @Test 
    void findByGenreIDFindsGenreWithThatID()
    {
       genreRepository.save(Genre.builder().genreID(1L).genreName("Cookbook").build());
       genreRepository.save(Genre.builder().genreID(2L).genreName("Manga").build());

       Optional<Genre> foundGenre = genreRepository.findById(1L);
       assertThat(foundGenre.isPresent());
       assertEquals(1L, foundGenre.get().getGenreID());
       assertEquals("Cookbook", foundGenre.get().getGenreName());
       foundGenre = genreRepository.findByGenreID(9999L);
       assertThat(foundGenre.isEmpty());

    }
    
    @Test 
    void existsByGenreNameIgnoreCaseFindsIfGenreWithThatNameExists()
    {
        assertFalse(genreRepository.existsByGenreNameIgnoreCase("Satire"));
        genreRepository.save(Genre.builder().genreID(2L).genreName("Manga").build());
        assertTrue(genreRepository.existsByGenreNameIgnoreCase("Manga"));
    }
   
    
    @Test
    void findAllByStatusAndDueAtLessThanEqualAndIsDeletedFalseFindsRentalsThatMatchTheRequestedParameters()
    {
       rentalRepository.save(Rental.builder().rentalID(1L).rentedAt(LocalDateTime.now().plusDays(7L)).dueAt(LocalDateTime.now()).status(RentalStatus.Active).previousStatus(Status.Wishlisted).user(userRepository.findById(1L).orElse(null)).book(bookRepository.findById("9788178530857").orElse(null)).build());
       List<Rental> foundRentals = rentalRepository.findAllByStatusAndDueAtLessThanEqualAndIsDeletedFalse(RentalStatus.Active,LocalDateTime.now());
       assertFalse(foundRentals.isEmpty());
       Rental foundRental = foundRentals.getFirst();
       assertEquals(1L,foundRental.getRentalID());
       assertEquals(RentalStatus.Active,foundRental.getStatus());
       foundRentals = rentalRepository.findAllByStatusAndDueAtLessThanEqualAndIsDeletedFalse(RentalStatus.Returned,LocalDateTime.now());
       assertTrue(foundRentals.isEmpty());
    }

     @Test
    void findByUser_UserIDFindsRentalsThatAreConnectedToGivenUser()
    {
       rentalRepository.save(Rental.builder().rentalID(1L).rentedAt(LocalDateTime.now().plusDays(7L)).dueAt(LocalDateTime.now()).status(RentalStatus.Active).previousStatus(Status.Wishlisted).user(userRepository.findById(1L).orElse(null)).book(bookRepository.findById("9788178530857").orElse(null)).build());
       List<Rental> foundRentals = rentalRepository.findByUser_UserID(1L);
       assertFalse(foundRentals.isEmpty());
       Rental foundRental = foundRentals.getFirst();
       assertEquals(1L,foundRental.getRentalID());
       assertEquals(RentalStatus.Active,foundRental.getStatus());
       foundRentals = rentalRepository.findByUser_UserID(9999L);
       assertTrue(foundRentals.isEmpty());
    }

    @Test 
    void existsActiveRentalFindsIfGivenRentalIsActive()
    {
        assertFalse(rentalRepository.existsActiveRental(1L,"9788178530857",RentalStatus.Returned));
        rentalRepository.save(Rental.builder().rentalID(1L).rentedAt(LocalDateTime.now().plusDays(7L)).dueAt(LocalDateTime.now()).status(RentalStatus.Returned).previousStatus(Status.Wishlisted).user(userRepository.findById(1L).orElse(null)).book(bookRepository.findById("9788178530857").orElse(null)).build());
        assertTrue(rentalRepository.existsActiveRental(1L,"9788178530857", RentalStatus.Returned));
    }
}
