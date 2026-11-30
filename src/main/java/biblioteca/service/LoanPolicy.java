package biblioteca.service;

public record LoanPolicy(int loanPeriodDays, int maxActiveLoans) {

    public static final LoanPolicy DEFAULT = new LoanPolicy(14, 3);

    public LoanPolicy {
        if (loanPeriodDays <= 0 || maxActiveLoans <= 0) {
            throw new IllegalArgumentException("prazo e limite de empréstimos precisam ser positivos");
        }
    }
}
