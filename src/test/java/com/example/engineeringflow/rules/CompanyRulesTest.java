package com.example.engineeringflow.rules;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class CompanyRulesTest {

    private final RuleLibrary rules = new RuleLibrary(Path.of("rules"));

    @Test
    void hasTheGeneralRulesFile() {
        assertThatCode(rules::generalRules).doesNotThrowAnyException();
    }

    @ParameterizedTest
    @EnumSource(Step.class)
    void hasAGuideFileForEveryStep(Step step) {
        assertThatCode(() -> rules.stepGuide(step)).doesNotThrowAnyException();
    }

    @Test
    void everyStackHasItsRulesAndCommandsFiles() {
        assertThat(rules.stacks()).isNotEmpty();
        for (String stack : rules.stacks()) {
            assertThatCode(() -> {
                rules.stackRules(stack);
                rules.stackCommands(stack);
            }).as("stack %s", stack).doesNotThrowAnyException();
        }
    }
}
