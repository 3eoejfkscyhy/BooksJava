package com.books.spring.controllers;

import com.books.spring.dtos.UserBookDTO;
import com.books.spring.dtos.UserBookCreateDTO;
import com.books.spring.misc.BooksJavaConstants.Paths;
import com.books.spring.models.UserBook.Status;
import com.books.spring.services.UserBookService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(Paths.USERBOOK_PATH )
@RequiredArgsConstructor
public class UserBookController {
    private final UserBookService userBookService;

    @GetMapping("/user/{userID}")
    public List<UserBookDTO> getByUserID(@PathVariable Long userID) {
        return userBookService.getByUserID(userID);
    }

    @PostMapping("/user/{userID}/book/{isbn}/purchase")
    public UserBookDTO purchase(@PathVariable Long userID, @PathVariable String isbn) {
        return userBookService.purchase(userID, isbn);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserBookDTO create(@Valid @RequestBody UserBookCreateDTO dto) {
        return userBookService.create(dto);
    } 

    @PutMapping("/user/{userID}/book/{isbn}")
    public UserBookDTO update(@PathVariable Long userID, @PathVariable String isbn, @RequestParam(required = false) Status readingStatus, @RequestParam(required = false) Long lastReadTo) {
        return userBookService.update(userID, isbn,readingStatus, lastReadTo);
    }

    @DeleteMapping("/user/{userID}/book/{isbn}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long userID, @PathVariable String isbn) {
        userBookService.delete(userID, isbn);
    }
}