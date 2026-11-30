package biblioteca.service;

import biblioteca.data.BookRepository;
import biblioteca.exception.NotFoundException;
import biblioteca.model.Book;
import biblioteca.util.TextNormalizer;

import java.util.*;
import java.util.stream.Collectors;

/**
 * O que existe no acervo e como encontrar.
 */
public final class CatalogService {

    private final BookRepository bookRepository;

    public CatalogService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    /**
     * O acervo inteiro, na ordem em que está cadastrado.
     */
    public List<Book> catalog() {
        return bookRepository.books();
    }

    public Book getBook(int id) {
        return bookRepository.findBook(id)
                .orElseThrow(() -> new NotFoundException("livro", id));
    }

    public List<Book> getBooks(Collection<Integer> ids) {
        List<Book> found = bookRepository.findBooks(ids);
        Set<Integer> foundIds = found.stream().map(Book::id).collect(Collectors.toSet());

        for (int id : ids) {
            if (!foundIds.contains(id)) {
                throw new NotFoundException("livro", id);
            }
        }
        return found;
    }

    /** Busca por trecho em título, autor ou gênero, ignorando maiúsculas e acentos. */
    public List<Book> search(String term) {
        if (term == null || term.isBlank()) {
            throw new IllegalArgumentException("o termo de busca não pode ser vazio");
        }
        return bookRepository.findByText(term.strip());
    }
}