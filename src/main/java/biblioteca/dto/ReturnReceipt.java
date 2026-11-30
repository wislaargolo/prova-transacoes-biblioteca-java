package biblioteca.dto;

import biblioteca.model.Book;
import biblioteca.model.Loan;
import biblioteca.model.Member;

public record ReturnReceipt(Loan loan, Book book, Member member, long daysOverdue) {
    public boolean wasLate() { return daysOverdue > 0; }
}
