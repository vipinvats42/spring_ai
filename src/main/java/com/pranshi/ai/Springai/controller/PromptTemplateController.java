package com.pranshi.ai.Springai.controller;


import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class PromptTemplateController {

    String promptTemplate = """
            A customer named {customerName} sent the following message:
            "{customerMessage}"
            write a polite and helpful email response addressing the issue.
            Maintain a professional tone and provide reassurance.
            
            Respond as if you're writing the email body only. Don't include subject,
            signature
            
            """;

    private final ChatClient chatClient;

    public PromptTemplateController(ChatClient chatClient){
        this.chatClient =chatClient;
    }


    @Value("classpath:promptTemplate\\userPromptTemplate.st")
    Resource userPromptTemplate;

    @GetMapping("/email")
    public String emailResponse(@RequestParam String customerName,
            @RequestParam("customerMessage") String customerMessage) {
        return chatClient
                .prompt()
                .system("""
                        you are a professional customer service assistant which help in drafting email 
                        responses to improve the productivity of the customer support team
                        """)
                .user(promptTemplateSpec -> promptTemplateSpec.text(userPromptTemplate)
                        .param("customerName", customerName)
                        .param("customerMessage",customerMessage))
                .call().content();
    }
}
