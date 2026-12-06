package com.books.spring.mappers;

import com.books.spring.dtos.CollectionDTO;
import com.books.spring.models.Book;
import com.books.spring.models.Collection;

import org.mapstruct.*;

import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface CollectionMapper {
    @Mapping(target = "userID", source = "user.userID")
    @Mapping(target = "isbns", source = "books")
    CollectionDTO toDto(Collection collection);

    @Mapping(target = "user", ignore = true)
    @Mapping(target = "collectionID", ignore = true)
    @Mapping(target = "books", ignore = true)
    Collection toEntity(CollectionDTO dto);

    default String bookToIsbn(Book book) { return book.getIsbn(); }

    @Named("activeCollections")
    default Set<CollectionDTO> toActiveDtos(Set<Collection> collections) {
        return collections.stream()
                .map(this::toDto)
                .collect(Collectors.toSet());
    }
}