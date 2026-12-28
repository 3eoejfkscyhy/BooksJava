package com.books.spring.services;

import com.books.spring.dtos.UserBookDTO;
import com.books.spring.dtos.UserBookCreateDTO;
import com.books.spring.exception.*;
import com.books.spring.mappers.UserBookMapper;
import com.books.spring.misc.BooksJavaFunctions;
import com.books.spring.misc.UserBookId;
import com.books.spring.misc.BooksJavaConstants.ExceptionMessages;
import com.books.spring.models.*;
import com.books.spring.models.UserBook.Status;
import com.books.spring.repositories.*;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class UserBookService {
    private final UserBookRepository userBookRepository;
    private final UserBookMapper userBookMapper;
    private final UserRepository userRepository;
    private final BookRepository bookRepository;

    public List<UserBookDTO> getByUserID(Long userID) {
        return userBookRepository.findByUser_UserID(userID).stream()
                .filter(userBook->!userBook.getIsDeleted())
                .map(userBookMapper::toDto)
                .toList();
    }

    public UserBookDTO purchase(long userID, String isbn) {
        User user = userRepository.findByUserIDForUpdate(userID)
                .orElseThrow(() -> new NotFoundException(ExceptionMessages.GIVEN_USER_NOT_FOUND.formatted(userID)));
        Book book = BooksJavaFunctions.findBook(bookRepository,isbn);

        BigDecimal price = book.isFree() ? BigDecimal.ZERO : book.getPrice();

        if(book.getBookType() != Book.BookType.EBook) {
            throw new BadRequestException(ExceptionMessages.ONLY_EBOOK_CAN_BE_PURCHASED);
        }

        UserBookId id = new UserBookId(userID, isbn);
        UserBook userBook = userBookRepository.findById(id).orElse(null);

        if(userBook != null && (userBook.getReadingStatus() != UserBook.Status.Wishlisted && userBook.getReadingStatus() != UserBook.Status.PreviouslyOwned && userBook.getReadingStatus() != UserBook.Status.Read) && !userBook.getIsDeleted()) {
            throw new ConflictException(ExceptionMessages.BOOK_IS_ALREADY_OWNED_BY_USER);
        }
        if(user.getBalance().compareTo(price) < 0) {
            throw new BadRequestException(ExceptionMessages.INSUFFICIENT_BALANCE);
        }

        user.setBalance(user.getBalance().subtract(price));
        userRepository.save(user);

        if(userBook == null) {
            userBook = UserBook.builder()
                    .user(user)
                    .book(book)
                     .bookLength(book.getBookLength())
                     .readingStatus(UserBook.Status.Owned)
                     .lastReadTo(0L)
                     .readingPercentage(BooksJavaFunctions.percentageRead(0L, book.getBookLength()))
                    .build();
        }
        else {
            userBook.setIsDeleted(false);
            userBook.setReadingStatus(UserBook.Status.Owned);
            userBook.setBookLength(book.getBookLength());
        }

        return userBookMapper.toDto(userBookRepository.save(userBook));
    }

    public UserBookDTO create(UserBookCreateDTO dto) {
        User user = BooksJavaFunctions.findUser(userRepository,dto.userID());
        Book book = BooksJavaFunctions.findBook(bookRepository,dto.isbn());
        UserBookId id = new UserBookId(user.getUserID(), book.getIsbn());

        if(dto.readingStatus() == UserBook.Status.Owned || dto.readingStatus() == UserBook.Status.Rented) {
            throw new BadRequestException(ExceptionMessages.INVALID_READING_STATUS);
        }
        if(book.getBookType() == Book.BookType.EBook && dto.readingStatus() == UserBook.Status.Read) {
            throw new BadRequestException(ExceptionMessages.INVALID_READING_STATUS);
        }

        UserBook userBook = userBookRepository.findById(id).orElse(null);

        if(userBook != null && !userBook.getIsDeleted()) {
            throw new ConflictException(ExceptionMessages.USER_HAS_BOOK_IN_READING_LIST);
        }
         if(userBook == null) {
             userBook = UserBook.builder()
                     .user(user)
                     .book(book)
                     .bookLength(book.getBookLength())
                     .readingStatus(dto.readingStatus())
                     .lastReadTo(0L)
                     .readingPercentage(BooksJavaFunctions.percentageRead(0L, book.getBookLength()))
                     .build();
         }
         else {
             userBook.setIsDeleted(false);
             userBook.setReadingStatus(dto.readingStatus());
             userBook.setLastReadTo(0L);
             userBook.setBookLength(book.getBookLength());
             userBook.setReadingPercentage(BooksJavaFunctions.percentageRead(0L, book.getBookLength()));
         }

        return userBookMapper.toDto(userBookRepository.save(userBook));
    }

    public UserBookDTO update(Long userID, String isbn,Status readingStatus, Long lastReadTo) {
        UserBookId userBookID = new UserBookId(userID, isbn);
        Book book = BooksJavaFunctions.findBook(bookRepository, isbn);
        Long bookPages = book.getBookLength();

        UserBook userBook = userBookRepository.findById(userBookID)
                .filter(relation -> !relation.getIsDeleted())
                .orElseThrow(() -> new NotFoundException(ExceptionMessages.USER_BOOK_RELATIONSHIP_NOT_FOUND));
        UserBook.Status currentStatus = userBook.getReadingStatus();

        if(book.getBookType() == Book.BookType.EBook) {
            if(currentStatus != UserBook.Status.Owned && currentStatus != UserBook.Status.Rented) {
                throw new ConflictException(ExceptionMessages.BOOK_IS_NOT_AVAILABLE_TO_USER);
            }
        }
        else {
            if (currentStatus != UserBook.Status.Wishlisted && currentStatus != UserBook.Status.PreviouslyOwned && currentStatus != UserBook.Status.Read) {
                throw new BadRequestException(ExceptionMessages.INVALID_READING_STATUS);
            }
        }
        Boolean readingStatusUpdated = readingStatus != null && readingStatus != userBook.getReadingStatus();
        Boolean lastReadToUpdated = lastReadTo != null && lastReadTo != userBook.getLastReadTo();
        
        if(lastReadToUpdated && readingStatusUpdated) throw new ConflictException(ExceptionMessages.CANNOT_UPDATE_LAST_READ_TO_AND_STATUS_AT_THE_SAME_TIME);
        
        if(lastReadToUpdated)
        {
                 if(lastReadTo>bookPages) {
            throw new ConflictException(ExceptionMessages.GIVEN_READ_PAGE_MORE_THAN_AVAILABLE);
        }
                if(currentStatus == UserBook.Status.PreviouslyOwned || currentStatus == UserBook.Status.Wishlisted) {
             throw new ConflictException(ExceptionMessages.CANT_UPDATE_WISHLISTED_PREVIOUSLY_OWNED_LAST_READ_PAGE);
        }
        userBook.setLastReadTo(lastReadTo);
        userBook.setBookLength(bookPages);
        userBook.setReadingPercentage(BooksJavaFunctions.percentageRead(lastReadTo, bookPages));
        }
        
        if(readingStatusUpdated && currentStatus == Status.Rented)  throw new ConflictException(ExceptionMessages.CANNOT_CHANGE_READING_STATUS_OF_RENTED_BOOK_THROUGH_UPDATE);
        if(readingStatusUpdated && currentStatus != Status.Rented) userBook.setReadingStatus(readingStatus);
        
        return userBookMapper.toDto(userBookRepository.save(userBook));
    }


    public UserBook.Status markRented(Long userID, String isbn) {
        User user = BooksJavaFunctions.findUser(userRepository, userID);
        Book book = BooksJavaFunctions.findBook(bookRepository, isbn);

        UserBookId id = new UserBookId(userID, isbn);

        UserBook userBook = userBookRepository.findById(id).orElse(null);
        UserBook.Status previousStatus = null;

        if (userBook == null) {
            userBook = UserBook.builder()
                    .user(user)
                     .book(book)
                     .lastReadTo(0L)
                     .bookLength(book.getBookLength())
                     .readingStatus(UserBook.Status.Rented)
                     .readingPercentage(BooksJavaFunctions.percentageRead(0L, book.getBookLength()))
                     .build();
        } else {
            previousStatus = userBook.getIsDeleted() ? null : userBook.getReadingStatus();
            userBook.setIsDeleted(false);
            userBook.setReadingStatus(UserBook.Status.Rented);
        }

        userBookRepository.save(userBook);
        return previousStatus;
    }

    public void restoreStatus(Long userID, String isbn,
                              UserBook.Status previousStatus) {
        UserBookId id = new UserBookId(userID, isbn);
        UserBook userBook = userBookRepository.findById(id).orElse(null);

        if (previousStatus == null) {
            if (userBook != null) {
                userBook.setIsDeleted(true);
                userBookRepository.save(userBook);
            }
            return;
        }

        if (userBook == null) {
            User user = BooksJavaFunctions.findUser(userRepository, userID);
            Book book = BooksJavaFunctions.findBook(bookRepository, isbn);

            userBook = UserBook.builder()
                     .user(user)
                     .book(book)
                     .lastReadTo(0L)
                     .bookLength(book.getBookLength())
                     .readingPercentage(BooksJavaFunctions.percentageRead(0L, book.getBookLength()))
                     .build();
        }

        userBook.setReadingStatus(previousStatus);
        userBookRepository.save(userBook);
    }

    public void delete(Long userID, String isbn) {
        UserBookId userBookID = new UserBookId(userID, isbn);
        UserBook userBook = userBookRepository.findById(userBookID)
                .orElseThrow(() -> new NotFoundException(
                        ExceptionMessages.USER_BOOK_RELATIONSHIP_NOT_FOUND));

        if(userBook.getReadingStatus() == UserBook.Status.Rented) {
            throw new ConflictException(ExceptionMessages.CANNOT_DELETE_RENTED_BOOK);
        }
        userBook.setIsDeleted(true);
        userBookRepository.save(userBook);
    }
}