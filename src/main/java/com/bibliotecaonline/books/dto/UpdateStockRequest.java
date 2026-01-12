package com.bibliotecaonline.books.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateStockRequest {
    
    @NotNull(message = "Cantidad es requerida")
    private Integer quantity;
    
    @NotNull(message = "Tipo de operación es requerida")
    private StockOperation operation;
    
    public enum StockOperation {
        ADD,      // Agregar stock
        SUBTRACT, // Reducir stock (por renta)
        SET       // Establecer stock específico
    }
}