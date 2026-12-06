package com.books.spring.repositories;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.books.spring.models.Review;

@Repository 
public interface ReviewRepository extends JpaRepository<Review,Long> {

 Optional<Review> findByHeadline(String headline);

}
