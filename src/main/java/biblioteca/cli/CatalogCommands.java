package biblioteca.cli;

import biblioteca.dto.BookAvailability;
import biblioteca.model.Book;
import biblioteca.service.CatalogService;
import biblioteca.service.LoanService;

import java.util.ArrayList;
import java.util.List;

/** Os comandos do acervo: listar e buscar. */
public final class CatalogCommands implements CommandGroup {

    private final CatalogService catalogService;
    private final LoanService loanService;

    public CatalogCommands(CatalogService catalogService, LoanService loanService) {
        this.catalogService = catalogService;
        this.loanService = loanService;
    }

    @Override
    public List<CommandDefinition> commands() {
        return List.of(
                new CommandDefinition("listar", "listar", "mostra o acervo", command -> catalog()),
                new CommandDefinition("buscar", "buscar <termo>", "procura por título, autor ou gênero", this::search));
    }

    /**
     * Comando de referência: se ficar em dúvida sobre estilo, copie o que está
     * aqui.
     */
    private void catalog() {
        Console.title("Acervo");
        showBooks(catalogService.catalog());
    }

    private void search(Command command) {
        if (command.arguments().isEmpty()) {
            Console.error("diga o que procurar. Uso: buscar <termo>");
            return;
        }

        String term = String.join(" ", command.arguments());
        List<Book> found = catalogService.search(term);
        if (found.isEmpty()) {
            Console.info("Nenhum livro encontrado para '" + term + "'.");
            return;
        }

        Console.title("Busca: " + term);
        showBooks(found);
    }

    private void showBooks(List<Book> books) {
        List<List<String>> rows = new ArrayList<>();
        for (BookAvailability entry : loanService.availability(books)) {
            Book book = entry.book();
            rows.add(List.of(
                    String.valueOf(book.id()),
                    book.title(),
                    book.author(),
                    book.genre(),
                    String.valueOf(entry.available()),
                    String.valueOf(book.copies())));
        }

        Console.table(List.of("id", "título", "autor", "gênero", "disponíveis", "total"), rows);
    }
}