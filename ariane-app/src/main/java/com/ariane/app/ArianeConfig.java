package com.ariane.app;

import com.ariane.domain.port.IAExtractor;
import com.ariane.domain.port.IBlockchainNotary;
import com.ariane.domain.port.ISemanticValidator;
import com.ariane.domain.port.IKnowledgeRepository;
import com.ariane.domain.port.ArianeObserver;
import com.ariane.infrastructure.ai.LangChainExtractor;
import com.ariane.infrastructure.blockchain.Web3jNotary;
import com.ariane.infrastructure.ontology.JenaValidator;
import com.ariane.infrastructure.persistence.Neo4jRepository;
import com.ariane.infrastructure.monitoring.MicrometerObserver;
import com.ariane.usecase.ArianeWorkflow;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.micrometer.core.instrument.MeterRegistry;

@Configuration
public class ArianeConfig {

    @Bean
    public IAExtractor extractor() {
        // Fallback to Mock due to environment memory constraints for Ollama
        return new com.ariane.infrastructure.ai.MockExtractor();
    }

    @Bean
    public ISemanticValidator validator() {
        return new JenaValidator();
    }

    @Bean
    public IBlockchainNotary notary() {
        return new Web3jNotary();
    }

    @Bean
    public IKnowledgeRepository repository() {
        return new Neo4jRepository();
    }

    @Bean
    public ArianeObserver observer(MeterRegistry registry) {
        return new MicrometerObserver(registry);
    }

    @Bean
    public ArianeWorkflow workflow(IAExtractor extractor, ISemanticValidator validator,
            IBlockchainNotary notary, IKnowledgeRepository repository,
            ArianeObserver observer) {
        return new ArianeWorkflow(extractor, validator, notary, repository, observer);
    }
}
