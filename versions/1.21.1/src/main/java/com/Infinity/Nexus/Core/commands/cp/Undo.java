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
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Deque;
import java.util.Map;

public class Undo {
    public static int undo(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = context.getSource().getPlayer();
        if (player == null) return 0;

        String playerName = player.getName().getString();
        Deque<PasteHistory> history = CopyPaste.playerHistory.get(playerName);

        if (history == null || history.isEmpty()) {
            player.sendSystemMessage(Component.literal(InfinityNexusCore.PREFIX + "§cNothing to undo!"));
            return 0;
        }

        ServerLevel world = context.getSource().getLevel();
        PasteHistory lastPaste = history.pop();

        for (Map.Entry<BlockPos, BlockState> entry : lastPaste.replacedBlocks.entrySet()) {
            BlockPos pos = entry.getKey();
            if (pos.getY() >= world.getMinBuildHeight() && pos.getY() < world.getMaxBuildHeight()) {
                world.setBlock(pos, entry.getValue(), 3);

                CompoundTag blockEntityTag = lastPaste.replacedBlockEntities.get(pos);
                if (blockEntityTag != null) {
                    BlockEntity blockEntity = world.getBlockEntity(pos);
                    if (blockEntity != null) {
                        blockEntity.loadCustomOnly(blockEntityTag, world.registryAccess());
                        blockEntity.setChanged();
                    }
                }
            }
        }

        player.sendSystemMessage(Component.literal(InfinityNexusCore.PREFIX + "§aUndo successful! Restored §e" + lastPaste.replacedBlocks.size() + " §ablocks"));
        return 1;
    }
}
