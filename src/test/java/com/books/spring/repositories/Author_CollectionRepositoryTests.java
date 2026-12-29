package com.books.spring.repositories;

import static org.assertj.core.api.Assertions.assertThat;
import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase.Replace;
import org.springframework.test.context.ActiveProfiles;

import com.books.spring.models.*;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = Replace.NONE)
public class Author_CollectionRepositoryTests {
    @Autowired
    private AuthorRepository authorRepository;
    @Autowired
    private CollectionRepository collectionRepository;
    @Autowired
    private UserRepository userRepository;

    @Test 
    void findByfirstNameFindsAuthorWithThatFirstName()
    {
       authorRepository.save(Author.builder().authorID(1L).firstName("Cixin").lastName("Liu").DOB(LocalDate.of(1963, 6, 23)).booksWritten(9).build());
       authorRepository.save(Author.builder().authorID(2L).firstName("Jamie").lastName("Oliver").DOB(LocalDate.of(1975,5,27)).booksWritten(284).build());

       Optional<Author> foundAuthor = authorRepository.findByfirstName("Jamie");
       assertThat(foundAuthor.isPresent());
       assertEquals(2L, foundAuthor.get().getAuthorID());
       assertEquals("Jamie", foundAuthor.get().getFirstName());
       assertEquals("Oliver", foundAuthor.get().getLastName());

       foundAuthor = authorRepository.findByfirstName("Dan");
       assertThat(foundAuthor.isEmpty());
    }
 
     @Test 
    void findByAuthorIDFindsAuthorWithThatID()
    {
       authorRepository.save(Author.builder().authorID(1L).firstName("Cixin").lastName("Liu").DOB(LocalDate.of(1963, 6, 23)).booksWritten(9).build());
       authorRepository.save(Author.builder().authorID(2L).firstName("Jamie").lastName("Oliver").DOB(LocalDate.of(1975,5,27)).booksWritten(284).build());

       Optional<Author> foundAuthor = authorRepository.findByAuthorID(1L);
       assertThat(foundAuthor.isPresent());
       assertEquals(1L, foundAuthor.get().getAuthorID());
       assertEquals("Cixin", foundAuthor.get().getFirstName());
       assertEquals("Liu", foundAuthor.get().getLastName());
       
       foundAuthor = authorRepository.findByAuthorID(9999L);
       assertThat(foundAuthor.isEmpty());
    }

    @Test 
    void existsByAuthorIDFindsIfAuthorWithThatIDExists()
    {
        assertFalse(authorRepository.existsByAuthorID(9999L));
        authorRepository.save(Author.builder().authorID(1L).firstName("Cixin").lastName("Liu").DOB(LocalDate.of(1963, 6, 23)).booksWritten(9).build());
        assertTrue(authorRepository.existsByAuthorID(1L));
    }
 
     @Test 
    void findByCollectionIDFindsCollectionWithThatID()
    {
       collectionRepository.save(Collection.builder().collectionID(1L).collectionName("Football Memoirs").user(userRepository.findById(1L).orElse(null)).books(null).build());
       collectionRepository.save(Collection.builder().collectionID(3L).collectionName("Summer Books").user(userRepository.findById(1L).orElse(null)).books(null).build());

       Optional<Collection> foundCollection = collectionRepository.findByCollectionID(3L);
       assertThat(foundCollection.isPresent());
       assertEquals("Summer Books" , foundCollection.get().getCollectionName());

       foundCollection = collectionRepository.findByCollectionID(9999L);
       assertThat(foundCollection.isEmpty());
    }

    @Test 
    void existsByCollectionIDFindsIfCollectionWithThatIDExists()
    {
         assertFalse(collectionRepository.existsByCollectionID(9999L));
         collectionRepository.save(Collection.builder().collectionID(3L).collectionName("Summer Books").user(userRepository.findById(1L).orElse(null)).books(null).build());
          assertTrue(collectionRepository.existsByCollectionID(3L));
    }
}
