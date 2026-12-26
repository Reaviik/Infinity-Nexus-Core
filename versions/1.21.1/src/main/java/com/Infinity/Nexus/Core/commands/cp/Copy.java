package com.Infinity.Nexus.Core.commands.cp;

import com.Infinity.Nexus.Core.InfinityNexusCore;
import com.Infinity.Nexus.Core.commands.CopyPaste;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashMap;
import java.util.Map;

public class Copy {
    public static int copy(CommandContext<CommandSourceStack> context, boolean includeAir, boolean includeBE, boolean includeFluids) {
        ServerPlayer player = context.getSource().getPlayer();
        if (player == null) return 0;

        String playerName = player.getName().getString();
        BlockPos pos1 = CopyPaste.playerPos1.get(playerName);
        BlockPos pos2 = CopyPaste.playerPos2.get(playerName);

        if (pos1 == null || pos2 == null) {
            player.sendSystemMessage(Component.literal(InfinityNexusCore.PREFIX + "§cError: You need to set both pos1 and pos2 first!"));
            return 0;
        }

        ServerLevel world = context.getSource().getLevel();
        BlockPos playerPos = player.blockPosition();

        int minX = Math.min(pos1.getX(), pos2.getX());
        int minY = Math.min(pos1.getY(), pos2.getY());
        int minZ = Math.min(pos1.getZ(), pos2.getZ());
        int maxX = Math.max(pos1.getX(), pos2.getX());
        int maxY = Math.max(pos1.getY(), pos2.getY());
        int maxZ = Math.max(pos1.getZ(), pos2.getZ());


        BlockPos min = new BlockPos(minX, minY, minZ);
        BlockPos playerRelativePos = playerPos.subtract(min);
        Map<BlockPos, BlockState> blocks = new HashMap<>();
        Map<BlockPos, CompoundTag> blockEntitie = new HashMap<>();
        int airBlocks = 0;
        int blockEntities = 0;
        int fluidBlocks = 0;

        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    BlockState state = world.getBlockState(pos);

                    if (state.isAir()) airBlocks++;
                    if (state.hasBlockEntity()) blockEntities++;
                    if ((state.getBlock() instanceof LiquidBlock || state.getFluidState().isSource())) fluidBlocks++;

                    //BlockPos min = new BlockPos(minX, minY, minZ);
                    BlockPos relativePos = new BlockPos(x - min.getX(), y - min.getY(), z - min.getZ());
                    blocks.put(relativePos, state);

                    BlockEntity blockEntity = world.getBlockEntity(pos);
                    if (blockEntity != null) {
                        CompoundTag tag = blockEntity.saveWithFullMetadata(world.registryAccess());
                        blockEntitie.put(relativePos, tag);
                    }
                }
            }
        }

        CopyPaste.playerSessions.put(playerName, new CopiedArea(
                playerName, pos1, pos2, playerRelativePos,
                blocks, blockEntitie, includeAir, includeBE, includeFluids, false
        ));

        player.sendSystemMessage(Component.literal(InfinityNexusCore.PREFIX + "§aArea copied successfully with §e" +
                blocks.size() + " §ablocks: §f"+ airBlocks + " §aAir, §b" + fluidBlocks + " §aFluids, §5" + blockEntities + " §aBlockEntities"));
        return 1;
    }
}
