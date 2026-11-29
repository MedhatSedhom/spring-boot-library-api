package com.medhat.library.book;

import com.medhat.library.common.ConflictException;
import com.medhat.library.common.NotFoundException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/books")
@Tag(name = "Books")
public class BookController {
    private final BookRepository books;

    public BookController(BookRepository books) {
        this.books = books;
    }

    @GetMapping
    @Operation(summary = "List books, optionally filtered by title or author")
    public List<Book> list(@RequestParam(required = false) String q) {
        if (q == null || q.isBlank()) return books.findAll();
        return books.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(q, q);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get one book")
    public Book get(@PathVariable Long id) {
        return books.findById(id).orElseThrow(() -> new NotFoundException("Book " + id + " not found"));
    }

    @PostMapping
    @Operation(summary = "Add a book to the catalogue")
    public ResponseEntity<Book> create(@Valid @RequestBody BookRequest request) {
        if (books.existsByIsbn(request.isbn())) throw new ConflictException("ISBN " + request.isbn() + " already exists");
        Book saved = books.save(request.toEntity());
        return ResponseEntity.created(URI.create("/api/books/" + saved.getId())).body(saved);
    }
}
