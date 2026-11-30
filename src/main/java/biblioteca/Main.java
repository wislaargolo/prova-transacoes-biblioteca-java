package biblioteca;

import biblioteca.cli.CatalogCommands;
import biblioteca.cli.LoanCommands;
import biblioteca.cli.MemberCommands;
import biblioteca.cli.Shell;
import biblioteca.config.LoggingConfig;
import biblioteca.config.SeedData;
import biblioteca.data.BookRepository;
import biblioteca.data.LoanRepository;
import biblioteca.data.MemberRepository;
import biblioteca.service.CatalogService;
import biblioteca.service.LoanService;
import biblioteca.service.LoanPolicy;
import biblioteca.service.MemberService;

import java.time.Clock;
import java.util.List;

public final class Main {

    public static void main(String[] args) {
        Clock clock = Clock.systemDefaultZone();
        LoggingConfig.configure();

        LoanRepository loanRepository = new LoanRepository();
        SeedData.loans(loanRepository, clock);

        CatalogService catalogService = new CatalogService(new BookRepository(SeedData.books()));
        MemberService memberService = new MemberService(new MemberRepository(SeedData.members()));
        LoanService loanService = new LoanService(
                loanRepository, clock, LoanPolicy.DEFAULT, catalogService, memberService
        );
        new Shell(List.of(
                new CatalogCommands(catalogService, loanService),
                new LoanCommands(loanService),
                new MemberCommands(memberService, loanService))).run();
    }
}