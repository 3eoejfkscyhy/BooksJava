package com.books.spring.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import java.util.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import jakarta.validation.*;

import com.books.spring.dtos.BookDTO;
import com.books.spring.exception.NotFoundException;
import com.books.spring.mappers.BookMapper;
import com.books.spring.misc.BooksJavaFunctions;
import com.books.spring.misc.BooksJavaConstants.ExceptionMessages;
import com.books.spring.models.Book;
import com.books.spring.repositories.BookRepository;


@ExtendWith(MockitoExtension.class)
public class BookServiceTests {
    @Mock
     private BookRepository bookRepository;
     @Mock
     private BookMapper bookMapper;
     @InjectMocks 
     private BookService bookService;


@Test
void getByISBNReturnsMappedBook()
{
    Book THLatT = Book.builder()
  .isbn("9780230748392")
  .title("Tierry Henry: Lonely at the Top")
  .bookLength(352L)
  .language("English")
  .price(new BigDecimal("2.00"))
          .bookType(Book.BookType.EBook)
          .rentalPrice(new BigDecimal("1.00"))
          .build();

    BookDTO THLatTDTO = new BookDTO(null, null, null, null, null, null, null, null, null, null, null, null, null);
    when(bookRepository.findById("9780230748392")).thenReturn(Optional.of(THLatT));
    when(bookMapper.toDto(THLatT)).thenReturn(THLatTDTO);

    BookDTO result = bookService.getByIsbn("9780230748392");
    assertThat(result).isSameAs(THLatTDTO);
}

@Test
void getByIsbnThrowsNotFoundForAMissingBook()
{
    when(bookRepository.findById("9870230748333")).thenReturn(Optional.empty());

    assertThatThrownBy(()->bookService.getByIsbn("9870230748333")).isInstanceOf((NotFoundException.class)).hasMessage(ExceptionMessages.GIVEN_BOOK_NOT_FOUND.formatted("9870230748333"));
}
       @Test
    void givenInvalidPricesShouldGiveConstraintViolation() throws Exception {
       Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
        BookDTO book = BooksJavaFunctions.book("9780345287793",
                                                            "Garfield at Large: His First Book",
                                                            96L,
                                                            "English",
                                                            Book.BookType.EBook,
                                                            new BigDecimal("110292.9933"),
                                                            new BigDecimal("43994.9119"),
                                                        new Long[]{4L},new Long[]{1L,17L},new Long[]{3L,8L},new Long[]{8L,29L},null,null);
     Set<ConstraintViolation<BookDTO>> violations = validator.validate(book);
     assertThat(violations).hasSize(2);
     assertThat(violations).extracting("message").contains("numeric value out of bounds (<3 digits>.<2 digits> expected)");
    }
}


