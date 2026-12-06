package com.books.spring.repositories;

import com.books.spring.misc.UserBookId;
import com.books.spring.models.UserBook;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository 
public interface UserBookRepository extends JpaRepository<UserBook, UserBookId> {
  List<UserBook> findByUser_UserID(Long userID);

}