package com.example.engineeringflow.tools;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;

import org.junit.jupiter.api.Test;

import com.example.engineeringflow.rules.RuleLibrary;

class ContextToolTest {

    private final RuleLibrary rules = new RuleLibrary(Path.of("src/test/resources/rules"));
    private final ContextTool tool = new ContextTool(rules);

    @Test
    void withoutAStackGivesTheGeneralRulesAndTheStacks() {
        String context = tool.getContext(null);

        assertThat(context).startsWith("General rules for tests");
        assertThat(context).contains("Stacks: example");
    }

    @Test
    void withAStackAddsItsRules() {
        String context = tool.getContext("example");

        assertThat(context).startsWith("General rules for tests");
        assertThat(context).contains("Example stack rules");
    }
}
