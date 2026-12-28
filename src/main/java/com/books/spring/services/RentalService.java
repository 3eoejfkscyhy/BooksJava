package com.books.spring.services;

import com.books.spring.dtos.RentalDTO;
import com.books.spring.dtos.RentalRequestDTO;
import com.books.spring.exception.*;
import com.books.spring.mappers.RentalMapper;
import com.books.spring.misc.BooksJavaFunctions;
import com.books.spring.misc.BooksJavaConstants.ExceptionMessages;
import com.books.spring.misc.BooksJavaConstants.ValidationRules;
import com.books.spring.models.*;
import com.books.spring.models.Rental.RentalStatus;
import com.books.spring.repositories.*;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class RentalService {
    private final RentalRepository rentalRepository;
    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final RentalMapper rentalMapper;
    private final UserBookService userBookService;
    

    public List<RentalDTO> getAll() {
        return rentalRepository.findAll().stream()
        .filter(rental->!rental.getIsDeleted())
                .map(rentalMapper::toDto)
                .toList();
    }

    public RentalDTO getByID(Long rentalID) {
        return rentalMapper.toDto(findRental(rentalID));
    }

        public List<RentalDTO> getByUserID(Long userID) {
        return rentalRepository.findByUser_UserID(userID).stream()
                .filter(rental->!rental.getIsDeleted())
                .map(rentalMapper::toDto)
                .toList();
    }

    public RentalDTO create(RentalRequestDTO dto) {
        Rental rental = new Rental();
        User user = userRepository.findByUserIDForUpdate(dto.userID())
                .orElseThrow(() -> new NotFoundException(
                        ExceptionMessages.GIVEN_USER_NOT_FOUND.formatted(dto.userID())));
        Book book = BooksJavaFunctions.findBook(bookRepository,dto.isbn());

        BigDecimal price = book.isFree() ? BigDecimal.ZERO : book.getRentalPrice();

        if(book.getBookType() != Book.BookType.EBook) {
            throw new BadRequestException(ExceptionMessages.ONLY_EBOOKS_ARE_RENTABLE);
        }
        if(user.getBalance().compareTo(price) < 0) {
            throw new BadRequestException( ExceptionMessages.INSUFFICIENT_BALANCE_TO_RENT);
        }
        if(rentalRepository.existsActiveRental(user.getUserID(), book.getIsbn(), Rental.RentalStatus.Active)) {
            throw new ConflictException(ExceptionMessages.USER_HAS_BOOK_RENTED_ALREADY);
        }

        rental.setUser(user);
        rental.setBook(book);
        LocalDateTime rentedAt = LocalDateTime.now();
        rental.setRentedAt(rentedAt);
        rental.setDueAt(rentedAt.plusDays(ValidationRules.RENTAL_LENGHT));
        rental.setStatus(Rental.RentalStatus.Active);
        UserBook.Status previousStatus = userBookService.markRented(user.getUserID(), book.getIsbn());
        rental.setPreviousStatus(previousStatus);
        user.setBalance(user.getBalance().subtract(price));
        userRepository.save(user);
        return rentalMapper.toDto(rentalRepository.save(rental));
    }

    public RentalDTO returnBook(Long rentalID) {
        Rental rental = findRental(rentalID);

        if(rental.getStatus() == Rental.RentalStatus.Returned) {
            throw new ConflictException(ExceptionMessages.USER_ALREADY_HAS_RETURNED_BOOK);
        }

        rental.setReturnedAt(LocalDateTime.now());
        rental.setStatus(Rental.RentalStatus.Returned);
        userBookService.restoreStatus(rental.getUser().getUserID(), rental.getBook().getIsbn(), rental.getPreviousStatus());
        return rentalMapper.toDto(rentalRepository.save(rental));
    }

    @Scheduled(fixedDelay = 60000)
    public void expireOverdueRental() {
        LocalDateTime now = LocalDateTime.now();
        List<Rental> overdueRentals = rentalRepository.findAllByStatusAndDueAtLessThanEqualAndIsDeletedFalse(Rental.RentalStatus.Active, now);

        for(Rental rental : overdueRentals) {
            rental.setStatus(Rental.RentalStatus.Expired);
            userBookService.restoreStatus(rental.getUser().getUserID(), rental.getBook().getIsbn(), rental.getPreviousStatus());
            rentalRepository.save(rental);
        }
    }

     public void delete(Long rentalID) {
        Rental rental = findRental(rentalID);
        if(rental.getStatus()==RentalStatus.Active)
        {
            throw new ConflictException(ExceptionMessages.CANNOT_DELETE_ACTIVE_RENTAL);
        }
        else rental.setIsDeleted(true);
        rentalRepository.save(rental);
    }

    private Rental findRental(Long rentalID) {
        return rentalRepository.findById(rentalID)
                .filter(rental -> !rental.getIsDeleted())
                .orElseThrow(() -> new NotFoundException(ExceptionMessages.GIVEN_RENTAL_NOT_FOUND.formatted(rentalID)));
    }
}