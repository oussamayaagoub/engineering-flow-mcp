package com.example.engineeringflow.tools;

import org.springaicommunity.mcp.annotation.McpTool;
import org.springframework.stereotype.Component;

import com.example.engineeringflow.rules.RuleLibrary;
import com.example.engineeringflow.rules.Step;

@Component
public class StepGuideTools {

    private final RuleLibrary rules;

    public StepGuideTools(RuleLibrary rules) {
        this.rules = rules;
    }

    @McpTool(name = "get_spec_questions", description = """
            How to question a new idea before any code: read the project without changing anything, \
            then ask the developer the hard edge-case questions this guide gives.""")
    public String getSpecQuestions() {
        return rules.stepGuide(Step.SPEC_QUESTIONS);
    }

    @McpTool(name = "get_design_template", description = """
            The short design document to write with the developer's answers, \
            and to get approved before touching any code.""")
    public String getDesignTemplate() {
        return rules.stepGuide(Step.DESIGN_TEMPLATE);
    }

    @McpTool(name = "get_split_guide", description = """
            How to split a big change into small vertical parts, each with its own design, branch, tests and pull request.""")
    public String getSplitGuide() {
        return rules.stepGuide(Step.SPLIT_CHANGE);
    }

    @McpTool(name = "get_review_checklist", description = """
            How to review a change against its approved design before opening the pull request.""")
    public String getReviewChecklist() {
        return rules.stepGuide(Step.REVIEW_CHECKLIST);
    }
}
