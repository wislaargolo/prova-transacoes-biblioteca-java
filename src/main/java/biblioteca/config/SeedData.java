package biblioteca.config;

import biblioteca.data.LoanRepository;
import biblioteca.model.Book;
import biblioteca.model.Member;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/**
 * Os dados de quando a biblioteca acabou de abrir
 */
public final class SeedData {

    private SeedData() {
    }

    public static List<Book> books() {
        return List.of(
                new Book(1, "Duna", "Frank Herbert", "Ficção Científica", 3),
                new Book(2, "Ensaio sobre a Cegueira", "José Saramago", "Romance", 2),
                new Book(3, "Memórias Póstumas de Brás Cubas", "Machado de Assis", "Romance", 4),
                new Book(4, "Cem Anos de Solidão", "Gabriel García Márquez", "Realismo Mágico", 2),
                new Book(5, "O Hobbit", "J. R. R. Tolkien", "Fantasia", 3),
                new Book(6, "Neuromancer", "William Gibson", "Ficção Científica", 1),
                new Book(7, "A Revolução dos Bichos", "George Orwell", "Fábula", 2),
                new Book(8, "O Cortiço", "Aluísio Azevedo", "Naturalismo", 1),
                new Book(9, "Vidas Secas", "Graciliano Ramos", "Romance", 2),
                new Book(10, "Fahrenheit 451", "Ray Bradbury", "Ficção Científica", 1),
                new Book(11, "O Nome do Vento", "Patrick Rothfuss", "Fantasia", 2),
                new Book(12, "Torto Arado", "Itamar Vieira Junior", "Romance", 3));
    }

    public static List<Member> members() {
        return List.of(
                new Member(1, "Ana Prado"),
                new Member(2, "Bruno Sales"),
                new Member(3, "Carla Nunes"),
                new Member(4, "Diego Farias"));
    }

    public static void loans(LoanRepository loans, Clock clock) {
        LocalDate today = LocalDate.now(clock);
        loans.createLoan(1, 1, today.minusDays(3), today.plusDays(11));
        loans.createLoan(5, 1, today.minusDays(20), today.minusDays(6));
        loans.createLoan(6, 2, today.minusDays(5), today.plusDays(9));
        loans.createLoan(1, 3, today.minusDays(10), today.plusDays(4));
    }
}