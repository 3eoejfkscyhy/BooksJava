package com.books.spring.services;

import com.books.spring.dtos.ReviewChangeDTO;
import com.books.spring.dtos.ReviewDTO;
import com.books.spring.exception.*;
import com.books.spring.mappers.ReviewMapper;
import com.books.spring.misc.BooksJavaConstants.ExceptionMessages;
import com.books.spring.models.Review;
import com.books.spring.repositories.*;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class ReviewService {
    private final ReviewRepository reviewRepository;
    private final ReviewMapper reviewMapper;
    private final UserRepository userRepository;
    private final BookRepository bookRepository;

    public List<ReviewDTO> getAll() {
        return reviewRepository.findAll().stream()
                .map(reviewMapper::toDto)
                .toList();
    }

    public ReviewDTO getById(Long reviewID) { return reviewMapper.toDto(findReview(reviewID)); }

    public ReviewDTO create(ReviewChangeDTO dto) {
        Review review = new Review(null, dto.headline(),dto.body(), dto.stars(),null, null, null, null);
        review.setReviewID(null);
         if(dto.isbn()!=null)
        {
        review.setWrittenBy(
                userRepository.findById(dto.userID())
                        .orElseThrow(() -> new NotFoundException(
                                ExceptionMessages.GIVEN_USER_NOT_FOUND.formatted(dto.userID())
                        ))
        );
        }
        if(dto.isbn()!=null)
        {
        review.setBook(
                bookRepository.findById(dto.isbn())
                        .orElseThrow(() -> new NotFoundException(
                                ExceptionMessages.GIVEN_BOOK_NOT_FOUND.formatted(dto.isbn())
                        ))
        );
        }
        review.setLeftAt(LocalDate.now());
        review.setIsEdited(false);
        return reviewMapper.toDto(reviewRepository.save(review));
    }

    public ReviewDTO update(Long reviewID, ReviewChangeDTO dto) {
        Review review = findReview(reviewID);
        review.setHeadline(dto.headline());
        review.setBody(dto.body());
        review.setStars(dto.stars());
        review.setLeftAt(LocalDate.now());
        review.setIsEdited(true);
        return reviewMapper.toDto(reviewRepository.save(review));
    }

    public void delete(Long reviewID) {
        reviewRepository.delete(findReview(reviewID));
    }

    public Set<Review> findReviews(Set<Long> reviewIDs) {
        if(reviewIDs == null) {
            return new HashSet<>();
        }
        return reviewIDs.stream()
                .map(this::findReview)
                .collect(Collectors.toSet());
    }

    private Review findReview(Long reviewID){
        return reviewRepository.findById(reviewID)
                .orElseThrow(() -> new NotFoundException(ExceptionMessages.GIVEN_REVIEW_NOT_FOUND.formatted(reviewID)));
    }
}