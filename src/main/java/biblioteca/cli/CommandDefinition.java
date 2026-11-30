package biblioteca.cli;

import java.util.function.Consumer;

public record CommandDefinition(
        String name, String usage, String description, Consumer<Command> action
) {
}