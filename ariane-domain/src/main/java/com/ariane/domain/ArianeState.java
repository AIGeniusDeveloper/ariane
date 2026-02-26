package com.ariane.domain;

import org.bsc.langgraph4j.state.AgentState;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ArianeState extends AgentState implements Serializable {
    private final String sourceText;
    private List<KnowledgeNode> extractedNodes = new ArrayList<>();
    private List<String> validationErrors = new ArrayList<>();
    private int retryCount = 0;

    @SuppressWarnings("unchecked")
    public ArianeState(Map<String, Object> initData) {
        super(initData);
        this.sourceText = (String) initData.getOrDefault("sourceText", "");
        this.extractedNodes = (List<KnowledgeNode>) initData.getOrDefault("extractedNodes", new ArrayList<>());
        this.validationErrors = (List<String>) initData.getOrDefault("validationErrors", new ArrayList<>());
        this.retryCount = (Integer) initData.getOrDefault("retryCount", 0);
    }

    public ArianeState(String sourceText) {
        super(Map.of("sourceText", sourceText));
        this.sourceText = sourceText;
    }

    public String getSourceText() {
        return sourceText;
    }

    public List<KnowledgeNode> getExtractedNodes() {
        return extractedNodes;
    }

    public void setExtractedNodes(List<KnowledgeNode> extractedNodes) {
        this.extractedNodes = extractedNodes;
    }

    public List<String> getValidationErrors() {
        return validationErrors;
    }

    public void setValidationErrors(List<String> validationErrors) {
        this.validationErrors = validationErrors;
    }

    public int getRetryCount() {
        return retryCount;
    }

    public void incrementRetryCount() {
        this.retryCount++;
    }

    public boolean isValid() {
        return validationErrors.isEmpty();
    }
}
