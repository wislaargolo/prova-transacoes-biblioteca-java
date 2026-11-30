package biblioteca.dto;

import biblioteca.model.Book;
import biblioteca.model.Loan;

public record ActiveLoan(Loan loan, Book book, long daysOverdue) {

    public boolean isOverdue() {
        return daysOverdue > 0;
    }
}