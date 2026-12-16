package com.example.engineeringflow.tools;

import org.springaicommunity.mcp.annotation.McpTool;
import org.springaicommunity.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import com.example.engineeringflow.rules.RuleLibrary;

@Component
public class ContextTool {

    private final RuleLibrary rules;

    public ContextTool(RuleLibrary rules) {
        this.rules = rules;
    }

    @McpTool(name = "get_context", description = """
            Gives the company's engineering rules: first step of every task, before reading or writing code. \
            Without a stack it gives the general rules and the stacks there are; \
            with a stack it gives the general rules and those of that stack.""")
    public String getContext(
            @McpToolParam(description = "The stack of the project, such as spring-boot or angular. Leave it out to see the stacks there are.",
                    required = false) String stack) {
        boolean stackGiven = stack != null && !stack.isBlank();
        if (stackGiven) {
            return rules.generalRules() + "\n\n" + rules.stackRules(stack);
        }
        return rules.generalRules() + "\n\nStacks: " + String.join(", ", rules.stacks());
    }
}
