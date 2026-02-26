package com.ariane.domain.port;

import com.ariane.domain.KnowledgeNode;
import java.util.List;

public interface IKnowledgeRepository {
    void saveAll(List<KnowledgeNode> nodes);
}
