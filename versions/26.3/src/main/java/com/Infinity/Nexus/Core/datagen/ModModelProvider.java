package com.Infinity.Nexus.Core.datagen;


import com.Infinity.Nexus.Core.InfinityNexusCore;
import com.Infinity.Nexus.Core.block.entity.ModBlocks;
import com.Infinity.Nexus.Core.items.ModItems;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.data.PackOutput;

public class ModModelProvider extends ModelProvider {

    public ModModelProvider(PackOutput output) {
        super(output, InfinityNexusCore.MOD_ID);
    }

    @Override
    protected void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
         itemModels.generateFlatItem(ModItems.REDSTONE_COMPONENT.get(), ModelTemplates.FLAT_ITEM);
         itemModels.generateFlatItem(ModItems.BASIC_COMPONENT.get(), ModelTemplates.FLAT_ITEM);
         itemModels.generateFlatItem(ModItems.REINFORCED_COMPONENT.get(), ModelTemplates.FLAT_ITEM);
         itemModels.generateFlatItem(ModItems.LOGIC_COMPONENT.get(), ModelTemplates.FLAT_ITEM);
         itemModels.generateFlatItem(ModItems.ADVANCED_COMPONENT.get(), ModelTemplates.FLAT_ITEM);
         itemModels.generateFlatItem(ModItems.REFINED_COMPONENT.get(), ModelTemplates.FLAT_ITEM);
         itemModels.generateFlatItem(ModItems.INTEGRAL_COMPONENT.get(), ModelTemplates.FLAT_ITEM);
         itemModels.generateFlatItem(ModItems.INFINITY_COMPONENT.get(), ModelTemplates.FLAT_ITEM);
         itemModels.generateFlatItem(ModItems.ANCESTRAL_COMPONENT.get(), ModelTemplates.FLAT_ITEM);
         itemModels.generateFlatItem(ModItems.LINKING_TOOL.get(), ModelTemplates.FLAT_ITEM);
         itemModels.generateFlatItem(ModItems.SPEED_UPGRADE.get(), ModelTemplates.FLAT_ITEM);
         itemModels.generateFlatItem(ModItems.STRENGTH_UPGRADE.get(), ModelTemplates.FLAT_ITEM);
         itemModels.generateFlatItem(ModItems.MUFFLER_UPGRADE.get(), ModelTemplates.FLAT_ITEM);
         itemModels.generateFlatItem(ModItems.PUSHER_UPGRADE.get(), ModelTemplates.FLAT_ITEM);

         itemModels.generateFlatItem(ModItems.GUIDE_ME.get(), ModelTemplates.FLAT_ITEM);


        //blockModels.createTrivialCube(ModBlocks.FAKE_STONE.get());
        //blockModels.createTrivialCube(ModBlocks.FAKE_DIRT.get());
        //blockModels.createTrivialCube(ModBlocks.FAKE_GRASS_BLOCK.get());
    }
}
