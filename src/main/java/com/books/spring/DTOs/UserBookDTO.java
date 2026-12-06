package com.books.spring.dtos;

import com.books.spring.misc.BooksJavaConstants.*;
import com.books.spring.models.UserBooks;

import jakarta.validation.constraints.*;

public record UserBookDTO (
    @NotNull(message = ValidationMessages.USER_ID_REQUIRED)
    @Positive(message =  ValidationMessages.USER_ID_VALID)
     Long userID,

    @Pattern(
            regexp = ValidationRules.ISBN_PATTERN,
            message = ValidationMessages.ISBN_VALID_FORMAT
    )
    @NotBlank(message = ValidationMessages.ISBN_REQUIRED)
    String isbn,

     @NotNull(message = ValidationMessages.BOOK_STATUS_REQUIRED)
     UserBooks.Status readingStatus,
     
    @PositiveOrZero(message =  ValidationMessages.BOOK_LENGHT_VALID)
     Long lastReadTo,

     @Positive(message = ValidationMessages.BOOK_LENGHT_VALID)
     Long bookLength,

     String readingPercentage,
     Boolean isDeleted
){ }