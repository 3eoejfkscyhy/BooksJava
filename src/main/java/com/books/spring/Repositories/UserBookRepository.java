package com.books.spring.repositories;

import com.books.spring.misc.UserBookId;
import com.books.spring.models.UserBooks;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository 
public interface UserBookRepository extends JpaRepository<UserBooks, UserBookId> {
  List<UserBooks> findByUser_UserID(Long userID);

}