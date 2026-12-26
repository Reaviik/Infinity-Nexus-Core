package com.Infinity.Nexus.Core.commands.cp;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashMap;
import java.util.Map;

public class PasteHistory {
    public Map<BlockPos, BlockState> replacedBlocks = new HashMap<>();
    public Map<BlockPos, CompoundTag> replacedBlockEntities = new HashMap<>();

    public PasteHistory(Map<BlockPos, BlockState> blocks, Map<BlockPos, CompoundTag> blockEntities) {
        this.replacedBlocks.putAll(blocks);
        this.replacedBlockEntities.putAll(blockEntities);
    }
}