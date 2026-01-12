package com.bibliotecaonline.books.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
   public class RentalDTO {
       private Long id;
       private Long userId;
       private Long bookId;
       private String bookTitle;
       private String bookAuthor;
       private String bookCover;
       private Integer quantity;
       private LocalDateTime rentalDate;
       private LocalDateTime returnDate;
}