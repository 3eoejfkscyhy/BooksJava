package com.books.spring.mappers;

import com.books.spring.dtos.UserDTO;
import com.books.spring.models.*;

import org.mapstruct.*;

import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface UserMapper {
    @Mapping(target = "reviewIDs", source = "reviews")
    @Mapping(target = "collectionIDs", source = "collections")
    UserDTO toDto(User user);

    @Mapping(target = "userID", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "UserSide", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "collections", ignore = true)
    @Mapping(target = "reviews", ignore = true)
    User toEntity(UserDTO dto);

    default Long reviewToID(Review review) { return review.getReviewID(); }
    default Long collectionToID(Collection collection) { return collection.getCollectionID(); }

    @Named("activeUsers")
    default Set<UserDTO> toActiveDtos(Set<User> users) {
        return users.stream()
                .map(this::toDto)
                .collect(Collectors.toSet());
    }

}