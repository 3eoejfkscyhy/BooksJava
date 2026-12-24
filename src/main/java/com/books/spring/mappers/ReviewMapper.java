package com.books.spring.mappers;

import com.books.spring.dtos.ReviewDTO;
import com.books.spring.models.Review;

import org.mapstruct.*;

import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface ReviewMapper {
    @Mapping(target = "userID", source = "writtenBy.userID")
    @Mapping(target = "isbn", source = "book.isbn")
    ReviewDTO toDto(Review review);

    @Mapping(target = "reviewID", ignore = true)
    @Mapping(target = "writtenBy", ignore = true)
    @Mapping(target = "book", ignore = true)
    Review toEntity(ReviewDTO dto);

    @Named("activeReviews")
    default Set<ReviewDTO> toActiveDtos(Set<Review> reviews) {
        return reviews.stream()
                .map(this::toDto)
                .collect(Collectors.toSet());
    }
}