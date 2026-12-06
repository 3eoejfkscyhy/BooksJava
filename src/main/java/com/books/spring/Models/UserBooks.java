package com.books.spring.models;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;
import org.hibernate.annotations.*;

import com.books.spring.misc.BooksJavaConstants;
import com.books.spring.misc.UserBookId;

import jakarta.persistence.*;

@Entity
@IdClass(UserBookId.class) 
@Table(name = "user_books")
@AllArgsConstructor 
@NoArgsConstructor 
@Getter 
@Setter
@Builder
public class UserBooks{
 @Id
 @OnDelete(action = OnDeleteAction.CASCADE)
 @ManyToOne
 @JoinColumn (name = "user_id",referencedColumnName = "user_id")
 private User user;

 @Id
 @OnDelete(action = OnDeleteAction.CASCADE)
 @NotNull
 @ManyToOne
 @JoinColumn (name = "book_isbn", referencedColumnName = "book_isbn")
 private Book book;

     public enum Status {
         Wishlisted,PreviouslyOwned, Rented, Owned, Read
    }
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private Status readingStatus;

     @Builder.Default
     @PositiveOrZero(message = BooksJavaConstants.ValidationMessages.BOOK_LENGHT_VALID)
     public Long lastReadTo = 0L;

    @Column(name = "book_length", nullable = false)
    private Long bookLength;

    public String readingPercentage;

    @Builder.Default
    @Column(name = "is_deleted", nullable = false)
    private Boolean isDeleted = false;
}






