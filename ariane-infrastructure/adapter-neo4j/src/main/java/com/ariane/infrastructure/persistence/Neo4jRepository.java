package com.ariane.infrastructure.persistence;

import com.ariane.domain.KnowledgeNode;
import com.ariane.domain.port.IKnowledgeRepository;
import org.neo4j.driver.Driver;
import org.neo4j.driver.GraphDatabase;
import org.neo4j.driver.Session;

import java.util.List;
import java.util.Map;

public class Neo4jRepository implements IKnowledgeRepository {

    private final Driver driver;

    public Neo4jRepository() {
        this.driver = GraphDatabase.driver("bolt://localhost:7687", org.neo4j.driver.AuthTokens.basic("neo4j", "password"));
    }

    @Override
    public void saveAll(List<KnowledgeNode> nodes) {
        try (Session session = driver.session()) {
            session.executeWrite(tx -> {
                for (KnowledgeNode node : nodes) {
                    tx.run("MERGE (n:" + node.concept() + " {id: $id}) " +
                           "SET n += $props", 
                           Map.of("id", node.id(), "props", node.properties()));
                    
                    if (node.relationships() != null) {
                        for (KnowledgeNode.Relationship rel : node.relationships()) {
                            tx.run("MATCH (a {id: $aId}), (b {id: $bId}) " +
                                   "MERGE (a)-[:" + rel.type() + "]->(b)",
                                   Map.of("aId", node.id(), "bId", rel.targetNodeId()));
                        }
                    }
                }
                return null;
            });
        }
    }
}
