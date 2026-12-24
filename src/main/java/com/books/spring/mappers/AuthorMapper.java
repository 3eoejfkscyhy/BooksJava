package com.books.spring.mappers;

import com.books.spring.dtos.AuthorDTO;
import com.books.spring.models.Author;
import com.books.spring.models.Book;

import org.mapstruct.*;

import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface AuthorMapper {
    @Mapping(target = "isbns", source = "books")
    AuthorDTO toDto(Author author);

    @Mapping(target = "authorID", ignore = true)
    @Mapping(target = "books", ignore = true)
    Author toEntity(AuthorDTO dto);

     default String bookToIsbn(Book book) { return book.getIsbn(); }

    @Named("activeAuthors")
    default Set<AuthorDTO> toActiveDtos(Set<Author> authors) {
        return authors.stream()
                .map(this::toDto)
                .collect(Collectors.toSet());
    }
}