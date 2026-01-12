package com.bibliotecaonline.books.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreateBookRequest {
    
    @NotBlank(message = "ISBN es requerido")
    @Size(min = 10, max = 20, message = "ISBN debe tener entre 10 y 20 caracteres")
    private String isbn;
    
    @NotBlank(message = "Título es requerido")
    private String title;
    
    @NotBlank(message = "Autor es requerido")
    private String author;
    
    @NotBlank(message = "Categoría es requerida")
    private String category;
    
    private String description;
    private String cover;
    
    @Min(value = 1, message = "Páginas debe ser mayor a 0")
    private Integer pages;
    
    private String language;
    private String publisher;
    private Integer year;
    
    @NotNull(message = "Precio es requerido")
    @DecimalMin(value = "0.0", inclusive = false, message = "Precio debe ser mayor a 0")
    private BigDecimal price;
    
    @Min(value = 0, message = "Stock no puede ser negativo")
    private Integer stock = 0;

    @Min(value = 0, message = "La calificación no puede ser negativa")
    @Max(value = 5, message = "La calificación máxima es 5")
    private Integer rating;
}
