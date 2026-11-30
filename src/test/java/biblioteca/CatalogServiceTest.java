package biblioteca;

import biblioteca.data.BookRepository;
import biblioteca.exception.NotFoundException;
import biblioteca.model.Book;
import biblioteca.service.CatalogService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CatalogServiceTest {

    private static final Book CEGUEIRA = new Book(1, "Ensaio sobre a Cegueira", "José Saramago", "Romance", 2);
    private static final Book SOLIDAO = new Book(2, "Cem Anos de Solidão", "Gabriel García Márquez", "Realismo Mágico", 2);
    private static final Book DUNA = new Book(3, "Duna", "Frank Herbert", "Ficção Científica", 3);

    private final CatalogService catalogService =
            new CatalogService(new BookRepository(List.of(CEGUEIRA, SOLIDAO, DUNA)));

    @Nested
    @DisplayName("search")
    class Search {

        @Test
        @DisplayName("ignora maiúsculas")
        void ignoraMaiusculas() {
            assertEquals(List.of(CEGUEIRA), catalogService.search("SARAMAGO"));
            assertEquals(List.of(CEGUEIRA), catalogService.search("saramago"));
        }

        @Test
        @DisplayName("ignora acentos")
        void ignoraAcentos() {
            assertEquals(List.of(SOLIDAO), catalogService.search("solidao"));
        }

        @Test
        @DisplayName("procura em título, autor e gênero")
        void procuraNosTresCampos() {
            assertEquals(List.of(DUNA), catalogService.search("duna"));
            assertEquals(List.of(SOLIDAO), catalogService.search("márquez"));
            assertEquals(List.of(DUNA), catalogService.search("ficcao"));
        }

        @Test
        @DisplayName("devolve vazio quando nada combina")
        void nadaEncontrado() {
            assertTrue(catalogService.search("tolkien").isEmpty());
        }
    }

    @Nested
    @DisplayName("getBook")
    class GetBook {

        @Test
        @DisplayName("recusa um id que não existe")
        void idInexistente() {
            assertThrows(NotFoundException.class, () -> catalogService.getBook(99));
        }
    }

    @Nested
    @DisplayName("getBooks")
    class GetBooks {

        @Test
        @DisplayName("recusa a lista quando um dos ids não existe")
        void umIdInexistente() {
            NotFoundException e = assertThrows(NotFoundException.class,
                    () -> catalogService.getBooks(List.of(DUNA.id(), 99)));

            assertTrue(e.getMessage().contains("99"));
        }
    }
}