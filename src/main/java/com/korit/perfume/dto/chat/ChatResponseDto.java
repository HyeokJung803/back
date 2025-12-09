package com.korit.perfume.dto.chat;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ChatResponseDto {
    private String reply;           // 챗봇 대화 (설명만)
    private RecipeDto recipe;       // 레시피 정보 (별도)
    private boolean success;
    private String error;

    @Data
    @Builder
    public static class RecipeDto {
        private String name;
        private String description;
        private NoteDto top;
        private NoteDto middle;
        private NoteDto base;
        private String estimatedCost;
    }

    @Data
    @Builder
    public static class NoteDto {
        private String name;
        private int percent;
        private String[] notes;
    }
}