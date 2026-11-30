package biblioteca.config;

import biblioteca.cli.Console;

import java.io.IOException;
import java.util.logging.FileHandler;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

public final class LoggingConfig {

    private static final Logger ROOT = Logger.getLogger("biblioteca");

    private LoggingConfig() {
    }

    public static void configure() {
        ROOT.setUseParentHandlers(false);
        try {
            FileHandler file = new FileHandler("biblioteca.log", true);
            file.setFormatter(new SimpleFormatter());
            ROOT.addHandler(file);
        } catch (IOException e) {
            Console.error("não foi possível criar biblioteca.log");
        }
    }
}