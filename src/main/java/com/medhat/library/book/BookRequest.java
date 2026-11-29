package com.medhat.library.book;

import jakarta.validation.constraints.*;

public record BookRequest(
        @NotBlank @Pattern(regexp = "\\d{10}|\\d{13}", message = "must be 10 or 13 digits") String isbn,
        @NotBlank @Size(max = 200) String title,
        @NotBlank @Size(max = 120) String author,
        @Min(1450) @Max(2100) int publishedYear,
        @Min(1) @Max(1000) int totalCopies) {

    public Book toEntity() {
        return new Book(isbn, title, author, publishedYear, totalCopies);
    }
}
