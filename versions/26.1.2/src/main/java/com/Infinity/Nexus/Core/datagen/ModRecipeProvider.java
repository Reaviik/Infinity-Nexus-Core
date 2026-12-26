package com.Infinity.Nexus.Core.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;

public class ModRecipeProvider extends RecipeProvider {
    public ModRecipeProvider(HolderLookup.Provider provider, RecipeOutput rOutput) {
        super(provider, rOutput);
    }

    @Override
    protected void buildRecipes() {
        //ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.REDSTONE_COMPONENT.get())
        //        .pattern("AAA")
        //        .pattern("BCB")
        //        .pattern("EDE")
        //        .define('A', ModCrystalItems.DARIUM_CRYSTAL.get())
        //        .define('B', ModItemsProgression.SOLAR_CORE.get())
        //        .define('C', ModItemsAdditions.REFINED_COMPONENT.get())
        //        .define('D', ModItemsAdditions.INFINIUM_STELLARUM_INGOT.get())
        //        .define('E', ModItemsProgression.STABLE_MATTER.get())
        //        .unlockedBy("has_redstone", inventoryTrigger(ItemPredicate.Builder.item().of(Items.REDSTONE).build()))
        //        .save(pWriter, "basic_component");
    }
}