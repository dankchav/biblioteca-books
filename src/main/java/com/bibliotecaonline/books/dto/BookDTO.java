package com.bibliotecaonline.books.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookDTO {
    private Integer id;
    private String isbn;
    private String title;
    private String author;
    private String category;
    private String description;
    private String cover;
    private Integer pages;
    private String language;
    private String publisher;
    private Integer year;
    private BigDecimal price;
    private Boolean available;
    private Integer stock;
    private Integer rating;
}