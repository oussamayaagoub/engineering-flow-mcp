package com.example.engineeringflow.rules;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class RuleLibraryTest {

    @TempDir
    Path rulesFolder;

    private RuleLibrary rules;

    @BeforeEach
    void writeRules() throws IOException {
        Files.writeString(rulesFolder.resolve("general.md"), "general rules");
        Path steps = Files.createDirectories(rulesFolder.resolve("steps"));
        Files.writeString(steps.resolve("spec-questions.md"), "ask four questions");
        Path java = Files.createDirectories(rulesFolder.resolve("stacks/java"));
        Files.writeString(java.resolve("rules.md"), "java rules");
        Files.writeString(java.resolve("commands.md"), "mvn verify");
        Files.createDirectories(rulesFolder.resolve("stacks/angular"));
        rules = new RuleLibrary(rulesFolder);
    }

    @Test
    void readsTheGeneralRules() {
        assertThat(rules.generalRules()).isEqualTo("general rules");
    }

    @Test
    void readsTheGuideOfAStep() {
        assertThat(rules.stepGuide(Step.SPEC_QUESTIONS)).isEqualTo("ask four questions");
    }

    @Test
    void listsEveryStackFolderInOrder() {
        assertThat(rules.stacks()).containsExactly("angular", "java");
    }

    @Test
    void readsTheRulesAndCommandsOfAStack() {
        assertThat(rules.stackRules("java")).isEqualTo("java rules");
        assertThat(rules.stackCommands("java")).isEqualTo("mvn verify");
    }

    @Test
    void servesARuleChangedAfterStart() throws IOException {
        Files.writeString(rulesFolder.resolve("general.md"), "new general rules");

        assertThat(rules.generalRules()).isEqualTo("new general rules");
    }

    @Test
    void refusesAnUnknownStackAndNamesTheKnownOnes() {
        assertThatThrownBy(() -> rules.stackRules("cobol"))
                .isInstanceOf(UnknownStackException.class)
                .hasMessageContaining("angular, java");
    }

    @Test
    void refusesAStackThatPointsOutsideTheRulesFolder() {
        assertThatThrownBy(() -> rules.stackRules("../../etc"))
                .isInstanceOf(UnknownStackException.class);
    }
}
