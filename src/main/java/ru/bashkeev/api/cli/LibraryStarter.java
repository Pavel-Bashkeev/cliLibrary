package ru.bashkeev.api.cli;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import ru.bashkeev.api.cli.ui.CliInterface;

@Component
@Profile("cli")
public class LibraryStarter implements CommandLineRunner {

    private final CliInterface cliInterface;

    public LibraryStarter(CliInterface cliInterface) {
        this.cliInterface = cliInterface;
    }

    @Override
    public void run(String... args) {
        cliInterface.start();
    }
}