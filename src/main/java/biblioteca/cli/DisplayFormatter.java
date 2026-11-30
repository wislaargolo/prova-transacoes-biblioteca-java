package biblioteca.cli;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/** Transforma valores em texto para a tela */
final class DisplayFormatter {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private DisplayFormatter() {
    }

    static String date(LocalDate date) {
        return DATE.format(date);
    }

    static String days(long count) {
        return count + (count == 1 ? " dia" : " dias");
    }
}
