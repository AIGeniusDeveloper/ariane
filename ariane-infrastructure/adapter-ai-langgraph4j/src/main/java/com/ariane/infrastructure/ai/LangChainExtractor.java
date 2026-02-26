package com.ariane.infrastructure.ai;

import com.ariane.domain.KnowledgeNode;
import com.ariane.domain.port.IAExtractor;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.SystemMessage;

import java.util.List;

public class LangChainExtractor implements IAExtractor {

    private final ExtractionService service;

    public LangChainExtractor(String apiKey) {
        ChatLanguageModel model = OpenAiChatModel.builder()
                .apiKey(apiKey)
                .modelName("gpt-4o")
                .build();

        this.service = AiServices.create(ExtractionService.class, model);
    }

    // Constructor for Ollama or other models
    public LangChainExtractor(ChatLanguageModel model) {
        this.service = AiServices.create(ExtractionService.class, model);
    }

    @Override
    public List<KnowledgeNode> extract(String text, List<String> previousErrors) {
        ExtractionResult result;
        if (previousErrors != null && !previousErrors.isEmpty()) {
            result = service.extractWithCorrection(text, previousErrors.toString());
        } else {
            result = service.extract(text);
        }
        return result.nodes();
    }

    public record ExtractionResult(List<KnowledgeNode> nodes) {
    }

    interface ExtractionService {
        @SystemMessage("Extract a list of knowledge nodes from the text. Each node must have a concept (e.g., Person, Organization) and properties. Define relationships between nodes.")
        @UserMessage("Text: {{it}}")
        ExtractionResult extract(String text);

        @SystemMessage("Extract a list of knowledge nodes from the text. The previous extraction had the following errors: {{errors}}. Please correct them.")
        @UserMessage("Text: {{text}}")
        ExtractionResult extractWithCorrection(@dev.langchain4j.service.V("text") String text,
                @dev.langchain4j.service.V("errors") String errors);
    }
}
