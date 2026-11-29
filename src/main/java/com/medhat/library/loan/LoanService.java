package com.medhat.library.loan;

import com.medhat.library.book.Book;
import com.medhat.library.book.BookRepository;
import com.medhat.library.common.ConflictException;
import com.medhat.library.common.NotFoundException;
import java.time.Clock;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LoanService {
    private final LoanRepository loans;
    private final BookRepository books;
    private final Clock clock;

    public LoanService(LoanRepository loans, BookRepository books, Clock clock) {
        this.loans = loans;
        this.books = books;
        this.clock = clock;
    }

    @Transactional
    public Loan borrow(LoanRequest request) {
        Book book = books.findById(request.bookId())
                .orElseThrow(() -> new NotFoundException("Book " + request.bookId() + " not found"));
        try {
            book.checkOut();
        } catch (IllegalStateException e) {
            throw new ConflictException(e.getMessage());
        }
        return loans.save(new Loan(book, request.memberName(), LocalDate.now(clock), request.daysOrDefault()));
    }

    @Transactional
    public Loan giveBack(Long loanId) {
        Loan loan = loans.findById(loanId).orElseThrow(() -> new NotFoundException("Loan " + loanId + " not found"));
        try {
            loan.markReturned(LocalDate.now(clock));
        } catch (IllegalStateException e) {
            throw new ConflictException(e.getMessage());
        }
        return loan;
    }
}
