// Replace.java
package com.Infinity.Nexus.Core.commands.cp;

import com.Infinity.Nexus.Core.InfinityNexusCore;
import com.Infinity.Nexus.Core.commands.CopyPaste;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.blocks.BlockStateArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashMap;
import java.util.Map;

public class Replace {
    public static int replace(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = context.getSource().getPlayer();
        if (player == null) return 0;

        String playerName = player.getName().getString();
        BlockPos pos1 = CopyPaste.playerPos1.get(playerName);
        BlockPos pos2 = CopyPaste.playerPos2.get(playerName);

        if (pos1 == null || pos2 == null) {
            player.sendSystemMessage(Component.literal(InfinityNexusCore.PREFIX + "§cError: You need to set both pos1 and pos2 first!"));
            return 0;
        }

        try {
            BlockState fromBlock = BlockStateArgument.getBlock(context, "from").getState();
            BlockState toBlock = BlockStateArgument.getBlock(context, "to").getState();
            ServerLevel world = context.getSource().getLevel();

            // Obter o parâmetro skipFrom (opcional, padrão false)
            boolean skipFrom = false;
            try {
                skipFrom = BoolArgumentType.getBool(context, "skipFrom");
            } catch (IllegalArgumentException e) {
                // Parâmetro não fornecido, usar valor padrão false
            }

            int minX = Math.min(pos1.getX(), pos2.getX());
            int minY = Math.min(pos1.getY(), pos2.getY());
            int minZ = Math.min(pos1.getZ(), pos2.getZ());
            int maxX = Math.max(pos1.getX(), pos2.getX());
            int maxY = Math.max(pos1.getY(), pos2.getY());
            int maxZ = Math.max(pos1.getZ(), pos2.getZ());

            int blocksReplaced = 0;
            Map<BlockPos, BlockState> replacedBlocks = new HashMap<>();
            Map<BlockPos, CompoundTag> replacedBlockEntities = new HashMap<>();

            for (int x = minX; x <= maxX; x++) {
                for (int y = minY; y <= maxY; y++) {
                    for (int z = minZ; z <= maxZ; z++) {
                        BlockPos pos = new BlockPos(x, y, z);
                        BlockState current = world.getBlockState(pos);

                        // Lógica modificada para skipFrom
                        boolean shouldReplace;
                        if (skipFrom) {
                            // Se skipFrom for true, substitui qualquer bloco DIFERENTE de from
                            shouldReplace = !current.equals(fromBlock);
                        } else {
                            // Se skipFrom for false, substitui apenas blocos IGUAIS a from (comportamento original)
                            shouldReplace = current.equals(fromBlock);
                        }

                        if (shouldReplace) {
                            replacedBlocks.put(pos, current);

                            BlockEntity blockEntity = world.getBlockEntity(pos);
                            if (blockEntity != null) {
                                CompoundTag tag = blockEntity.saveWithFullMetadata(world.registryAccess());
                                replacedBlockEntities.put(pos, tag);
                            }

                            world.setBlock(pos, toBlock, 3);
                            blocksReplaced++;
                        }
                    }
                }
            }

            // Add to history for undo
            if (!replacedBlocks.isEmpty()) {
                CopyPaste.playerHistory.computeIfAbsent(playerName, k -> new java.util.ArrayDeque<>())
                        .push(new PasteHistory(replacedBlocks, replacedBlockEntities));
            }

            String operationType = skipFrom ? "Replaced all except " : "Replaced ";
            player.sendSystemMessage(Component.literal(InfinityNexusCore.PREFIX + "§a" + operationType + "§e" + blocksReplaced + " §ablocks" +
                    (skipFrom ? " (skipping " : " (matching ") + fromBlock.getBlock().getName().getString() +
                    "§a) with §e" + toBlock.getBlock().getName().getString()));
            return 1;
        } catch (Exception e) {
            player.sendSystemMessage(Component.literal(InfinityNexusCore.PREFIX + "§cError: Invalid block specified!"));
            return 0;
        }
    }
}