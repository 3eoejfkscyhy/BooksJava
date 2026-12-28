package com.books.spring;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import com.books.spring.misc.UserBookId;
import com.books.spring.models.*;
import com.books.spring.models.Book.BookType;
import com.books.spring.models.Rental.RentalStatus;
import com.books.spring.models.UserBook.Status;
import com.books.spring.mappers.*;
import com.books.spring.repositories.*;
import com.books.spring.services.*;
import org.mockito.junit.jupiter.MockitoExtension;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.*;
import com.books.spring.dtos.FreePeriodDTO;
import com.books.spring.dtos.RentalRequestDTO;
import com.books.spring.exception.ConflictException;
import com.books.spring.misc.BooksJavaFunctions;
import com.books.spring.misc.BooksJavaConstants.ExceptionMessages;
import com.books.spring.misc.BooksJavaConstants.ValidationRules;


@ExtendWith(MockitoExtension.class)
@Transactional 
public class IntegrationTests {
  @InjectMocks
  private RentalService rentalService;
  @InjectMocks
  private UserBookService userBookService;
  @InjectMocks
  private BookService bookService;
  @Mock
  private UserBookService userBookServiceNotInject;
  @Mock
 private UserBookRepository userBookRepository;
  @Mock
  private UserRepository userRepository;
   @Mock
  private RentalRepository rentalRepository;
  @Mock
  private BookRepository bookRepository;
  @Mock
  private UserBookMapper UserBookMapper;
  @Mock
  private RentalMapper rentalMapper;
  @Mock
  private BookMapper bookMapper;

  @Test 
  public void rentingABook()
  { 
    BigDecimal userStartingBalance =  new BigDecimal(25.30);
    Book book = new Book("9781101999042","This Book Loves You",240L,"English",new BigDecimal(12.15),new BigDecimal(4.84),null,null,null,null,null,null,null,BookType.EBook);
    User user = new User(3L,"DavdKng","DaveIdKing283@Gmail.com","DaveDaveBIAB","Hmmm?",new BigDecimal(25.30),null,null,null);
    RentalRequestDTO rrD = new RentalRequestDTO(user.getUserID(), book.getIsbn());
    UserBookId id = new UserBookId(3L,"9781101999042");
    UserBook userBook = new UserBook(user, book, UserBook.Status.Rented, 0L, book.getBookLength(), BooksJavaFunctions.percentageRead(0, book.getBookLength()), false);
    Rental rentedRental = new Rental(0L,LocalDateTime.now(),LocalDateTime.now().plusDays(ValidationRules.RENTAL_LENGHT),null,RentalStatus.Active,Status.Wishlisted,user,book,false);
    when(userRepository.findByUserIDForUpdate(3L)).thenReturn(Optional.of(user));
    when(bookRepository.findById("9781101999042")).thenReturn(Optional.of(book));
    when(userBookRepository.findById(id)).thenReturn(Optional.of(userBook));
    when(rentalRepository.findById(1L)).thenReturn(Optional.of(rentedRental));
    rentalService.create(rrD);
    UserBook userBooks = userBookRepository.findById(id).orElse(null);
    assertEquals(UserBook.Status.Rented,userBooks.getReadingStatus());
    Rental rental = rentalRepository.findById(1L).orElse(null);
    assertEquals(rental.getPreviousStatus(), Status.Wishlisted);
    assertEquals(rental.getStatus(), RentalStatus.Active);
    assertThat(rental.getRentedAt()).isNotNull();
    assertThat(rental.getDueAt()).isNotNull();
    assertThat(rental.getReturnedAt()).isNull();
    assertEquals(userStartingBalance.subtract(book.getRentalPrice()), user.getBalance());

    when(rentalRepository.existsActiveRental(user.getUserID(), book.getIsbn(), Rental.RentalStatus.Active)).thenReturn(true);
    assertThatThrownBy(()->rentalService.create(rrD)).isInstanceOf((ConflictException.class)).hasMessage(ExceptionMessages.USER_HAS_BOOK_RENTED_ALREADY);
  }

