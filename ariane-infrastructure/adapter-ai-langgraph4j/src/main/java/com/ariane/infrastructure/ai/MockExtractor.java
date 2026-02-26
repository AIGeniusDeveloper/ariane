package com.ariane.infrastructure.ai;

import com.ariane.domain.KnowledgeNode;
import com.ariane.domain.port.IAExtractor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MockExtractor implements IAExtractor {

    @Override
    public List<KnowledgeNode> extract(String text, List<String> previousErrors) {
        System.out.println("[MOCK] Simulating AI Extraction for text: " + text);

        List<KnowledgeNode> nodes = new ArrayList<>();

        // Simulate "John Doe works at Google."
        Map<String, Object> johnProps = new HashMap<>();
        johnProps.put("name", "John Doe");
        nodes.add(new KnowledgeNode("1", "Person", johnProps,
                List.of(new KnowledgeNode.Relationship("works_at", "2"))));

        Map<String, Object> googleProps = new HashMap<>();
        googleProps.put("name", "Google");
        nodes.add(new KnowledgeNode("2", "Organization", googleProps, List.of()));

        return nodes;
    }
}
