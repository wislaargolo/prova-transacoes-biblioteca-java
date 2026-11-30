package biblioteca.dto;

import biblioteca.model.Loan;

public record ReturnReceipt(Loan loan, long daysOverdue) {

    public boolean wasLate() {
        return daysOverdue > 0;
    }
}
