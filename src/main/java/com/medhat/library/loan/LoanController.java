package com.medhat.library.loan;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/loans")
@Tag(name = "Loans")
public class LoanController {
    private final LoanService service;
    private final LoanRepository loans;

    public LoanController(LoanService service, LoanRepository loans) {
        this.service = service;
        this.loans = loans;
    }

    @GetMapping
    @Operation(summary = "List loans; active=true shows only books still out")
    public List<Loan> list(@RequestParam(defaultValue = "false") boolean active) {
        return active ? loans.findByReturnedOnIsNull() : loans.findAll();
    }

    @PostMapping
    @Operation(summary = "Borrow a book")
    public ResponseEntity<Loan> borrow(@Valid @RequestBody LoanRequest request) {
        Loan loan = service.borrow(request);
        return ResponseEntity.created(URI.create("/api/loans/" + loan.getId())).body(loan);
    }

    @PostMapping("/{id}/return")
    @Operation(summary = "Return a borrowed book")
    public Loan giveBack(@PathVariable Long id) {
        return service.giveBack(id);
    }
}
