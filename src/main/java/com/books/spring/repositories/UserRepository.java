package com.books.spring.repositories;

import java.util.Optional;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.books.spring.models.User;

@Repository 
public interface UserRepository extends JpaRepository<User,Long> {

     @Lock(LockModeType.PESSIMISTIC_WRITE)
 @Query("SELECT u FROM User u WHERE u.userID = :userID")
 Optional<User> findByUserIDForUpdate(@Param("userID") Long userID);
 Optional<User> findByUserID(Long userID);

 
 boolean existsByEmail(String email);
 boolean existsByUsername(String username);
 boolean existsByEmailAndUserIDNot(String email, Long userID);
 boolean existsByUsernameAndUserIDNot(String username, Long userID);
}
