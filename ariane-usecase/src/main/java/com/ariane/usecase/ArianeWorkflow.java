package com.ariane.usecase;

import com.ariane.domain.ArianeState;
import com.ariane.domain.KnowledgeNode;
import com.ariane.domain.port.IAExtractor;
import com.ariane.domain.port.IBlockchainNotary;
import com.ariane.domain.port.ISemanticValidator;
import org.bsc.langgraph4j.GraphStateException;
import org.bsc.langgraph4j.StateGraph;
import org.bsc.langgraph4j.action.AsyncEdgeAction;
import org.bsc.langgraph4j.action.AsyncNodeAction;
import org.bsc.langgraph4j.state.AgentState;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import com.ariane.domain.port.ArianeObserver;
import com.ariane.domain.port.IKnowledgeRepository;

public class ArianeWorkflow {

    private final IAExtractor extractor;
    private final ISemanticValidator validator;
    private final IBlockchainNotary notary;
    private final IKnowledgeRepository repository;
    private final ArianeObserver observer;

    public ArianeWorkflow(IAExtractor extractor, ISemanticValidator validator, IBlockchainNotary notary,
            IKnowledgeRepository repository, ArianeObserver observer) {
        this.extractor = extractor;
        this.validator = validator;
        this.notary = notary;
        this.repository = repository;
        this.observer = observer;
    }

    public StateGraph<ArianeState> buildGraph() throws GraphStateException {
        return new StateGraph<>(ArianeState::new)
                .addEdge("__START__", "extraction")
                .addNode("extraction", (AsyncNodeAction<ArianeState>) this::extractionNode)
                .addNode("validation", (AsyncNodeAction<ArianeState>) this::validationNode)
                .addNode("persistence", (AsyncNodeAction<ArianeState>) this::persistenceNode)
                .addNode("notarization", (AsyncNodeAction<ArianeState>) this::notarizationNode)
                .addEdge("extraction", "validation")
                .addConditionalEdges("validation", (AsyncEdgeAction<ArianeState>) this::routingDecision, Map.of(
                        "valid", "persistence",
                        "retry", "extraction",
                        "fail", "__END__"))
                .addEdge("persistence", "notarization")
                .addEdge("notarization", "__END__");
    }

    private CompletableFuture<Map<String, Object>> persistenceNode(ArianeState state) {
        System.out.println("Node: Persistence - Starting...");
        try {
            repository.saveAll(state.getExtractedNodes());
            System.out.println("Node: Persistence - COMPLETED.");
            observer.onStepCompleted("persistence", state);
            return CompletableFuture.completedFuture(Map.of("persisted", true));
        } catch (Exception e) {
            System.err.println("Node: Persistence - FAILED: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    private CompletableFuture<Map<String, Object>> extractionNode(ArianeState state) {
        System.out.println("Node: Extraction - Starting...");
        try {
            List<KnowledgeNode> nodes = extractor.extract(state.getSourceText(), state.getValidationErrors());
            System.out.println("Node: Extraction - Extracted " + nodes.size() + " nodes.");
            state.setExtractedNodes(nodes);
            observer.onStepCompleted("extraction", state);
            return CompletableFuture.completedFuture(Map.of("extractedNodes", nodes));
        } catch (Exception e) {
            System.err.println("Node: Extraction - FAILED: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    private CompletableFuture<Map<String, Object>> validationNode(ArianeState state) {
        System.out.println("Node: Validation - Starting...");
        try {
            List<String> errors = validator.validate(state.getExtractedNodes());
            System.out.println("Node: Validation - Found " + errors.size() + " errors.");
            state.setValidationErrors(errors);
            if (!errors.isEmpty()) {
                state.incrementRetryCount(); // We might need to persist this too, but let's see
                errors.forEach(err -> observer.onLogicViolation("OWL2_CONSISTENCY", err));
            }
            observer.onStepCompleted("validation", state);
            return CompletableFuture.completedFuture(Map.of(
                    "validationErrors", errors,
                    "retryCount", state.getRetryCount()));
        } catch (Exception e) {
            System.err.println("Node: Validation - FAILED: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    private CompletableFuture<Map<String, Object>> notarizationNode(ArianeState state) {
        String txHash = notary.anchor(state.getExtractedNodes());
        observer.onAnchorSuccess(txHash);
        observer.onStepCompleted("notarization", state);
        return CompletableFuture.completedFuture(Map.of("txHash", txHash));
    }

    private CompletableFuture<String> routingDecision(ArianeState state) {
        if (state.getValidationErrors().isEmpty()) {
            return CompletableFuture.completedFuture("valid");
        } else if (state.getRetryCount() < 3) {
            return CompletableFuture.completedFuture("retry");
        } else {
            return CompletableFuture.completedFuture("fail");
        }
    }
}
