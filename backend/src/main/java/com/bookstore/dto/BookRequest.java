package com.bookstore.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class BookRequest {
    @NotBlank
    private String title;
    @NotBlank
    private String author;
    private String isbn;
    private String genre;
    private String description;
    @NotNull @PositiveOrZero
    private BigDecimal price;
    @NotNull @PositiveOrZero
    private Integer stockQuantity;
    private String coverImageUrl;
}
