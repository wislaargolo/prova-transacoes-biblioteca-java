package biblioteca.dto;

import biblioteca.model.Book;
import biblioteca.model.Loan;
import biblioteca.model.Member;

public record BorrowReceipt(Loan loan, Book book, Member member) {}
