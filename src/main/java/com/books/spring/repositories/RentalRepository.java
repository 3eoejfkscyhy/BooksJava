package com.books.spring.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.books.spring.models.Rental;


import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface RentalRepository extends JpaRepository<Rental, Long> {
    @Query("""
           SELECT COUNT(r) > 0
           FROM Rental r
           WHERE r.user.userID = :userID
           AND r.book.isbn = :isbn
           AND r.status = :status
           AND r.isDeleted = false
           """)
    boolean existsActiveRental(@Param("userID") Long userID,
                         @Param("isbn") String isbn,
                         @Param("status") Rental.RentalStatus status);

    List<Rental> findAllByStatusAndDueAtLessThanEqualAndIsDeletedFalse(Rental.RentalStatus status, LocalDateTime now);
    List<Rental> findByUser_UserID(Long userID);
}