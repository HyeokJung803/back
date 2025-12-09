package com.korit.perfume.controller;

import com.korit.perfume.dto.ApiRespDto;
import com.korit.perfume.dto.recipe.SaveRecipeReqDto;
import com.korit.perfume.entity.PerfumeRecipe;
import com.korit.perfume.security.model.PrincipalUser;
import com.korit.perfume.service.RecipeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/recipe")
public class RecipeController {

    @Autowired
    private RecipeService recipeService;

    /**
     * AI가 생성한 레시피를 DB에 저장합니다. (로그인 필요)
     * POST /api/v1/recipe/save
     */
    @PostMapping("/save")
    public ResponseEntity<ApiRespDto<?>> saveRecipe(
            @RequestBody SaveRecipeReqDto reqDto,
            @AuthenticationPrincipal PrincipalUser principalUser) {

        if (principalUser == null) {
            return ResponseEntity.status(401).body(ApiRespDto.failed("인증 정보가 없습니다."));
        }

        ApiRespDto<?> response = recipeService.saveRecipe(reqDto, principalUser);
        return ResponseEntity.ok(response);
    }

    /**
     * 로그인된 사용자의 레시피 목록을 조회합니다. (마이페이지)
     * GET /api/v1/recipe/me
     */
    @GetMapping("/me")
    public ResponseEntity<ApiRespDto<List<PerfumeRecipe>>> getMyRecipes(
            @AuthenticationPrincipal PrincipalUser principalUser) {

        if (principalUser == null) {
            return ResponseEntity.status(401).body(ApiRespDto.failed("인증 정보가 없습니다."));
        }

        ApiRespDto<List<PerfumeRecipe>> response = recipeService.getMyRecipes(principalUser);
        return ResponseEntity.ok(response);
    }

    /**
     * 레시피를 삭제합니다. (로그인 필요, 소유자만 가능)
     * DELETE /api/v1/recipe/{recipeId}
     */
    @DeleteMapping("/{recipeId}")
    public ResponseEntity<ApiRespDto<?>> deleteRecipe(
            @PathVariable Integer recipeId,
            @AuthenticationPrincipal PrincipalUser principalUser) {

        if (principalUser == null) {
            return ResponseEntity.status(401).body(ApiRespDto.failed("인증 정보가 없습니다."));
        }

        ApiRespDto<?> response = recipeService.deleteRecipe(recipeId, principalUser);
        return ResponseEntity.ok(response);
    }
}