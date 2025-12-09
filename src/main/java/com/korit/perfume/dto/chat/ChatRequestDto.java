package com.korit.perfume.dto.chat;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChatRequestDto {
    private String message;                    // 현재 사용자 메시지
    private List<ChatMessageDto> history;      // 이전 대화 히스토리 (선택사항)
}