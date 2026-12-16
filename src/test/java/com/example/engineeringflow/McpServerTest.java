package com.example.engineeringflow;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;

import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.client.transport.HttpClientStreamableHttpTransport;
import io.modelcontextprotocol.spec.McpSchema.CallToolRequest;
import io.modelcontextprotocol.spec.McpSchema.CallToolResult;
import io.modelcontextprotocol.spec.McpSchema.TextContent;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT,
        properties = "engineering-flow.rules-folder=src/test/resources/rules")
class McpServerTest {

    @LocalServerPort
    private int port;

    private McpSyncClient client;

    @BeforeEach
    void connect() {
        var transport = HttpClientStreamableHttpTransport.builder("http://localhost:" + port).build();
        client = McpClient.sync(transport).build();
        client.initialize();
    }

    @AfterEach
    void disconnect() {
        client.closeGracefully();
    }

    @Test
    void offersEveryToolOfTheFlow() {
        List<String> names = client.listTools().tools().stream().map(tool -> tool.name()).toList();

        assertThat(names).containsExactlyInAnyOrder(
                "get_context",
                "get_spec_questions",
                "get_design_template",
                "get_split_guide",
                "get_check_commands",
                "get_review_checklist");
    }

    @Test
    void givesTheRulesOfAStack() {
        CallToolResult result = client.callTool(new CallToolRequest("get_context", Map.of("stack", "example")));

        assertThat(result.isError()).isFalse();
        assertThat(textOf(result)).contains("Example stack rules");
    }

    @Test
    void answersAnUnknownStackWithAnErrorThatNamesTheKnownOnes() {
        CallToolResult result = client.callTool(new CallToolRequest("get_check_commands", Map.of("stack", "cobol")));

        assertThat(result.isError()).isTrue();
        assertThat(textOf(result)).contains("Known stacks: example");
    }

    private static String textOf(CallToolResult result) {
        return ((TextContent) result.content().get(0)).text();
    }
}
