package biblioteca.data;

import biblioteca.model.Book;
import biblioteca.util.TextNormalizer;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Os livros do acervo, em memória
 */
public final class BookRepository {

    private final List<Book> books;

    public BookRepository(List<Book> books) {
        this.books = List.copyOf(books);
    }

    public List<Book> books() {
        return books;
    }

    public Optional<Book> findBook(int id) {
        return books.stream().filter(book -> book.id() == id).findFirst();
    }

    public List<Book> findBooks(Collection<Integer> ids) {
        Set<Integer> wanted = Set.copyOf(ids);
        return books.stream().filter(book -> wanted.contains(book.id())).toList();
    }

    public List<Book> findByText(String text) {
        String wanted = TextNormalizer.normalize(text);
        return books.stream()
                .filter(book -> TextNormalizer.normalize(book.title()).contains(wanted)
                        || TextNormalizer.normalize(book.author()).contains(wanted)
                        || TextNormalizer.normalize(book.genre()).contains(wanted))
                .toList();
    }
}