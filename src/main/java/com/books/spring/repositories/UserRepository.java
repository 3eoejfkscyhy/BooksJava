package com.books.spring.repositories;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.books.spring.models.User;

@Repository 
public interface UserRepository extends JpaRepository<User,Long> {

 Optional<User> findByUserID(Long userID);
 List<User> findByUsername(String username);
 Optional<User> findByEmail(String email);

 boolean existsByEmail(String email);
 boolean existsByUsername(String username);
 boolean existsByEmailAndUserIDNot(String email, Long userID);
 boolean existsByUsernameAndUserIDNot(String username, Long userID);
}
