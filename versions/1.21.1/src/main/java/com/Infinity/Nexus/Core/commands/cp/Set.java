// Set.java
package com.Infinity.Nexus.Core.commands.cp;

import com.Infinity.Nexus.Core.InfinityNexusCore;
import com.Infinity.Nexus.Core.commands.CopyPaste;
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

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;

public class Set {
    public static int set(CommandContext<CommandSourceStack> context) {
       return set(context, true);
    }
    public static int set(CommandContext<CommandSourceStack> context, boolean save) {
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
            BlockState blockState = BlockStateArgument.getBlock(context, "block").getState();
            ServerLevel world = context.getSource().getLevel();

            int minX = Math.min(pos1.getX(), pos2.getX());
            int minY = Math.min(pos1.getY(), pos2.getY());
            int minZ = Math.min(pos1.getZ(), pos2.getZ());
            int maxX = Math.max(pos1.getX(), pos2.getX());
            int maxY = Math.max(pos1.getY(), pos2.getY());
            int maxZ = Math.max(pos1.getZ(), pos2.getZ());

            int totalBlocks = (maxX - minX + 1) * (maxY - minY + 1) * (maxZ - minZ + 1);

            if (totalBlocks <= 100) {
                // Processamento imediato para pequenas quantidades
                return processSetImmediately(player, playerName, world, minX, maxX, minY, maxY, minZ, maxZ, blockState, save);
            } else {
                // Processamento por ticks para grandes quantidades
                return scheduleSetIncremental(player, playerName, world, minX, maxX, minY, maxY, minZ, maxZ, blockState, totalBlocks, save);
            }
        } catch (Exception e) {
            player.sendSystemMessage(Component.literal(InfinityNexusCore.PREFIX + "§cError: Invalid block specified!"));
            return 0;
        }
    }

    private static int processSetImmediately(ServerPlayer player, String playerName, ServerLevel world,
                                             int minX, int maxX, int minY, int maxY, int minZ, int maxZ,
                                             BlockState blockState, boolean save) {
        Map<BlockPos, BlockState> replacedBlocks = new HashMap<>();
        Map<BlockPos, CompoundTag> replacedBlockEntities = new HashMap<>();
        int blocksChanged = 0;

        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    replacedBlocks.put(pos, world.getBlockState(pos));

                    BlockEntity blockEntity = world.getBlockEntity(pos);
                    if (blockEntity != null) {
                        CompoundTag tag = blockEntity.saveWithFullMetadata(world.registryAccess());
                        replacedBlockEntities.put(pos, tag);
                    }

                    world.setBlock(pos, blockState, 3);
                    blocksChanged++;
                }
            }
        }

        // Add to history for undo
        if (save){
            CopyPaste.playerHistory.computeIfAbsent(playerName, k -> new ArrayDeque<>())
                    .push(new PasteHistory(replacedBlocks, replacedBlockEntities));
            player.sendSystemMessage(Component.literal(InfinityNexusCore.PREFIX + "§aSet §e" + blocksChanged + " §ablocks. §e hideout save"));
        }

        player.sendSystemMessage(Component.literal(InfinityNexusCore.PREFIX + "§aSet §e" + blocksChanged + " §ablocks to §e" + blockState.getBlock().getName().getString()));
        return 1;
    }

    private static int scheduleSetIncremental(ServerPlayer player, String playerName, ServerLevel world,
                                              int minX, int maxX, int minY, int maxY, int minZ, int maxZ,
                                              BlockState blockState, int totalBlocks, boolean save) {
        Map<BlockPos, BlockState> replacedBlocks = new HashMap<>();
        Map<BlockPos, CompoundTag> replacedBlockEntities = new HashMap<>();

        // Criar uma classe para armazenar o estado da operação
        SetOperationState state = new SetOperationState(
                player, playerName, world, minX, maxX, minY, maxY, minZ, maxZ, blockState,
                replacedBlocks, replacedBlockEntities, totalBlocks, save
        );


        // Iniciar processamento incremental
        processNextBatch(state, 0, save);

        return 1;
    }

    private static void processNextBatch(SetOperationState state, int processedCount, boolean save) {
        int batchSize = 100;
        int currentCount = 0;

        // Calcular posições iniciais baseadas no número já processado
        int totalX = state.maxX - state.minX + 1;
        int totalY = state.maxY - state.minY + 1;
        int totalZ = state.maxZ - state.minZ + 1;

        // Calcular índices iniciais
        int processed3D = processedCount;
        int startX = state.minX + (processed3D / (totalY * totalZ));
        int remainder = processed3D % (totalY * totalZ);
        int startY = state.minY + (remainder / totalZ);
        int startZ = state.minZ + (remainder % totalZ);

        // Processar o próximo lote
        for (int x = startX; x <= state.maxX && currentCount < batchSize; x++) {
            for (int y = (x == startX ? startY : state.minY); y <= state.maxY && currentCount < batchSize; y++) {
                for (int z = (x == startX && y == startY ? startZ : state.minZ); z <= state.maxZ && currentCount < batchSize; z++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    state.replacedBlocks.put(pos, state.world.getBlockState(pos));

                    BlockEntity blockEntity = state.world.getBlockEntity(pos);
                    if (blockEntity != null) {
                        CompoundTag tag = blockEntity.saveWithFullMetadata(state.world.registryAccess());
                        state.replacedBlockEntities.put(pos, tag);
                    }

                    state.world.setBlock(pos, state.blockState, 3);
                    currentCount++;
                    processedCount++;
                }
            }
        }

        // Verificar se terminou
        if (processedCount >= state.totalBlocks) {
            // Operação concluída

            if (save){
                CopyPaste.playerHistory.computeIfAbsent(state.playerName, k -> new java.util.ArrayDeque<>())
                        .push(new PasteHistory(state.replacedBlocks, state.replacedBlockEntities));
                state.player.sendSystemMessage(Component.literal(InfinityNexusCore.PREFIX + "§aSet §e" + processedCount + " §ablocks. §e hideout save. In progress!"));
            }

            state.player.sendSystemMessage(Component.literal(InfinityNexusCore.PREFIX + "§aSet §e" + processedCount + " §ablocks to §e" + state.blockState.getBlock().getName().getString()));
        } else {
            // Agendar próximo lote para o próximo tick
            int finalProcessedCount = processedCount;
            state.world.getServer().execute(() -> processNextBatch(state, finalProcessedCount, save));
        }
    }

    // Classe para armazenar o estado da operação
    private static class SetOperationState {
        final ServerPlayer player;
        final String playerName;
        final ServerLevel world;
        final int minX, maxX, minY, maxY, minZ, maxZ;
        final BlockState blockState;
        final Map<BlockPos, BlockState> replacedBlocks;
        final Map<BlockPos, CompoundTag> replacedBlockEntities;
        final int totalBlocks;
        final boolean save;

        SetOperationState(ServerPlayer player, String playerName, ServerLevel world,
                          int minX, int maxX, int minY, int maxY, int minZ, int maxZ,
                          BlockState blockState,
                          Map<BlockPos, BlockState> replacedBlocks,
                          Map<BlockPos, CompoundTag> replacedBlockEntities,
                          int totalBlocks, boolean save) {
            this.player = player;
            this.playerName = playerName;
            this.world = world;
            this.minX = minX;
            this.maxX = maxX;
            this.minY = minY;
            this.maxY = maxY;
            this.minZ = minZ;
            this.maxZ = maxZ;
            this.blockState = blockState;
            this.replacedBlocks = replacedBlocks;
            this.replacedBlockEntities = replacedBlockEntities;
            this.totalBlocks = totalBlocks;
            this.save = save;
        }
    }
}