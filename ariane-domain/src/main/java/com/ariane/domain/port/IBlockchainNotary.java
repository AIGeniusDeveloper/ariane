package com.ariane.domain.port;

import com.ariane.domain.KnowledgeNode;
import java.util.List;

public interface IBlockchainNotary {
    String anchor(List<KnowledgeNode> nodes);
}
