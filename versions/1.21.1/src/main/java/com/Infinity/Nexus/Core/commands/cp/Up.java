package com.Infinity.Nexus.Core.commands.cp;

import com.Infinity.Nexus.Core.InfinityNexusCore;
import com.Infinity.Nexus.Core.commands.CopyPaste;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class Up {

    // ================= CONFIG =================
    /** Orçamento máximo por tick (em nanos) - ajustado para ~95% do tick */
    private static final long MAX_TIME_PER_TICK_NS = 45_000_000L; // ~45ms (considerando tick de 50ms)

    /** Intervalo de feedback (ms) */
    private static final long PROGRESS_INTERVAL_MS = 1000;

    // ================= COMMAND =================

    public static int up(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = context.getSource().getPlayer();
        if (player == null) return 0;

        String name = player.getName().getString();
        BlockPos pos1 = CopyPaste.playerPos1.get(name);
        BlockPos pos2 = CopyPaste.playerPos2.get(name);

        if (pos1 == null || pos2 == null) {
            player.sendSystemMessage(Component.literal(
                    InfinityNexusCore.PREFIX + "§cDefina §epos1 §ce §epos2 §cprimeiro."
            ));
            return 0;
        }

        int value = IntegerArgumentType.getInteger(context, "value");
        if (value == 0) {
            player.sendSystemMessage(Component.literal(
                    InfinityNexusCore.PREFIX + "§cO valor não pode ser 0."
            ));
            return 0;
        }

        ServerLevel world = context.getSource().getLevel();

        int minX = Math.min(pos1.getX(), pos2.getX());
        int minY = Math.min(pos1.getY(), pos2.getY());
        int minZ = Math.min(pos1.getZ(), pos2.getZ());
        int maxX = Math.max(pos1.getX(), pos2.getX());
        int maxY = Math.max(pos1.getY(), pos2.getY());
        int maxZ = Math.max(pos1.getZ(), pos2.getZ());

        int totalBlocks =
                (maxX - minX + 1) *
                        (maxY - minY + 1) *
                        (maxZ - minZ + 1);

        player.sendSystemMessage(Component.literal(
                InfinityNexusCore.PREFIX +
                        "§eMovendo §b" + totalBlocks + " §eblocos usando orçamento máximo."
        ));

        UpState state = new UpState(
                player, world,
                minX, maxX,
                minY, maxY,
                minZ, maxZ,
                totalBlocks,
                value
        );

        // Inicia processamento no próximo tick
        world.getServer().execute(() -> processTick(state, 0));
        return 1;
    }

    // ================= CORE LOOP OTIMIZADO =================

    private static void processTick(UpState state, int processed) {
        long tickStart = System.nanoTime();
        long budget = state.timeBudgetNs;
        boolean moveUp = state.value > 0;
        int absoluteValue = Math.abs(state.value);

        int sizeY = state.maxY - state.minY + 1;
        int sizeZ = state.maxZ - state.minZ + 1;

        // Processa blocos até atingir o orçamento de tempo
        while (processed < state.totalBlocks) {
            int columnIndex = processed / sizeY;
            int yIndex = processed % sizeY;

            int x = state.minX + (columnIndex / sizeZ);
            int z = state.minZ + (columnIndex % sizeZ);

            int y = moveUp
                    ? state.maxY - yIndex
                    : state.minY + yIndex;

            if (x <= state.maxX && z <= state.maxZ) {
                moveBlockOptimized(state.world, x, y, z, absoluteValue, moveUp);
            }

            processed++;

            // Verifica se excedeu o tempo (com margem de segurança)
            if (System.nanoTime() - tickStart >= budget - 1_000_000L) {
                break;
            }
        }

        // Atualiza progresso se necessário
        updateProgress(state, processed);

        // Agenda próximo tick se ainda houver blocos
        if (processed < state.totalBlocks) {
            int finalProcessed = processed;
            state.world.getServer().execute(() -> processTick(state, finalProcessed));
        } else {
            finish(state, processed);
        }
    }

    // ================= BLOCK MOVE OTIMIZADO =================

    private static void moveBlockOptimized(ServerLevel world, int x, int y, int z, int distance, boolean moveUp) {
        BlockPos src = new BlockPos(x, y, z);
        BlockPos dst = src.offset(0, moveUp ? distance : -distance, 0);

        BlockState state = world.getBlockState(src);
        if (state.isAir()) return;

        BlockEntity be = world.getBlockEntity(src);
        CompoundTag tag = null;

        if (be != null) {
            tag = be.saveWithFullMetadata(world.registryAccess());
        }

        // Remove bloco antigo primeiro (otimização para evitar colisões)
        world.setBlock(src, Blocks.AIR.defaultBlockState(), 2 | 16); // 16 = FLAG_NO_NEIGHBOR_DROPS

        // Coloca bloco novo
        world.setBlock(dst, state, 3);

        // Restaura dados do BlockEntity se existir
        if (tag != null) {
            BlockEntity newBe = world.getBlockEntity(dst);
            if (newBe != null) {
                tag.putInt("x", dst.getX());
                tag.putInt("y", dst.getY());
                tag.putInt("z", dst.getZ());
                newBe.loadWithComponents(tag, world.registryAccess());
            }
        }
    }

    // ================= FEEDBACK =================

    private static void updateProgress(UpState state, int processed) {
        long now = System.currentTimeMillis();

        // Atualiza apenas a cada intervalo definido
        if (now - state.lastProgressTimeMs < PROGRESS_INTERVAL_MS) {
            return;
        }

        state.lastProgressTimeMs = now;

        int percent = (processed * 100) / state.totalBlocks;
        double elapsed = (now - state.startTime) / 1000.0;

        // Calcula blocos por segundo
        double blocksPerSecond = processed / elapsed;

        state.player.displayClientMessage(
                Component.literal(
                        "§eMovendo: §b" + percent + "% §7(" +
                                processed + "/" + state.totalBlocks + ") " +
                                "§8| §7" + String.format("%.1f", elapsed) + "s" +
                                " §8| §7" + String.format("%.0f", blocksPerSecond) + " bloco/s"
                ),
                true
        );
    }

    private static void finish(UpState state, int processed) {
        double seconds = (System.currentTimeMillis() - state.startTime) / 1000.0;
        double blocksPerSecond = processed / seconds;

        state.player.sendSystemMessage(Component.literal(
                InfinityNexusCore.PREFIX +
                        "§aConcluído! §e" + processed + " §ablocos movidos " +
                        (state.value > 0 ? "para cima" : "para baixo") +
                        " §7em §b" + String.format("%.2f", seconds) + "s" +
                        " §7(§b" + String.format("%.0f", blocksPerSecond) + " bloco/s§7)"
        ));
    }

    // ================= STATE =================

    private static class UpState {
        final ServerPlayer player;
        final ServerLevel world;
        final int minX, maxX, minY, maxY, minZ, maxZ;
        final int totalBlocks;
        final int value;

        final long startTime;
        final long timeBudgetNs;

        long lastProgressTimeMs = 0;

        UpState(ServerPlayer player, ServerLevel world,
                int minX, int maxX,
                int minY, int maxY,
                int minZ, int maxZ,
                int totalBlocks, int value) {

            this.player = player;
            this.world = world;
            this.minX = minX;
            this.maxX = maxX;
            this.minY = minY;
            this.maxY = maxY;
            this.minZ = minZ;
            this.maxZ = maxZ;
            this.totalBlocks = totalBlocks;
            this.value = value;

            this.startTime = System.currentTimeMillis();

            // Calcula orçamento dinâmico em uma única expressão
            long avgTickNs = world.getServer().getAverageTickTimeNanos();
            double factor;

            if (avgTickNs < 30_000_000L) factor = 1.0;
            else if (avgTickNs < 40_000_000L) factor = 0.8;
            else if (avgTickNs < 45_000_000L) factor = 0.6;
            else factor = 20_000_000L / (double)MAX_TIME_PER_TICK_NS;

            this.timeBudgetNs = Math.min((long)(MAX_TIME_PER_TICK_NS * factor), MAX_TIME_PER_TICK_NS);
        }
    }
}