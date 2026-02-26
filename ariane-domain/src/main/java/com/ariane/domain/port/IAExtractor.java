package com.ariane.domain.port;

import com.ariane.domain.KnowledgeNode;
import java.util.List;

public interface IAExtractor {
    List<KnowledgeNode> extract(String text, List<String> previousErrors);
}
