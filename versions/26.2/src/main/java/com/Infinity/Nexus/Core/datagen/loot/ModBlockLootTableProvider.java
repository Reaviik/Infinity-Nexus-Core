package com.Infinity.Nexus.Core.datagen.loot;

import com.Infinity.Nexus.Core.block.entity.ModBlocks;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;

import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;

public class ModBlockLootTableProvider extends BlockLootSubProvider {
    public ModBlockLootTableProvider(HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
    }

    protected void generate() {
        this.dropSelf((Block)ModBlocks.FAKE_DIRT.get());
        this.dropSelf((Block)ModBlocks.FAKE_GRASS_BLOCK.get());
        this.dropSelf((Block)ModBlocks.FAKE_STONE.get());
    }

    protected Iterable<Block> getKnownBlocks() {
        Stream var10000 = ModBlocks.BLOCKS.getEntries().stream().map(Holder::value);
        Objects.requireNonNull(var10000);
        return var10000::iterator;
    }
}
