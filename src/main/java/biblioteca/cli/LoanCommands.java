package biblioteca.cli;

import biblioteca.dto.ReturnReceipt;
import biblioteca.model.Loan;
import biblioteca.service.LoanService;

import java.util.List;
import java.util.OptionalInt;

/** Os comandos de empréstimo: emprestar e devolver. */
public final class LoanCommands implements CommandGroup {

    private final LoanService loanService;

    public LoanCommands(LoanService loanService) {
        this.loanService = loanService;
    }

    @Override
    public List<CommandDefinition> commands() {
        return List.of(
                new CommandDefinition("emprestar", "emprestar <livro> <membro>", "empresta um exemplar a um membro", this::borrow),
                new CommandDefinition("devolver", "devolver <livro> <membro>", "devolve um exemplar", this::giveBack));
    }

    private void borrow(Command command) {
        OptionalInt bookId = command.intArgument(0);
        OptionalInt memberId = command.intArgument(1);
        if (command.arguments().size() != 2 || bookId.isEmpty() || memberId.isEmpty()) {
            Console.error("informe os ids do livro e do membro. Uso: emprestar <livro> <membro>");
            return;
        }

        Loan loan = loanService.borrow(bookId.getAsInt(), memberId.getAsInt());
        Console.info("Emprestado. Devolução até " + DisplayFormatter.date(loan.dueDate()) + ".");
    }

    private void giveBack(Command command) {
        OptionalInt bookId = command.intArgument(0);
        OptionalInt memberId = command.intArgument(1);
        if (command.arguments().size() != 2 || bookId.isEmpty() || memberId.isEmpty()) {
            Console.error("informe os ids do livro e do membro. Uso: devolver <livro> <membro>");
            return;
        }

        ReturnReceipt receipt = loanService.giveBack(bookId.getAsInt(), memberId.getAsInt());
        if (receipt.wasLate()) {
            Console.info("Devolvido com " + DisplayFormatter.days(receipt.daysOverdue()) + " de atraso: o prazo era "
                    + DisplayFormatter.date(receipt.loan().dueDate()) + ".");
        } else {
            Console.info("Devolvido no prazo.");
        }
    }
}