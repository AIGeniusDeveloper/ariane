package com.ariane.domain;

import java.io.Serializable;
import java.util.Map;
import java.util.List;

public record KnowledgeNode(
        String id,
        String concept,
        Map<String, Object> properties,
        List<Relationship> relationships) implements Serializable {
    public record Relationship(
            String type,
            String targetNodeId) implements Serializable {
    }
}
