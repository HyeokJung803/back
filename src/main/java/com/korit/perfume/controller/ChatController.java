package com.korit.perfume.controller;

import com.korit.perfume.dto.chat.ChatRequestDto;
import com.korit.perfume.dto.chat.ChatResponseDto;
import com.korit.perfume.service.GeminiChatService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
// 클래스 레벨에서 /api/v1/chat 경로와 함께
// 프론트엔드가 요청하는 "/api/chat" 경로를 모두 처리하도록 설정합니다.
@RequestMapping({"/api/v1/chat", "/api/chat"})
public class ChatController {

    private final GeminiChatService geminiChatService;

    public ChatController(GeminiChatService geminiChatService) {
        this.geminiChatService = geminiChatService;
    }

    /**
     * 기존 챗봇 메시지 전송 (v1/chat/send)
     * POST /api/v1/chat/send 또는 /api/chat/send
     */
    @PostMapping("/send")
    public Mono<ResponseEntity<ChatResponseDto>> sendMessage(@RequestBody ChatRequestDto request) {
        return geminiChatService.chat(request)
                .map(this::handleChatResponse);
    }

    /**
     * 간단한 메시지 전송 (v1/chat/simple)
     * POST /api/v1/chat/simple 또는 /api/chat/simple
     */
    @PostMapping("/simple")
    public Mono<ResponseEntity<ChatResponseDto>> sendSimpleMessage(@RequestBody String message) {
        ChatRequestDto request = new ChatRequestDto();
        request.setMessage(message);
        request.setHistory(null);

        return geminiChatService.chat(request)
                .map(this::handleChatResponse);
    }

    /**
     * [주요 수정 사항] 프론트엔드의 요청 경로와 정확히 일치하는 /recommend 엔드포인트입니다.
     * 프론트엔드가 POST /api/chat/recommend로 요청하는 것을 처리합니다.
     * POST /api/v1/chat/recommend 또는 /api/chat/recommend
     */
    @PostMapping("/recommend")
    public Mono<ResponseEntity<ChatResponseDto>> recommendChat(@RequestBody ChatRequestDto request) {
        // /recommend 요청은 /send 요청과 동일한 챗봇 응답 로직을 따릅니다.
        return geminiChatService.chat(request)
                .map(this::handleChatResponse);
    }

    // 응답 처리를 위한 공통 메서드
    private ResponseEntity<ChatResponseDto> handleChatResponse(ChatResponseDto response) {
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        } else {
            // 실패 시 HTTP 400 Bad Request와 함께 에러 응답 DTO를 반환
            return ResponseEntity.badRequest().body(response);
        }
    }
}