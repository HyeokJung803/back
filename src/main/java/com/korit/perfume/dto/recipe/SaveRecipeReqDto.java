package com.korit.perfume.dto.recipe;

import com.korit.perfume.entity.PerfumeRecipe;
import lombok.Data;
import jakarta.validation.constraints.NotBlank;

@Data
public class SaveRecipeReqDto {

    @NotBlank(message = "레시피 제목은 필수입니다.")
    private String title;

    @NotBlank(message = "레시피 내용은 필수입니다.")
    private String recipeJson; // AI 응답 JSON 전체

    public PerfumeRecipe toEntity(Integer userId) {
        return PerfumeRecipe.builder()
                .userId(userId)
                .title(title)
                .recipeJson(recipeJson)
                .build();
    }
}