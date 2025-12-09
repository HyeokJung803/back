package com.korit.perfume.dto.chat;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChatMessageDto {
    private String role;    // "user" 또는 "model"
    private String content; // 메시지 내용
}