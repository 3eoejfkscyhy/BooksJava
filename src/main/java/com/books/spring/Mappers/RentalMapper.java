package com.books.spring.mappers;

import com.books.spring.dtos.RentalDTO;
import com.books.spring.models.Rental;

import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface RentalMapper {
    @Mapping(target = "userID", source = "user.userID")
    @Mapping(target = "isbn", source = "book.isbn")
    RentalDTO toDto(Rental rental);
}