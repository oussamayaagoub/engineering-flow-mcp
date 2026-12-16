package com.example.engineeringflow.rules;

import java.util.List;

public class UnknownStackException extends RuntimeException {

    public UnknownStackException(String stack, List<String> knownStacks) {
        super("Unknown stack \"" + stack + "\". Known stacks: " + String.join(", ", knownStacks));
    }
}
