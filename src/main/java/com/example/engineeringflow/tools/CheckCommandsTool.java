package com.example.engineeringflow.tools;

import org.springaicommunity.mcp.annotation.McpTool;
import org.springaicommunity.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import com.example.engineeringflow.rules.RuleLibrary;

@Component
public class CheckCommandsTool {

    private final RuleLibrary rules;

    public CheckCommandsTool(RuleLibrary rules) {
        this.rules = rules;
    }

    @McpTool(name = "get_check_commands", description = """
            Gives the commands that decide whether a change is done for a stack: build, tests and lint. \
            Run them yourself in the project, and fix and run them again until all of them pass.""")
    public String getCheckCommands(
            @McpToolParam(description = "The stack of the project, as get_context lists them") String stack) {
        return rules.stackCommands(stack);
    }
}
