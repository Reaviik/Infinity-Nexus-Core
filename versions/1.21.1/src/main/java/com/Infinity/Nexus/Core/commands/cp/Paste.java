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
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.TickTask;
import net.minecraft.server.MinecraftServer;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class Paste {
    private static final Map<String, PasteTask> activePastes = new HashMap<>();

    public static int paste(CommandContext<CommandSourceStack> context, boolean includeAir, boolean includeBE, boolean includeFluids) {
        ServerPlayer player = context.getSource().getPlayer();
        if (player == null) return 0;

        String playerName = player.getName().getString();

        // Verifica se já há um paste em andamento para este jogador
        if (activePastes.containsKey(playerName)) {
            player.sendSystemMessage(Component.literal(InfinityNexusCore.PREFIX + "§cError: You already have a paste in progress!"));
            return 0;
        }

        CopiedArea area = CopyPaste.playerSessions.get(playerName);
        if (area == null) {
            player.sendSystemMessage(Component.literal(InfinityNexusCore.PREFIX + "§cError: You haven't copied any area yet!"));
            return 0;
        }

        ServerLevel world = context.getSource().getLevel();
        BlockPos playerPos = player.blockPosition();
        BlockPos pasteOrigin = playerPos.subtract(area.playerRelativePos);

        // Cria uma nova tarefa de paste
        PasteTask task = new PasteTask(player, world, area, pasteOrigin, includeAir, includeBE, includeFluids);
        activePastes.put(playerName, task);

        // Agenda a primeira execução
        scheduleNextTick(player.getServer(), playerName);

        player.sendSystemMessage(Component.literal(InfinityNexusCore.PREFIX + "§aStarting paste operation..."));
        return 1;
    }

    private static void scheduleNextTick(MinecraftServer server, String playerName) {
        server.tell(new TickTask(server.getTickCount() + 5, () -> {
            PasteTask task = activePastes.get(playerName);
            if (task != null) {
                if (!task.processNextBlock()) {
                    // Paste concluído
                    activePastes.remove(playerName);
                    task.sendCompletionMessage();
                } else {
                    // Agenda o próximo bloco para o próximo tick
                    scheduleNextTick(server, playerName);
                }
            }
        }));
    }

    private static class PasteTask {
        private final ServerPlayer player;
        private final ServerLevel world;
        private final CopiedArea area;
        private final BlockPos pasteOrigin;
        private final boolean includeAir;
        private final boolean includeBE;
        private final boolean includeFluids;

        private final Iterator<Map.Entry<BlockPos, BlockState>> blockIterator;
        private final Map<BlockPos, BlockState> replacedBlocks = new HashMap<>();
        private final Map<BlockPos, CompoundTag> replacedBlockEntities = new HashMap<>();
        private int airBlocks = 0;
        private int blockEntities = 0;
        private int fluidBlocks = 0;
        private int blocksPasted = 0;

        public PasteTask(ServerPlayer player, ServerLevel world, CopiedArea area, BlockPos pasteOrigin,
                         boolean includeAir, boolean includeBE, boolean includeFluids) {
            this.player = player;
            this.world = world;
            this.area = area;
            this.pasteOrigin = pasteOrigin;
            this.includeAir = includeAir;
            this.includeBE = includeBE;
            this.includeFluids = includeFluids;
            this.blockIterator = area.blocks.entrySet().iterator();
        }

        public boolean processNextBlock() {
            if (!blockIterator.hasNext()) {
                return false;
            }

            Map.Entry<BlockPos, BlockState> entry = blockIterator.next();
            BlockPos relativeToReference = entry.getKey().subtract(area.playerRelativePos);
            BlockPos rotatedRelative = rotatePosition(relativeToReference, area.rotation);
            BlockPos absolutePos = pasteOrigin
                    .offset(area.playerRelativePos)
                    .offset(rotatedRelative);

            if (absolutePos.getY() >= world.getMinBuildHeight() && absolutePos.getY() < world.getMaxBuildHeight()) {
                BlockState stateToPaste = rotateBlockState(entry.getValue(), area.rotation);

                if (!includeAir && stateToPaste.isAir()) {
                    airBlocks++;
                    return true;
                }
                if (!includeBE && stateToPaste.hasBlockEntity()) {
                    blockEntities++;
                    return true;
                }
                if (!includeFluids && (stateToPaste.getBlock() instanceof LiquidBlock || stateToPaste.getFluidState().isSource())) {
                    fluidBlocks++;
                    return true;
                }

                replacedBlocks.put(absolutePos, world.getBlockState(absolutePos));
                BlockEntity blockEntity = world.getBlockEntity(absolutePos);
                if (blockEntity != null) {
                    CompoundTag tag = blockEntity.saveWithFullMetadata(world.registryAccess());
                    replacedBlockEntities.put(absolutePos, tag);
                }

                world.setBlock(absolutePos, stateToPaste, 3);

                CompoundTag blockEntityTag = area.blockEntities.get(entry.getKey());
                if (blockEntityTag != null) {
                    BlockEntity newBlockEntity = world.getBlockEntity(absolutePos);
                    if (newBlockEntity != null) {
                        newBlockEntity.loadCustomOnly(blockEntityTag, world.registryAccess());
                        newBlockEntity.setChanged();
                    }
                }

                blocksPasted++;
            }

            return true;
        }

        public void sendCompletionMessage() {
            // Salva o histórico
            CopyPaste.playerHistory.computeIfAbsent(player.getName().getString(), k -> new ArrayDeque<>())
                    .push(new PasteHistory(replacedBlocks, replacedBlockEntities));

            player.sendSystemMessage(Component.literal(InfinityNexusCore.PREFIX + "§aPaste completed! §e" +
                    area.blocks.size() + " §ablocks processed: §f"+ airBlocks + " §aAir, §b" +
                    fluidBlocks + " §aFluids, §5" + blockEntities + " §aBlockEntities"));
        }
    }

    private static BlockState rotateBlockState(BlockState state, int rotation) {
        return switch (rotation) {
            case 90 -> state.rotate(Rotation.CLOCKWISE_90);
            case 180 -> state.rotate(Rotation.CLOCKWISE_180);
            case 270 -> state.rotate(Rotation.COUNTERCLOCKWISE_90);
            default -> state;
        };
    }

    private static BlockPos rotatePosition(BlockPos pos, int rotation) {
        return switch (rotation) {
            case 90 -> new BlockPos(-pos.getZ(), pos.getY(), pos.getX());
            case 180 -> new BlockPos(-pos.getX(), pos.getY(), -pos.getZ());
            case 270 -> new BlockPos(pos.getZ(), pos.getY(), -pos.getX());
            default -> pos;
        };
    }
}