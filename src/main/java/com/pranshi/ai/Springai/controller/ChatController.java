package com.pranshi.ai.Springai.controller;

import com.pranshi.ai.Springai.advisors.TokenUsageAuditAdvisor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;

@RestController
@RequestMapping("/api")
public class ChatController {

    private final ChatClient chatClient;

    public ChatController(ChatClient chatClient) {
      this.chatClient = chatClient;

    }

    @GetMapping("/chat")
    public String chat(@RequestParam("message") String message) {

        return chatClient
                .prompt()
                // not recommended to add advisor to every request its basically common for all api
                // so mentioned in a config file
               // .advisors(new TokenUsageAuditAdvisor())

              //  .user(message)
                .call().content();
        // return "Hello " + message;

    }

}
