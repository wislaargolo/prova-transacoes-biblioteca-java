package biblioteca.service;

import biblioteca.data.LoanRepository;
import biblioteca.dto.ActiveLoan;
import biblioteca.dto.BookAvailability;
import biblioteca.dto.BorrowReceipt;
import biblioteca.dto.ReturnReceipt;
import biblioteca.model.Book;
import biblioteca.model.Loan;
import biblioteca.model.Member;
import biblioteca.exception.BusinessException;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Quem está com o quê: empréstimos, devoluções e disponibilidade
 */
public final class LoanService {

    private final LoanRepository loanRepository;
    private final Clock clock;
    private final LoanPolicy policy;
    private final CatalogService catalogService;
    private final MemberService memberService;

    public LoanService(LoanRepository loanRepository, Clock clock, LoanPolicy policy,
                       CatalogService catalogService, MemberService memberService) {
        this.loanRepository = loanRepository;
        this.clock = clock;
        this.policy = policy;
        this.catalogService = catalogService;
        this.memberService = memberService;
    }

    public List<BookAvailability> availability(List<Book> books) {
        Map<Integer, Long> borrowedByBook =
                loanRepository.countActiveByBook(books.stream().map(Book::id).toList());

        return books.stream()
                .map(book ->
                        new BookAvailability(
                                book, available(book, borrowedByBook.getOrDefault(book.id(), 0L))
                        )
                )
                .toList();
    }

    public BorrowReceipt borrow(int bookId, int memberId) {
        Book book = catalogService.getBook(bookId);
        Member member = memberService.getMember(memberId);
        LocalDate today = LocalDate.now(clock);

        ensureCanBorrow(book, member, today);

        Loan loan = loanRepository.createLoan(bookId, memberId, today, today.plusDays(policy.loanPeriodDays()));
        return new BorrowReceipt(loan, book, member);
    }

    public ReturnReceipt giveBack(int bookId, int memberId) {
        Book book = catalogService.getBook(bookId);
        Member member = memberService.getMember(memberId);
        LocalDate today = LocalDate.now(clock);

        Loan loan = loanRepository.findActive(bookId, memberId)
                .orElseThrow(() -> new BusinessException(member.name() + " não está com " + book.title()));

        Loan returned = loan.returnedOn(today);
        loanRepository.updateLoan(returned);
        return new ReturnReceipt(returned, book, member, returned.daysOverdue(today));
    }

    public List<ActiveLoan> memberLoans(Member member) {
        LocalDate today = LocalDate.now(clock);

        List<Loan> loans = loanRepository.findActiveByMember(member.id()).stream()
                .sorted(Comparator.comparing(Loan::dueDate))
                .toList();

        Map<Integer, Book> booksById = catalogService.getBooks(loans.stream().map(Loan::bookId).toList())
                .stream()
                .collect(Collectors.toMap(Book::id, Function.identity()));

        return loans.stream()
                .map(loan -> new ActiveLoan(loan, booksById.get(loan.bookId()), loan.daysOverdue(today)))
                .toList();
    }

    private void ensureCanBorrow(Book book, Member member, LocalDate today) {
        List<Loan> memberLoans = loanRepository.findActiveByMember(member.id());

        if (memberLoans.stream().anyMatch(loan -> loan.isOverdue(today))) {
            throw new BusinessException(member.name() + " tem devolução atrasada e não pode pegar livro novo");
        }
        if (memberLoans.stream().anyMatch(loan -> loan.bookId() == book.id())) {
            throw new BusinessException(member.name() + " já está com um exemplar de " + book.title());
        }
        if (memberLoans.size() >= policy.maxActiveLoans()) {
            throw new BusinessException(member.name() + " atingiu o limite de empréstimos ativos (" + policy.maxActiveLoans() + ")");
        }
        if (calculateAvailableCopies(book) <= 0) {
            throw new BusinessException("não há exemplar disponível de " + book.title());
        }
    }

    private int calculateAvailableCopies(Book book) {
        long borrowed = loanRepository.countActiveByBook(
                List.of(book.id())).getOrDefault(book.id(), 0L
        );
        return available(book, borrowed);
    }

    private static int available(Book book, long borrowed) {
        return book.copies() - Math.toIntExact(borrowed);
    }
}