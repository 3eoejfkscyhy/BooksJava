package com.books.spring.services;

import com.books.spring.dtos.BookDTO;
import com.books.spring.dtos.FreePeriodDTO;
import com.books.spring.exception.*;
import com.books.spring.mappers.BookMapper;
import com.books.spring.misc.BooksJavaFunctions;
import com.books.spring.misc.BooksJavaConstants.ExceptionMessages;
import com.books.spring.models.*;
import com.books.spring.repositories.BookRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
@Transactional
@RequiredArgsConstructor
public class BookService {
    private final BookRepository bookRepository;
    private final BookMapper bookMapper;
    private final AuthorService authorService;
    private final GenreService genreService;
     private final ReviewService reviewService;
    private final CollectionService collectionService;

    public List<BookDTO> getAll() {
        return bookRepository.findAll().stream()
                .map(bookMapper::toDto)
                .toList();
    }

    public BookDTO getByIsbn(String isbn) {

          return bookMapper.toDto(BooksJavaFunctions.findBook(bookRepository,isbn));
    }

    public BookDTO create(BookDTO dto) {
        validateBookTypeAndRentalPrice(dto);

        Book book = bookMapper.toEntity(dto);

        Set<Author> authors = authorService.findAuthors(dto.authorIDs());
        book.setBookAuthors(authors);
        authors.forEach(author -> author.getBooks().add(book));

        Set<Review> reviews = reviewService.findReviews(dto.reviewIDs());
        book.setReviews(reviews);
        reviews.forEach(review -> review.setBook(book));

        Set<Genre> genres = genreService.findGenres(dto.genreIDs());
        book.setBookGenres(genres);
        genres.forEach((genre -> genre.getBooks().add(book)));

        Set<Collection> collections = collectionService.findCollections(dto.collectionIDs());
        book.setCollections(collections);
        collections.forEach(collection -> collection.getBooks().add(book));


        return bookMapper.toDto(bookRepository.save(book));
    }

    public BookDTO update(String isbn, BookDTO dto) {
        validateBookTypeAndRentalPrice(dto);

        Book book = BooksJavaFunctions.findBook(bookRepository,isbn);

        book.setTitle(dto.title());
        book.setLanguage(dto.language());
        book.setBookLength(dto.bookLength());
        book.setPrice(dto.price());
        book.setBookType(dto.bookType());
        book.setRentalPrice(dto.rentalPrice());

        Set<Author> newAuthors = authorService.findAuthors(dto.authorIDs());
        book.getBookAuthors().forEach(author -> author.getBooks().remove(book));
        book.setBookAuthors(newAuthors);
        newAuthors.forEach(author -> author.getBooks().add(book));

        Set<Genre> newGenres = genreService.findGenres(dto.genreIDs());
        book.getBookGenres().forEach(genre -> genre.getBooks().remove(book));
        book.setBookGenres(newGenres);
        newGenres.forEach(genre -> genre.getBooks().add(book));

        Set<Collection> newCollections = collectionService.findCollections(dto.collectionIDs());
        book.getCollections().forEach(collection -> collection.getBooks().remove(book));
        book.setCollections(newCollections);
        newCollections.forEach(collection -> collection.getBooks().add(book));

        return bookMapper.toDto(bookRepository.save(book));
    }

    public BookDTO setFreePeriod(String isbn, FreePeriodDTO dto) {
        Book book = BooksJavaFunctions.findBook(bookRepository,isbn);

        if(!dto.freeFrom().isBefore(dto.freeUntil())) {
            throw new BadRequestException(ExceptionMessages.FREE_PERIOD_MUST_BEGIN_BEFORE_END);
        }
        if(book.hasFreePeriod()) {
            throw new ConflictException(ExceptionMessages.BOOK_CANT_SET_FREE_ALREADY_FREE);
        }

        book.setFreeFrom(dto.freeFrom());
        book.setFreeUntil(dto.freeUntil());
        return bookMapper.toDto(bookRepository.save(book));
    }

    public BookDTO removeFreePeriod(String isbn) {
        Book book = BooksJavaFunctions.findBook(bookRepository,isbn);
        if(!book.hasFreePeriod())
        {
           throw new ConflictException(ExceptionMessages.BOOK_CANT_REMOVE_FREE_BOOK_NOT_FREE);
        }
        book.setFreeFrom(null);
        book.setFreeUntil(null);
        return bookMapper.toDto(bookRepository.save(book));
    }

    public void delete(String isbn) {
        bookRepository.delete(BooksJavaFunctions.findBook(bookRepository,isbn));
    }

    private void validateBookTypeAndRentalPrice(BookDTO dto) {
        if(dto.bookType() == null) {
            throw new BadRequestException(ExceptionMessages.BOOK_TYPE_REQUIRED);
        }
        if(dto.bookType() == Book.BookType.EBook && dto.rentalPrice() == null) {
            throw new BadRequestException(ExceptionMessages.BOOK_HAS_RENTAL_PRICE);
        }
        if(dto.bookType() == Book.BookType.PhysicalBook && dto.rentalPrice() != null) {
            throw new BadRequestException(ExceptionMessages.PHYSICAL_BOOKS_CANT_BE_RENTED);
        }
    }
}