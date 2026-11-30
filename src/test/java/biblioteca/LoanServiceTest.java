package biblioteca;

import biblioteca.data.BookRepository;
import biblioteca.data.LoanRepository;
import biblioteca.data.MemberRepository;
import biblioteca.dto.ActiveLoan;
import biblioteca.dto.ReturnReceipt;
import biblioteca.exception.BusinessException;
import biblioteca.model.Book;
import biblioteca.model.Loan;
import biblioteca.model.Member;
import biblioteca.service.CatalogService;
import biblioteca.service.LoanPolicy;
import biblioteca.service.LoanService;
import biblioteca.service.MemberService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LoanServiceTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 3, 10);

    private static final Book DUNA = new Book(1, "Duna", "Frank Herbert", "Ficção Científica", 3);
    private static final Book NEUROMANCER = new Book(2, "Neuromancer", "William Gibson", "Ficção Científica", 1);
    private static final Book HOBBIT = new Book(3, "O Hobbit", "J. R. R. Tolkien", "Fantasia", 1);
    private static final Book CORTICO = new Book(4, "O Cortiço", "Aluísio Azevedo", "Naturalismo", 1);
    private static final Book VIDAS_SECAS = new Book(5, "Vidas Secas", "Graciliano Ramos", "Romance", 1);

    private static final Member ANA = new Member(1, "Ana Prado");
    private static final Member BRUNO = new Member(2, "Bruno Sales");

    private LoanRepository loanRepository;
    private LoanService loanService;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(TODAY.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);

        CatalogService catalogService = new CatalogService(
                new BookRepository(List.of(DUNA, NEUROMANCER, HOBBIT, CORTICO, VIDAS_SECAS)));
        MemberService memberService = new MemberService(new MemberRepository(List.of(ANA, BRUNO)));

        loanRepository = new LoanRepository();
        loanService = new LoanService(loanRepository, clock, LoanPolicy.DEFAULT, catalogService, memberService);
    }

    private void existingLoan(Book book, Member member, LocalDate dueDate) {
        loanRepository.createLoan(book.id(), member.id(), dueDate.minusDays(14), dueDate);
    }

    private int available(Book book) {
        return loanService.availability(List.of(book)).get(0).available();
    }

    @Nested
    @DisplayName("borrow")
    class Borrow {

        @Test
        @DisplayName("o prazo de devolução é de 14 dias")
        void prazoDe14Dias() {
            Loan loan = loanService.borrow(DUNA.id(), ANA.id());

            assertEquals(TODAY, loan.borrowedAt());
            assertEquals(TODAY.plusDays(14), loan.dueDate());
        }

        @Test
        @DisplayName("no dia do prazo ainda não está atrasado e pode pegar outro livro")
        void noDiaDoPrazoNaoEstaAtrasado() {
            existingLoan(HOBBIT, ANA, TODAY);

            assertDoesNotThrow(() -> loanService.borrow(DUNA.id(), ANA.id()));
        }

        @Test
        @DisplayName("recusa quando não há exemplar livre")
        void semExemplar() {
            loanService.borrow(NEUROMANCER.id(), BRUNO.id());

            BusinessException e = assertThrows(BusinessException.class,
                    () -> loanService.borrow(NEUROMANCER.id(), ANA.id()));
            assertTrue(e.getMessage().contains("não há exemplar disponível"));
        }

        @Test
        @DisplayName("recusa o quarto empréstimo ao mesmo tempo")
        void limiteDeEmprestimos() {
            loanService.borrow(HOBBIT.id(), ANA.id());
            loanService.borrow(CORTICO.id(), ANA.id());
            loanService.borrow(VIDAS_SECAS.id(), ANA.id());

            BusinessException e = assertThrows(BusinessException.class,
                    () -> loanService.borrow(DUNA.id(), ANA.id()));
            assertTrue(e.getMessage().contains("limite"));
        }

        @Test
        @DisplayName("recusa quem tem devolução atrasada")
        void atrasadoNaoPegaLivro() {
            existingLoan(HOBBIT, ANA, TODAY.minusDays(1));

            BusinessException e = assertThrows(BusinessException.class,
                    () -> loanService.borrow(DUNA.id(), ANA.id()));
            assertTrue(e.getMessage().contains("atrasada"));
        }

        @Test
        @DisplayName("recusa um segundo exemplar do mesmo título para o mesmo membro")
        void mesmoTitulo() {
            loanService.borrow(DUNA.id(), ANA.id());

            BusinessException e = assertThrows(BusinessException.class,
                    () -> loanService.borrow(DUNA.id(), ANA.id()));
            assertTrue(e.getMessage().contains("já está com um exemplar"));
        }
    }

    @Nested
    @DisplayName("giveBack")
    class GiveBack {

        @Test
        @DisplayName("devolver no dia do prazo não tem atraso")
        void devolucaoNoDiaDoPrazo() {
            existingLoan(DUNA, ANA, TODAY);

            ReturnReceipt receipt = loanService.giveBack(DUNA.id(), ANA.id());

            assertFalse(receipt.wasLate());
            assertEquals(0, receipt.daysOverdue());
        }

        @Test
        @DisplayName("devolução atrasada informa os dias de atraso")
        void devolucaoAtrasada() {
            existingLoan(DUNA, ANA, TODAY.minusDays(6));

            ReturnReceipt receipt = loanService.giveBack(DUNA.id(), ANA.id());

            assertTrue(receipt.wasLate());
            assertEquals(6, receipt.daysOverdue());
        }

        @Test
        @DisplayName("recusa devolver um livro que não está com o membro")
        void devolverSemEmprestimo() {
            loanService.borrow(DUNA.id(), ANA.id());

            assertThrows(BusinessException.class, () -> loanService.giveBack(DUNA.id(), BRUNO.id()));
            assertThrows(BusinessException.class, () -> loanService.giveBack(NEUROMANCER.id(), ANA.id()));
        }
    }

    @Nested
    @DisplayName("availability")
    class Availability {

        @Test
        @DisplayName("emprestar tira um exemplar da prateleira e devolver insere de volta")
        void disponibilidade() {
            assertEquals(3, available(DUNA));

            loanService.borrow(DUNA.id(), ANA.id());
            assertEquals(2, available(DUNA));

            loanService.giveBack(DUNA.id(), ANA.id());
            assertEquals(3, available(DUNA));
        }
    }

    @Nested
    @DisplayName("memberLoans")
    class MemberLoans {

        @Test
        @DisplayName("os empréstimos do membro vêm ordenados pelo prazo, com os dias de atraso")
        void emprestimosDoMembro() {
            existingLoan(HOBBIT, ANA, TODAY.plusDays(5));
            existingLoan(CORTICO, ANA, TODAY.minusDays(2));
            existingLoan(DUNA, BRUNO, TODAY.minusDays(1));

            List<ActiveLoan> loans = loanService.memberLoans(ANA);

            assertEquals(2, loans.size());
            assertEquals(CORTICO, loans.get(0).book());
            assertEquals(2, loans.get(0).daysOverdue());
            assertEquals(HOBBIT, loans.get(1).book());
            assertFalse(loans.get(1).isOverdue());
        }
    }
}