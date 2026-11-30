package biblioteca.cli;

import biblioteca.dto.ActiveLoan;
import biblioteca.model.Member;
import biblioteca.service.LoanService;
import biblioteca.service.MemberService;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;

/** Os comandos de membros: a lista e os empréstimos de cada um. */
public final class MemberCommands implements CommandGroup {

    private final MemberService memberService;
    private final LoanService loanService;

    public MemberCommands(MemberService memberService, LoanService loanService) {
        this.memberService = memberService;
        this.loanService = loanService;
    }

    @Override
    public List<CommandDefinition> commands() {
        return List.of(
                new CommandDefinition("membros", "membros", "mostra os membros", command -> members()),
                new CommandDefinition("membro", "membro <id>", "mostra os empréstimos de um membro", this::member));
    }

    private void members() {
        Console.title("Membros");

        List<List<String>> rows = new ArrayList<>();
        for (Member member : memberService.members()) {
            rows.add(List.of(String.valueOf(member.id()), member.name()));
        }

        Console.table(List.of("id", "nome"), rows);
    }

    private void member(Command command) {
        OptionalInt memberId = command.intArgument(0);
        if (command.arguments().size() != 1 || memberId.isEmpty()) {
            Console.error("informe o id do membro. Uso: membro <id>");
            return;
        }

        Member member = memberService.getMember(memberId.getAsInt());
        List<ActiveLoan> loans = loanService.memberLoans(member);

        Console.title("Empréstimos de " + member.name());
        if (loans.isEmpty()) {
            Console.info(member.name() + " não tem empréstimos ativos.");
            return;
        }

        List<List<String>> rows = new ArrayList<>();
        for (ActiveLoan entry : loans) {
            rows.add(List.of(
                    String.valueOf(entry.book().id()),
                    entry.book().title(),
                    DisplayFormatter.date(entry.loan().borrowedAt()),
                    DisplayFormatter.date(entry.loan().dueDate()),
                    situation(entry)));
        }

        Console.table(List.of("id", "título", "emprestado em", "devolver até", "situação"), rows);
    }

    private static String situation(ActiveLoan entry) {
        return entry.isOverdue() ? "ATRASADO há " + DisplayFormatter.days(entry.daysOverdue()) : "no prazo";
    }
}