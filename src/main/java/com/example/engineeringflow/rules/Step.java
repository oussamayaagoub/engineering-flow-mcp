package com.example.engineeringflow.rules;

public enum Step {

    SPEC_QUESTIONS("spec-questions.md"),
    DESIGN_TEMPLATE("design-template.md"),
    SPLIT_CHANGE("split-change.md"),
    REVIEW_CHECKLIST("review-checklist.md");

    private final String fileName;

    Step(String fileName) {
        this.fileName = fileName;
    }

    public String fileName() {
        return fileName;
    }
}
