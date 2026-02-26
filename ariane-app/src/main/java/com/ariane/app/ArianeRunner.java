package com.ariane.app;

import com.ariane.domain.ArianeState;
import com.ariane.usecase.ArianeWorkflow;
import org.bsc.langgraph4j.StateGraph;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class ArianeRunner implements CommandLineRunner {

    private final ArianeWorkflow workflow;

    public ArianeRunner(ArianeWorkflow workflow) {
        this.workflow = workflow;
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("Starting Ariane MVP Workflow...");

        try {
            StateGraph<ArianeState> graph = workflow.buildGraph();

            Map<String, Object> inputs = Map.of("sourceText", "John Doe works at Google.");

            graph.compile()
                    .stream(inputs)
                    .forEach(step -> {
                        System.out.println(
                                "Step: " + step.node() + " | State errors: " + step.state().getValidationErrors());
                    });
        } catch (org.bsc.langgraph4j.GraphStateException e) {
            System.err.println("Error in graph execution: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println("Ariane Workflow Completed.");
    }
}