  @Test 
    public void returningARentedBook()
    {
      Book book = new Book("9781101999042","This Book Loves You",240L,"English",new BigDecimal(12.15),new BigDecimal(4.84),null,null,null,null,null,null,null,BookType.EBook);
      User user = new User(3L,"DavdKng","DaveIdKing283@Gmail.com","DaveDaveBIAB","Hmmm?",new BigDecimal(25.30),null,null,null);
      UserBookId id = new UserBookId(3L,"9781101999042");
      UserBook userBook = new UserBook(user, book, UserBook.Status.PreviouslyOwned, 0L, book.getBookLength(), BooksJavaFunctions.percentageRead(0, book.getBookLength()), false);
      Rental rentedRental = new Rental(0L,LocalDateTime.now(),LocalDateTime.now().plusDays(ValidationRules.RENTAL_LENGHT),null,RentalStatus.Active,Status.Wishlisted,user,book,false);
      when(userBookRepository.findById(id)).thenReturn(Optional.of(userBook));
       when(rentalRepository.findById(1L)).thenReturn(Optional.of(rentedRental));
      rentalService.returnBook(1L);
      UserBook userBooks = userBookRepository.findById(id).orElse(null);
      assertEquals(UserBook.Status.PreviouslyOwned,userBooks.getReadingStatus());
      Rental rental = rentalRepository.findById(1L).orElse(null);
      assertEquals(rental.getPreviousStatus(), Status.Wishlisted);
      assertEquals(rental.getStatus(), RentalStatus.Returned);
      assertThat(rental.getRentedAt()).isNotNull();
      assertThat(rental.getDueAt()).isNotNull();
      assertThat(rental.getReturnedAt()).isNotNull();
      assertThatThrownBy(()->rentalService.returnBook(1L)).isInstanceOf((ConflictException.class)).hasMessage(ExceptionMessages.USER_ALREADY_HAS_RETURNED_BOOK);
    }



    @Test 
    public void purchasingABook()
    {
      BigDecimal userStartingBalance =  new BigDecimal(25.30);
      Book book = new Book("9781101999042","This Book Loves You",240L,"English",new BigDecimal(12.15),new BigDecimal(4.84),null,null,null,null,null,null,null,BookType.EBook);
      User user = new User(3L,"DavdKng","DaveIdKing283@Gmail.com","DaveDaveBIAB","Hmmm?",new BigDecimal(25.30),null,null,null);
      UserBookId id = new UserBookId(3L,"9781101999042");
      UserBook userBook = new UserBook(user, book, UserBook.Status.Wishlisted, 0L, book.getBookLength(), BooksJavaFunctions.percentageRead(0, book.getBookLength()), false);
      when(userRepository.findByUserIDForUpdate(3L)).thenReturn(Optional.of(user));
      when(bookRepository.findById("9781101999042")).thenReturn(Optional.of(book));
      when(userBookRepository.findById(id)).thenReturn(Optional.of(userBook));
      userBookService.purchase(3L, "9781101999042");
      UserBook userBooks = userBookRepository.findById(id).orElse(null);
      assertEquals(UserBook.Status.Owned,userBooks.getReadingStatus());
      assertEquals(userStartingBalance.subtract(book.getPrice()), user.getBalance());
      assertThatThrownBy(()->userBookService.purchase(3L, "9781101999042")).isInstanceOf((ConflictException.class)).hasMessage(ExceptionMessages.BOOK_IS_ALREADY_OWNED_BY_USER);
    
    }
      @Test 
    public void settingAFreeTrialForABookAndFailingToSetAFreeTrialForAFreeTrialedBook()
    {
      Book book = new Book("9781101999042","This Book Loves You",240L,"English",new BigDecimal(12.15),new BigDecimal(4.84),null,null,null,null,null,null,null,BookType.EBook);
      FreePeriodDTO freePeriod = new FreePeriodDTO(LocalDateTime.now(), LocalDateTime.now().plusDays(7));
       when(bookRepository.findById("9781101999042")).thenReturn(Optional.of(book));
      bookService.setFreePeriod("9781101999042", freePeriod);
      Book bookAfterMethod = bookRepository.findById("9781101999042").orElse(null);
      assertThat(bookAfterMethod.getFreeFrom()).isNotNull();
      assertThat(bookAfterMethod.getFreeUntil()).isNotNull();
       assertThatThrownBy(()->bookService.setFreePeriod("9781101999042", freePeriod)).isInstanceOf((ConflictException.class)).hasMessage(ExceptionMessages.BOOK_CANT_SET_FREE_ALREADY_FREE);
    }

      @Test 
    public void removingAFreeTrialFromABookAndFailingToRemoveFreeTrialFromANonFreeBook()
    {
    Book book = new Book("9781101999042","This Book Loves You",240L,"English",new BigDecimal(12.15),new BigDecimal(4.84),LocalDateTime.now(), LocalDateTime.now().plusDays(7),null,null,null,null,null,BookType.EBook);
       when(bookRepository.findById("9781101999042")).thenReturn(Optional.of(book));
      bookService.removeFreePeriod("9781101999042");
      Book bookAfterMethod = bookRepository.findById("9781101999042").orElse(null);
      assertThat(bookAfterMethod.getFreeFrom()).isNull();
      assertThat(bookAfterMethod.getFreeUntil()).isNull();
      assertThatThrownBy(()->bookService.removeFreePeriod("9781101999042")).isInstanceOf((ConflictException.class)).hasMessage(ExceptionMessages.BOOK_CANT_REMOVE_FREE_BOOK_NOT_FREE);
    }
    
}
