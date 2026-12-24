package com.books.spring.dtos;

import com.books.spring.misc.BooksJavaConstants.*;

import jakarta.validation.constraints.*;

public record UpdateUserDTO( 

    @NotBlank(message = ValidationMessages.USERNAME_REQUIRED)
    @Size(min = ValidationRules.USERNAME_MIN_LENGTH, max = ValidationRules.USERNAME_MAX_LENGTH, message = ValidationMessages.USERNAME_LENGHT_SIZE)
     String username,

    @NotBlank(message =ValidationMessages.EMAIL_REQUIRED)
    @Email(message = ValidationMessages.EMAIL_VALID)
     String email,

    @NotBlank(message = ValidationMessages.PASSWORD_REQUIRED)
    @Size(min = ValidationRules.PASSWORD_MIN_LENGTH, message = ValidationMessages.PASSWORD_SIZE_VALID)
    @Pattern(regexp = ValidationRules.PASSWORD_PATTERN, message = ValidationMessages.PASSWORD_VALID_FORMAT)
    String password,

    @Size(max = ValidationRules.STATUS_MAX_LENGTH, message = ValidationMessages.STATUS_SIZE_VALID)
     String status
)
{}