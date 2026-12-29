package com.books.spring.repositories;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase.Replace;

import com.books.spring.misc.BooksJavaFunctions;
import com.books.spring.models.*;
import com.books.spring.models.UserBook.Status;
import java.util.List;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;


@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = Replace.NONE)
public class User_UserBookRepositoryTests {
    @Autowired
    private UserBookRepository userBookRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private BookRepository bookRepository;

     @Test 
    void findByUserIDFindsUserWithThatID()
    {
       userRepository.save(User.builder().userID(1L).username("Hoper444").email("Hoperf4f4f4@Hotmail.com").password("f4f4f4f4f4f4").status("yea").balance(new BigDecimal(0.00)).build());
       userRepository.save(User.builder().userID(2L).username("Salmojh").email("FixSalm33@Hotmail.com").password("HIyg77h8j").status("fish").balance(new BigDecimal(9.00)).build());

       Optional<User> foundUser = userRepository.findById(2L);
       assertThat(foundUser.isPresent());
       assertEquals(2L, foundUser.get().getUserID());
       assertEquals("Salmojh", foundUser.get().getUsername());
       assertEquals("FixSalm33@Hotmail.com", foundUser.get().getEmail());
       assertEquals("HIyg77h8j", foundUser.get().getPassword());
       assertEquals("fish", foundUser.get().getStatus());
       foundUser = userRepository.findByUserID(9999L);
       assertThat(foundUser.isEmpty());

    }
         @Test 
    void findByUserIDForUpdateFindsUserWithThatID()
    {
       userRepository.save(User.builder().userID(1L).username("Hoper444").email("Hoperf4f4f4@Hotmail.com").password("f4f4f4f4f4f4").status("yea").balance(new BigDecimal(0.00)).build());
       userRepository.save(User.builder().userID(2L).username("Salmojh").email("FixSalm33@Hotmail.com").password("HIyg77h8j").status("fish").balance(new BigDecimal(9.00)).build());

       Optional<User> foundUser = userRepository.findByUserIDForUpdate(1L);
       assertThat(foundUser.isPresent());
       assertEquals(1L, foundUser.get().getUserID());
       assertEquals("Hoper444", foundUser.get().getUsername());
       assertEquals("Hoperf4f4f4@Hotmail.com", foundUser.get().getEmail());
       assertEquals("f4f4f4f4f4f4", foundUser.get().getPassword());
       assertEquals("yea", foundUser.get().getStatus());
       foundUser = userRepository.findByUserIDForUpdate(9999L);
       assertThat(foundUser.isEmpty());

    }
    
    @Test 
    void existsByEmailFindsIfUserWithThatEmailExists()
    {
        assertFalse(userRepository.existsByEmail("FixSalm33@Hotmail.com"));
        userRepository.save( userRepository.save(User.builder().userID(2L).username("Salmojh").email("FixSalm33@Hotmail.com").password("HIyg77h8j").status("fish").balance(new BigDecimal(9.00)).build()));
        assertTrue(userRepository.existsByEmail("FixSalm33@Hotmail.com"));
    }
   
    @Test 
   void existsByUsernameFindsIfUserWithThatUsernameExists()
    {
        assertFalse(userRepository.existsByUsername("Salmojh"));
        userRepository.save( userRepository.save(User.builder().userID(2L).username("Salmojh").email("FixSalm33@Hotmail.com").password("HIyg77h8j").status("fish").balance(new BigDecimal(9.00)).build()));
        assertTrue(userRepository.existsByUsername("Salmojh"));
    }

         @Test
    void findByUser_UserIDFindsUserBookThatAreConnectedToGivenUser()
    {
       userBookRepository.save(UserBook.builder()
  .user(BooksJavaFunctions.findUserSeeder(userRepository,1L))
  .book(BooksJavaFunctions.findBookSeeder(bookRepository,"9788178530857"))
  .readingStatus(Status.Rented)
  .lastReadTo(30L)
  .bookLength(BooksJavaFunctions.findBookSeeder(bookRepository,"9788178530857").getBookLength())
  .readingPercentage(BooksJavaFunctions.percentageRead(30L,BooksJavaFunctions.findBookSeeder(bookRepository,"9788178530857").getBookLength()))
  .build());

  userBookRepository.save(UserBook.builder()
  .user(BooksJavaFunctions.findUserSeeder(userRepository,2L))
  .book(BooksJavaFunctions.findBookSeeder(bookRepository,"9788178530857"))
  .readingStatus(Status.Owned)
  .lastReadTo(57L)
  .bookLength(BooksJavaFunctions.findBookSeeder(bookRepository,"9788178530857").getBookLength())
  .readingPercentage(BooksJavaFunctions.percentageRead(57L,BooksJavaFunctions.findBookSeeder(bookRepository,"9788178530857").getBookLength()))
  .build());

       List<UserBook> foundUserBooks = userBookRepository.findByUser_UserID(1L);
       assertFalse(foundUserBooks.isEmpty());
       UserBook foundUserBook = foundUserBooks.getFirst();
       assertEquals(1L,foundUserBook.getUser().getUserID());
       assertEquals(Status.Rented,foundUserBook.getReadingStatus());
       assertEquals(30L,foundUserBook.getLastReadTo());
       foundUserBooks = userBookRepository.findByUser_UserID(9999L);
       assertTrue(foundUserBooks.isEmpty());
    }
}
