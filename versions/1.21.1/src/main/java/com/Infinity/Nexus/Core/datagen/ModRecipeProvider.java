package com.Infinity.Nexus.Core.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.neoforged.neoforge.common.conditions.IConditionBuilder;

import java.util.concurrent.CompletableFuture;

public class ModRecipeProvider extends RecipeProvider implements IConditionBuilder {
    public ModRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void buildRecipes(RecipeOutput recipeOutput) {
        //ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.FAKE_GRASS_BLOCK.get())
        //        .pattern("B")
        //        .define('B', Items.GRASS_BLOCK)
        //        .unlockedBy("has_bismuth", has(Items.GRASS_BLOCK)).save(recipeOutput);
//
        //oreBlasting(recipeOutput, BISMUTH_SMELTABLES, RecipeCategory.MISC, ModItems.BISMUTH.get(), 0.25f, 100, "bismuth");
    }

}