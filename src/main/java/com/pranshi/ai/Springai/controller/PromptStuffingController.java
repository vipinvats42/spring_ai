package com.pranshi.ai.Springai.controller;


import com.openai.models.ChatModel;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class PromptStuffingController {

    String promptTemplate = """
            A customer named {customerName} sent the following message:
            "{customerMessage}"
            write a polite and helpful email response addressing the issue.
            Maintain a professional tone and provide reassurance.
            
            Respond as if you're writing the email body only. Don't include subject,
            signature
            
            """;

    private final ChatClient chatClient;

    public PromptStuffingController(ChatClient chatClient){
        this.chatClient =chatClient;
    }


    @Value("classpath:promptTemplate\\systemPromptTemplate.st")
    Resource systemPromptTemplate;

    @GetMapping("/prompt-stuffing")
    public String promptStuffing(@RequestParam String message) {
        return chatClient
                .prompt()
                .options(OpenAiChatOptions.builder().model(ChatModel.GPT_5_MINI.asString()).temperature(0.7))
                .system(systemPromptTemplate)
                .user(message)
                .call().content();
    }
}
