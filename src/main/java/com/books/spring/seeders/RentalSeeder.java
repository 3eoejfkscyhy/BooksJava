package com.books.spring.seeders;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import com.books.spring.misc.BooksJavaFunctions;
import com.books.spring.misc.BooksJavaConstants.LogMessages;
import com.books.spring.misc.BooksJavaConstants.SeederOrder;
import com.books.spring.models.Rental;
import com.books.spring.models.UserBook.Status;
import com.books.spring.models.Rental.RentalStatus;
import com.books.spring.repositories.*;

import  lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;



@Slf4j
@Component 
@RequiredArgsConstructor
@Order(SeederOrder.RENTAL)
public class RentalSeeder implements CommandLineRunner {
     private final RentalRepository rentalRepo;
     private final UserRepository userRepo;
     private final BookRepository bookRepo;
     @Override
     public void run(String... args) throws Exception  {
        if(rentalRepo.count()>0)
        {
            log.info(LogMessages.RENTAL_ALREADY_EXISTS);
            return;  
        }

     Rental rental = Rental.builder()
     .rentedAt(LocalDateTime.now())
     .dueAt(LocalDateTime.now().plusDays(7L))
     .status(RentalStatus.Active)
     .previousStatus(Status.Wishlisted)
     .user(BooksJavaFunctions.findUserSeeder(userRepo,1L))
     .book(BooksJavaFunctions.findBookSeeder(bookRepo,"9788178530857"))
     .build();

         rentalRepo.save(rental);
     
     log.info(LogMessages.RENTAL_SEEDED);
   }

}

