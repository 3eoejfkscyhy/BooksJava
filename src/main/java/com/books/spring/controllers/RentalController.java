package com.books.spring.controllers;

import com.books.spring.dtos.RentalDTO;
import com.books.spring.dtos.RentalRequestDTO;
import com.books.spring.misc.BooksJavaConstants.Paths;
import com.books.spring.services.RentalService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(Paths.RENTAL_PATH)
@RequiredArgsConstructor
public class RentalController {
    private final RentalService rentalService;

 @GetMapping("/user/{userID}")
    public List<RentalDTO> getByUserID(@PathVariable Long userID) {
        return rentalService.getByUserID(userID);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RentalDTO create(@Valid @RequestBody RentalRequestDTO dto) {
        return rentalService.create(dto);
    }

    @PutMapping("/{rentalID}/return")
    public RentalDTO returnBook(@PathVariable Long rentalID) {
        return rentalService.returnBook(rentalID);
    }

    @DeleteMapping("/{rentalID}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long rentalID) {
        rentalService.delete(rentalID);
    }
}