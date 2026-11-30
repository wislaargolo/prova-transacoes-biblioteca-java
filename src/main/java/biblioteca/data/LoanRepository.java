package biblioteca.data;

import biblioteca.model.Loan;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Os empréstimos, em memórias
 */
public final class LoanRepository {

    private final Map<Integer, Loan> loans = new LinkedHashMap<>();
    private int nextLoanId = 1;

    public Optional<Loan> findActive(int bookId, int memberId) {
        return loans.values().stream()
                .filter(Loan::isActive)
                .filter(loan -> loan.bookId() == bookId && loan.memberId() == memberId)
                .findFirst();
    }

    public List<Loan> findActiveByMember(int memberId) {
        return loans.values().stream()
                .filter(Loan::isActive)
                .filter(loan -> loan.memberId() == memberId)
                .toList();
    }

    public Map<Integer, Long> countActiveByBook(Collection<Integer> bookIds) {
        Set<Integer> wanted = Set.copyOf(bookIds);
        return loans.values().stream()
                .filter(Loan::isActive)
                .filter(loan -> wanted.contains(loan.bookId()))
                .collect(Collectors.groupingBy(Loan::bookId, Collectors.counting()));
    }

    public Loan createLoan(int bookId, int memberId, LocalDate borrowedAt, LocalDate dueDate) {
        Loan loan = new Loan(nextLoanId++, bookId, memberId, borrowedAt, dueDate, null);
        loans.put(loan.id(), loan);
        return loan;
    }

    public void updateLoan(Loan updated) {
        if (!loans.containsKey(updated.id())) {
            throw new IllegalArgumentException("empréstimo " + updated.id() + " não está registrado");
        }
        loans.put(updated.id(), updated);
    }
}