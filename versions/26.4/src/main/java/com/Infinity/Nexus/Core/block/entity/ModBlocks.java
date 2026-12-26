package com.Infinity.Nexus.Core.block.entity;

import com.Infinity.Nexus.Core.InfinityNexusCore;
import com.Infinity.Nexus.Core.items.ModItems;
import com.Infinity.Nexus.Core.utils.GetResourceLocation;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(InfinityNexusCore.MOD_ID);

    public static final DeferredBlock<Block> FAKE_STONE = BLOCKS.register("fake_stone", registryName -> new Block(BlockBehaviour.Properties.of()
        .setId(ResourceKey.create(Registries.BLOCK, registryName))
        .strength(2.0f, 6.0f)
        .sound(BlockSoundSets.STONE)
        .mapColor(MapColor.STONE)
    ));

    public static final DeferredBlock<Block> FAKE_GRASS_BLOCK = BLOCKS.register("fake_grass_block", registryName -> new Block(BlockBehaviour.Properties.of()
        .setId(ResourceKey.create(Registries.BLOCK, registryName))
        .strength(2.0f, 6.0f)
        .sound(BlockSoundSets.ROOTED_DIRT)
        .mapColor(MapColor.GRASS)
    ));

    public static final DeferredBlock<Block> FAKE_DIRT = BLOCKS.register("fake_dirt", registryName -> new Block(BlockBehaviour.Properties.of()
        .setId(ResourceKey.create(Registries.BLOCK, registryName))
        .strength(2.0f, 6.0f)
        .sound(BlockSoundSets.ROOTED_DIRT)
        .mapColor(MapColor.DIRT)
    ));

    static {
        registerBlockItem("fake_stone", FAKE_STONE);
        registerBlockItem("fake_grass_block", FAKE_GRASS_BLOCK);
        registerBlockItem("fake_dirt", FAKE_DIRT);
    }

    private static <T extends Block> void registerBlockItem(String name, DeferredBlock<T> block) {
        ModItems.ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, GetResourceLocation.withNamespaceAndPath( InfinityNexusCore.MOD_ID, name)))));
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}
