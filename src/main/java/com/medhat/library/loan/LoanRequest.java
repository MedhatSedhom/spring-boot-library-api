package com.medhat.library.loan;

import jakarta.validation.constraints.*;

public record LoanRequest(
        @NotNull Long bookId,
        @NotBlank @Size(max = 100) String memberName,
        @Min(1) @Max(60) Integer days) {

    public int daysOrDefault() {
        return days == null ? 14 : days;
    }
}
