package com.books.spring.mappers;

import com.books.spring.dtos.GenreDTO;
import com.books.spring.models.Book;
import com.books.spring.models.Genre;

import org.mapstruct.*;

import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface GenreMapper {
    @Mapping(target = "isbns", source = "books")
    GenreDTO toDto(Genre genre);

    @Mapping(target = "genreID", ignore = true)
    @Mapping(target = "books", ignore = true)
    Genre toEntity(GenreDTO dto);

    default String bookToIsbn(Book book) { return book.getIsbn(); }

    @Named("activeGenres")
    default Set<GenreDTO> toActiveDtos(Set<Genre> genres) {
        return genres.stream()
                .map(this::toDto)
                .collect(Collectors.toSet());
    }
}