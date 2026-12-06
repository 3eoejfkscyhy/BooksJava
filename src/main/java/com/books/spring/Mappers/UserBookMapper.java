package com.books.spring.mappers;

import com.books.spring.dtos.UserBookDTO;
import com.books.spring.models.UserBooks;

import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface UserBookMapper {
    @Mapping(target = "userID", source = "user.userID")
    @Mapping(target = "isbn", source = "book.isbn")
    UserBookDTO toDto(UserBooks userBook);

    @Mapping(target = "user", ignore = true)
    @Mapping(target = "book", ignore = true)
    UserBooks toEntity(UserBookDTO dto);
} 