package com.Infinity.Nexus.Core.datagen;


import com.Infinity.Nexus.Core.InfinityNexusCore;
import com.Infinity.Nexus.Core.items.ModItems;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class ModItemModelProvider extends ItemModelProvider {
    public ModItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, InfinityNexusCore.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        basicItem(ModItems.REDSTONE_COMPONENT.get());
        basicItem(ModItems.BASIC_COMPONENT.get());
        basicItem(ModItems.REINFORCED_COMPONENT.get());
        basicItem(ModItems.LOGIC_COMPONENT.get());
        basicItem(ModItems.ADVANCED_COMPONENT.get());
        basicItem(ModItems.REFINED_COMPONENT.get());
        basicItem(ModItems.INTEGRAL_COMPONENT.get());
        basicItem(ModItems.INFINITY_COMPONENT.get());
        basicItem(ModItems.ANCESTRAL_COMPONENT.get());

        basicItem(ModItems.LINKING_TOOL.get());

        basicItem(ModItems.SPEED_UPGRADE.get());
        basicItem(ModItems.STRENGTH_UPGRADE.get());
        basicItem(ModItems.MUFFLER_UPGRADE.get());
        basicItem(ModItems.PUSHER_UPGRADE.get());

    }
}
