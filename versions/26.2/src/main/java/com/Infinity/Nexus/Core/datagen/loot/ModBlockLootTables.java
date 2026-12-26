package com.Infinity.Nexus.Core.datagen.loot;

import com.Infinity.Nexus.Core.block.entity.ModBlocks;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;

import java.util.Set;
import java.util.stream.Stream;

public class ModBlockLootTables extends BlockLootSubProvider {
    public ModBlockLootTables(HolderLookup.Provider provider) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), provider);
    }

    @Override
    protected void generate() {
        this.dropSelf(ModBlocks.FAKE_DIRT.get());
        this.dropSelf(ModBlocks.FAKE_GRASS_BLOCK.get());
        this.dropSelf(ModBlocks.FAKE_STONE.get());
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        Stream<Block> additions = ModBlocks.BLOCKS.getEntries().stream().map(Holder::value);
        return additions::iterator;
        /*

        return BuiltInRegistries.BLOCK.stream()
                .filter(block -> Optional.of(BuiltInRegistries.BLOCK.getKey(block))
                        .filter(key -> key.getNamespace().equals(SimpleGrinder.MODID))
                        .isPresent())
                .collect(Collectors.toSet());
        */
    }
}
