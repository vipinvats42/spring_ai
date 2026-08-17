package com.pranshi.ai.Springai.controller;



import org.springframework.ai.chat.client.ChatClient;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;



import static org.springframework.ai.chat.memory.ChatMemory.CONVERSATION_ID;

@RestController
@RequestMapping("/api/rag")
public class RAGController {
    private final ChatClient chatClient;
    private final VectorStore vectorStore;
    private final ChatClient webSearchchatClient;

    @Value("classpath:\\promptTemplate\\systemPromptRandomDataTemplate.st")
    Resource hrSystemTemplate;

    @Value("classpath:\\promptTemplate\\systemPromptTemplate.st")
    Resource promptTemplate;

    public  RAGController(@Qualifier("ChatMemoryChatClient") ChatClient chatClient,
                          @Qualifier("webSearchRAGChatClient") ChatClient webSearchchatClient ,
                          VectorStore vectorStore){
        this.chatClient=chatClient;
        this.vectorStore=vectorStore;
        this.webSearchchatClient=webSearchchatClient;
    }

    @GetMapping("random/chat")
    public ResponseEntity<String>  randomChat(@RequestHeader("username") String username
    , @RequestParam("message") String message){

//      SearchRequest searchRequest=  SearchRequest.builder().query(message).topK(3).similarityThreshold(0.5).build();
//
//     List<Document> similarDoc= vectorStore.similaritySearch(searchRequest);
//     String similarContext=similarDoc.stream()
//             .map(Document::getText)
//             .collect(Collectors.joining(System.lineSeparator()));

     String answer=chatClient.prompt()
             /*.system(
             promptSystemSpec -> promptSystemSpec.text(promptTemplate)
                     .param("documents",similarContext))*/
             .advisors(a -> a.param(CONVERSATION_ID,username))
             .user(message)
             .call().content();


     return  ResponseEntity.ok(answer);
    }



    @GetMapping("document/chat")
    public ResponseEntity<String>  documentChat(@RequestHeader("username") String username
            , @RequestParam("message") String message){

       /* SearchRequest searchRequest=  SearchRequest.builder().query(message).topK(3).similarityThreshold(0.5).build();

        List<Document> similarDoc= vectorStore.similaritySearch(searchRequest);
        String similarContext=similarDoc.stream()
                .map(Document::getText)
                .collect(Collectors.joining(System.lineSeparator()));*/

        /*
        we are commenting this code because there is an replacement of above code is from RetrievalAugmentAdvisor;
         */

        String answer=chatClient.prompt()
                // No need to this this system is taking care for that.
                /*.system(
                        promptSystemSpec -> promptSystemSpec.text(hrSystemTemplate)
                                .param("documents",similarContext))*/
                .advisors(a -> a.param(CONVERSATION_ID,username))
                .user(message)
                .call().content();


        return  ResponseEntity.ok(answer);
    }

    @GetMapping("/web-search/chat")
    public ResponseEntity<String> webSearchChat(@RequestHeader("username")
                                                String username, @RequestParam("message") String message) {
        String answer =webSearchchatClient.prompt()
                .advisors(a -> a.param(CONVERSATION_ID, username))
                .user(message)
                .call().content();
        return ResponseEntity.ok(answer);
    }
}
