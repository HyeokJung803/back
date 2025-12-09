package com.korit.perfume.entity;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class PerfumeRecipe {
    private Integer recipeId;
    private Integer userId;
    private String title;
    private String recipeJson; // AI가 생성한 전체 레시피 JSON (String 형태)
    private LocalDateTime createDt;
    private LocalDateTime updateDt;
}