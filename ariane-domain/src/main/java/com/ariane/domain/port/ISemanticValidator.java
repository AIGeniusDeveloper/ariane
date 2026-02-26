package com.ariane.domain.port;

import com.ariane.domain.KnowledgeNode;
import java.util.List;

public interface ISemanticValidator {
    List<String> validate(List<KnowledgeNode> nodes);
}
