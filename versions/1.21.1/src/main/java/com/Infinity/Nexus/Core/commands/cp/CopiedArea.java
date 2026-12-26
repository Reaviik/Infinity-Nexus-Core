package com.Infinity.Nexus.Core.commands.cp;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashMap;
import java.util.Map;

public class CopiedArea {
    public String name;
    public BlockPos pos1;
    public BlockPos pos2;
    public BlockPos playerRelativePos;
    public Map<BlockPos, BlockState> blocks = new HashMap<>(); // Stores relative positions
    public Map<BlockPos, CompoundTag> blockEntities = new HashMap<>(); // Stores relative positions
    public int rotation = 0;
    public boolean includeAir;
    public boolean includeBE;
    public boolean includeWater;
    public boolean isSchematic;

    public CopiedArea(String name, BlockPos pos1, BlockPos pos2, BlockPos playerRelativePos,
                      Map<BlockPos, BlockState> blocks,
                      Map<BlockPos, CompoundTag> blockEntities,
                      boolean includeAir, boolean includeBE, boolean includeWater,
                      boolean isSchematic) {
        this.name = name;
        this.pos1 = pos1;
        this.pos2 = pos2;
        this.playerRelativePos = playerRelativePos;
        this.blocks.putAll(blocks);
        this.blockEntities.putAll(blockEntities);
        this.includeAir = includeAir;
        this.includeBE = includeBE;
        this.includeWater = includeWater;
        this.isSchematic = isSchematic;
    }
}