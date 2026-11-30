package biblioteca.cli;

import biblioteca.dto.BorrowReceipt;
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

        BorrowReceipt receipt = loanService.borrow(bookId.getAsInt(), memberId.getAsInt());
        Console.info(receipt.book().title() + " emprestado para " + receipt.member().name()
                + ". Devolução até " + DisplayFormatter.date(receipt.loan().dueDate()) + ".");
    }

    private void giveBack(Command command) {
        OptionalInt bookId = command.intArgument(0);
        OptionalInt memberId = command.intArgument(1);
        if (command.arguments().size() != 2 || bookId.isEmpty() || memberId.isEmpty()) {
            Console.error("informe os ids do livro e do membro. Uso: devolver <livro> <membro>");
            return;
        }

        ReturnReceipt receipt = loanService.giveBack(bookId.getAsInt(), memberId.getAsInt());
        String returned = receipt.member().name() + " devolveu " + receipt.book().title();
        if (receipt.wasLate()) {
            Console.info(returned + " com " + DisplayFormatter.days(receipt.daysOverdue()) + " de atraso: o prazo era "
                    + DisplayFormatter.date(receipt.loan().dueDate()) + ".");
        } else {
            Console.info(returned + " no prazo.");
        }
    }
}