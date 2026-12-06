package com.books.spring.mappers;

import com.books.spring.dtos.UserBookDTO;
import com.books.spring.models.UserBook;

import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface UserBookMapper {
    @Mapping(target = "userID", source = "user.userID")
    @Mapping(target = "isbn", source = "book.isbn")
    UserBookDTO toDto(UserBook userBook);

    @Mapping(target = "user", ignore = true)
    @Mapping(target = "book", ignore = true)
    UserBook toEntity(UserBookDTO dto);
} 