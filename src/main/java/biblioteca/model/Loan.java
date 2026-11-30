package biblioteca.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Um empréstimo
 *
 * <p>O prazo fica guardado em {@code dueDate}, em vez de recalculado, para que
 * uma mudança futura no prazo não altere empréstimos já feitos
 *
 * @param returnedAt {@code null} enquanto o livro não foi devolvido.
 */
public record Loan(int id, int bookId, int memberId, LocalDate borrowedAt, LocalDate dueDate, LocalDate returnedAt) {

    public boolean isActive() {
        return returnedAt == null;
    }

    public boolean isOverdue(LocalDate today) {
        return isActive() && today.isAfter(dueDate);
    }

    public long daysOverdue(LocalDate today) {
        LocalDate until = isActive() ? today : returnedAt;
        return until.isAfter(dueDate) ? ChronoUnit.DAYS.between(dueDate, until) : 0;
    }

    public Loan returnedOn(LocalDate date) {
        return new Loan(id, bookId, memberId, borrowedAt, dueDate, date);
    }
}