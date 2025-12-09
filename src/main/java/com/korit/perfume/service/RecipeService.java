package com.korit.perfume.service;

import com.korit.perfume.dto.ApiRespDto;
import com.korit.perfume.dto.recipe.SaveRecipeReqDto;
import com.korit.perfume.entity.PerfumeRecipe;
import com.korit.perfume.mapper.RecipeMapper;
import com.korit.perfume.security.model.PrincipalUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RecipeService {

    @Autowired
    private RecipeMapper recipeMapper;

    @Transactional(rollbackFor = Exception.class)
    public ApiRespDto<?> saveRecipe(SaveRecipeReqDto reqDto, PrincipalUser principalUser) {
        if (principalUser == null) {
            return ApiRespDto.failed("로그인이 필요합니다.");
        }

        PerfumeRecipe recipe = reqDto.toEntity(principalUser.getUserId());
        int result = recipeMapper.saveRecipe(recipe);

        return result > 0 ? ApiRespDto.success("레시피 저장이 완료되었습니다.") : ApiRespDto.failed("레시피 저장에 실패했습니다.");
    }

    public ApiRespDto<List<PerfumeRecipe>> getMyRecipes(PrincipalUser principalUser) {
        if (principalUser == null) {
            return ApiRespDto.failed("로그인이 필요합니다.");
        }

        List<PerfumeRecipe> recipes = recipeMapper.getRecipesByUserId(principalUser.getUserId());
        return ApiRespDto.success(recipes);
    }

    @Transactional(rollbackFor = Exception.class)
    public ApiRespDto<?> deleteRecipe(Integer recipeId, PrincipalUser principalUser) {
        if (principalUser == null) {
            return ApiRespDto.failed("로그인이 필요합니다.");
        }

        int result = recipeMapper.deleteRecipe(recipeId, principalUser.getUserId());

        if (result > 0) {
            return ApiRespDto.success("레시피가 삭제되었습니다.");
        } else {
            return ApiRespDto.failed("레시피 삭제에 실패했습니다. (소유자 불일치 또는 레시피 없음)");
        }
    }
}