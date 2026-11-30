package biblioteca.cli;

import biblioteca.exception.BusinessException;
import biblioteca.exception.NotFoundException;

import java.util.*;

/** A conversa com o usuário: mostra o prompt, lê a linha e despacha para o comando */
public final class Shell {

    private static final String HELP = "ajuda";
    private static final String EXIT = "sair";

    private final Map<String, CommandDefinition> commands = new LinkedHashMap<>();

    public Shell(List<CommandGroup> groups) {
        for (CommandGroup group : groups) {
            for (CommandDefinition definition : group.commands()) {
                register(definition);
            }
        }
    }

    private void register(CommandDefinition definition) {
        String name = definition.name();
        if (name.equals(HELP) || name.equals(EXIT) || commands.containsKey(name)) {
            throw new IllegalStateException("comando registrado mais de uma vez: " + name);
        }
        commands.put(name, definition);
    }

    public void run() {
        Scanner scanner = new Scanner(System.in);

        Console.title("Biblioteca");
        Console.info("Digite 'ajuda' para ver os comandos, 'sair' para encerrar.");

        while (true) {
            Console.prompt();
            if (!scanner.hasNextLine()) {
                return;
            }

            Optional<Command> parsed = Command.parse(scanner.nextLine());
            if (parsed.isEmpty()) {
                continue;
            }
            Command command = parsed.get();

            try {
                if (!dispatch(command)) {
                    return;
                }
            } catch (BusinessException | NotFoundException e) {
                Console.error(e.getMessage());
            } catch (RuntimeException e) {
                Console.unexpected(e);
            }
        }
    }

    /** Devolve {@code false} quando o comando é "sair" */
    private boolean dispatch(Command command) {
        switch (command.name()) {
            case EXIT -> {
                Console.info("Até mais.");
                return false;
            }
            case HELP -> help();
            default -> {
                CommandDefinition definition = commands.get(command.name());
                if (definition == null) {
                    Console.error("não conheço o comando '" + command.name() + "'. Tente 'ajuda'.");
                } else {
                    definition.action().accept(command);
                }
            }
        }
        return true;
    }

    private void help() {
        List<List<String>> rows = new ArrayList<>();
        for (CommandDefinition definition : commands.values()) {
            rows.add(List.of(definition.usage(), definition.description()));
        }
        rows.add(List.of(HELP, "mostra esta lista"));
        rows.add(List.of(EXIT, "encerra o programa"));

        Console.title("Comandos");
        Console.table(List.of("comando", "o que faz"), rows);
    }
}
