package guru.springframework.springaiintro.services;

import guru.springframework.springaiintro.model.*;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;

@Service
public class OpenAIServiceImpl implements OpenAIService {

    private final ChatModel chatModel;

    @Value("classpath:templates/get-capital-prompt.ts")
    Resource getCapìtalPrompt;

    @Value("classpath:templates/get-capital-with-info-prompt.ts")
    Resource getCapìtalWithInfoPrompt;

    public OpenAIServiceImpl(ChatModel chatModel) {
        this.chatModel = chatModel;
    }
    @Override
    public String getAnswer(String question) {
        PromptTemplate promptTemplate = new PromptTemplate(question);
        Prompt prompt = promptTemplate.create();

        ChatResponse response = chatModel.call(prompt);

        return response.getResult().getOutput().getText();
    }

    @Override
    public Answer getAnswer(Question question) {
        PromptTemplate promptTemplate = new PromptTemplate(question.question());
        Prompt prompt = promptTemplate.create();

        ChatResponse response = chatModel.call(prompt);

        return new Answer(response.getResult().getOutput().getText());
    }

    @Override
    public CapitalResponse getCapital(CapitalRequest capitalRequest) {
        BeanOutputConverter<CapitalResponse> converter = new BeanOutputConverter<>(CapitalResponse.class);
        String format = converter.getFormat();
        PromptTemplate promptTemplate = new PromptTemplate(getCapìtalPrompt);
        Prompt prompt = promptTemplate.create(Map.of("country", capitalRequest.country(), "format", format));

        ChatResponse response = chatModel.call(prompt);
        return converter.convert(Objects.requireNonNull(response.getResult().getOutput().getText()));

    }

    @Override
    public CapitalWithInfoResponse getCapitalWithInfo(CapitalRequest capitalRequest) {
        BeanOutputConverter<CapitalWithInfoResponse> converter = new BeanOutputConverter<>(CapitalWithInfoResponse.class);
        String format = converter.getFormat();
        OpenAiChatOptions openAiChatOptions = new OpenAiChatOptions().builder()
                .model("gpt-4.1-mini")
                .temperature(0.7)
                .build();
        PromptTemplate promptTemplate = new PromptTemplate(getCapìtalWithInfoPrompt);
        Prompt prompt = new Prompt(promptTemplate.createMessage(Map.of("country", capitalRequest.country(), "format", format)), openAiChatOptions);

        ChatResponse response = chatModel.call(prompt);

        return converter.convert(Objects.requireNonNull(response.getResult().getOutput().getText()));

    }


}
