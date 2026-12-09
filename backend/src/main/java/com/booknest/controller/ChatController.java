package com.booknest.controller;

import com.booknest.dto.request.ChatRequest;
import com.booknest.dto.response.ChatResponse;
import com.booknest.security.CustomUserDetails;
import com.booknest.service.ChatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @PostMapping("/api/chat")
    public ChatResponse chat(@AuthenticationPrincipal CustomUserDetails principal,
                              @Valid @RequestBody ChatRequest request) {
        return chatService.chat(principal.getId(), request.getMessage());
    }
}
