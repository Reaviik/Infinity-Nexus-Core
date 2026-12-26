package com.Infinity.Nexus.Core.datagen.loot;

import com.Infinity.Nexus.Core.block.entity.ModBlocks;
import net.minecraft.core.Holder;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;

import java.util.Set;

public class ModBlockLootTableProvider extends BlockLootSubProvider {
    public ModBlockLootTableProvider(LootTableSubProvider.Context context) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), context);
    }
    @Override
    protected void generate() {
        this.dropSelf(ModBlocks.FAKE_DIRT.get());
        this.dropSelf(ModBlocks.FAKE_GRASS_BLOCK.get());
        this.dropSelf(ModBlocks.FAKE_STONE.get());
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return ModBlocks.BLOCKS.getEntries().stream().map(Holder::value)::iterator;
    }
}
