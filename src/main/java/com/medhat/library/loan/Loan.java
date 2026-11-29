package com.medhat.library.loan;

import com.medhat.library.book.Book;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
public class Loan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Book book;

    @Column(nullable = false)
    private String memberName;

    private LocalDate loanedOn;
    private LocalDate dueOn;
    private LocalDate returnedOn;

    protected Loan() {}

    public Loan(Book book, String memberName, LocalDate loanedOn, int days) {
        this.book = book;
        this.memberName = memberName;
        this.loanedOn = loanedOn;
        this.dueOn = loanedOn.plusDays(days);
    }

    public boolean isActive() { return returnedOn == null; }

    public void markReturned(LocalDate date) {
        if (!isActive()) throw new IllegalStateException("Loan " + id + " was already returned");
        returnedOn = date;
        book.giveBack();
    }

    public Long getId() { return id; }
    public Book getBook() { return book; }
    public String getMemberName() { return memberName; }
    public LocalDate getLoanedOn() { return loanedOn; }
    public LocalDate getDueOn() { return dueOn; }
    public LocalDate getReturnedOn() { return returnedOn; }
}
