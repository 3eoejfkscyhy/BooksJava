package com.books.spring.controllers;

import com.books.spring.dtos.GenreDTO;
import com.books.spring.misc.BooksJavaConstants.Paths;
import com.books.spring.services.GenreService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(Paths.GENRE_PATH)
@RequiredArgsConstructor
public class GenreController {
    private final GenreService genreService;

    @GetMapping
    public List<GenreDTO> getAll() {
        return genreService.getAll();
    }

    @GetMapping(Paths.GENRE_ID)
    public GenreDTO getByIsbn(@PathVariable Long genreID) {
        return genreService.getByID(genreID);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GenreDTO create(@Valid @RequestBody GenreDTO dto) {
        return genreService.create(dto);
    }

    @PutMapping(Paths.GENRE_ID)
    public GenreDTO update(@PathVariable Long genreID, @Valid @RequestBody GenreDTO dto) {
        return genreService.update(genreID, dto);
    }

    @DeleteMapping(Paths.GENRE_ID)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long genreID) {
        genreService.delete(genreID);
    }
}