package com.example.engineeringflow.rules;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;


@Component
public class RuleLibrary {

    private static final String STACKS_FOLDER = "stacks";
    private static final String STACK_RULES_FILE = "rules.md";
    private static final String STACK_COMMANDS_FILE = "commands.md";

    private final Path rulesFolder;

    public RuleLibrary(@Value("${engineering-flow.rules-folder}") Path rulesFolder) {
        this.rulesFolder = rulesFolder;
    }

    public String generalRules() {
        return read(rulesFolder.resolve("general.md"));
    }

    public String stepGuide(Step step) {
        return read(rulesFolder.resolve("steps").resolve(step.fileName()));
    }

    public String stackRules(String stack) {
        return read(stackFolder(stack).resolve(STACK_RULES_FILE));
    }

    public String stackCommands(String stack) {
        return read(stackFolder(stack).resolve(STACK_COMMANDS_FILE));
    }

    public List<String> stacks() {
        try (Stream<Path> entries = Files.list(rulesFolder.resolve(STACKS_FOLDER))) {
            return entries.filter(Files::isDirectory)
                    .map(folder -> folder.getFileName().toString())
                    .sorted()
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private Path stackFolder(String stack) {
        boolean isKnownStack = stacks().contains(stack);
        if (!isKnownStack) {
            throw new UnknownStackException(stack, stacks());
        }
        return rulesFolder.resolve(STACKS_FOLDER).resolve(stack);
    }

    private static String read(Path file) {
        try {
            return Files.readString(file);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
