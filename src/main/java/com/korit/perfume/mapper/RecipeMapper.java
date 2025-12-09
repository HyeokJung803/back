package com.korit.perfume.mapper;

import com.korit.perfume.entity.PerfumeRecipe;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;

@Mapper
public interface RecipeMapper {
    int saveRecipe(PerfumeRecipe recipe);

    List<PerfumeRecipe> getRecipesByUserId(Integer userId);

    Optional<PerfumeRecipe> getRecipeByRecipeId(Integer recipeId);

    int deleteRecipe(@Param("recipeId") Integer recipeId, @Param("userId") Integer userId);
}