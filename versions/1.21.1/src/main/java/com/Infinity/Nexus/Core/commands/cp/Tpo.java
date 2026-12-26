package com.Infinity.Nexus.Core.commands.cp;

import com.Infinity.Nexus.Core.InfinityNexusCore;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.LevelResource;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Optional;

public class Tpo {

    public static int tpo(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = context.getSource().getPlayer();
        if (player == null) return 0;

        String targetName = StringArgumentType.getString(context, "player");

        // Tenta jogador online primeiro
        ServerPlayer onlineTarget = context.getSource().getServer().getPlayerList().getPlayerByName(targetName);
        if (onlineTarget != null) {
            player.teleportTo(onlineTarget.serverLevel(), onlineTarget.getX(), onlineTarget.getY(), onlineTarget.getZ(),
                    player.getYRot(), player.getXRot());
            context.getSource().sendSuccess(() ->
                    Component.literal(InfinityNexusCore.PREFIX + "§aTeleportado para §e" + targetName), false);
            return 1;
        }

        // Se offline, busca a posição salva
        Optional<BlockPos> pos = getOfflinePlayerPos(context.getSource().getLevel(), targetName);
        if (pos.isPresent()) {
            player.teleportTo(player.serverLevel(), pos.get().getX() + 0.5, pos.get().getY(), pos.get().getZ() + 0.5,
                    player.getYRot(), player.getXRot());
            context.getSource().sendSuccess(() ->
                    Component.literal(InfinityNexusCore.PREFIX + "§aTeleportado para §e" + targetName), false);
            return 1;
        }

        context.getSource().sendFailure(Component.literal(InfinityNexusCore.PREFIX + "§cJogador não encontrado"));
        return 0;
    }

    private static Optional<BlockPos> getOfflinePlayerPos(ServerLevel level, String playerName) {
        File playerDataDir = level.getServer().getWorldPath(LevelResource.PLAYER_DATA_DIR).toFile();
        File[] playerFiles = playerDataDir.listFiles((dir, name) -> name.endsWith(".dat"));

        if (playerFiles != null) {
            for (File playerFile : playerFiles) {
                try {
                    CompoundTag data = NbtIo.readCompressed(playerFile.toPath(), NbtAccounter.unlimitedHeap());

                    // Verifica se é o jogador correto pelo nome
                    if (data != null && data.contains("bukkit")) {
                        CompoundTag bukkit = data.getCompound("bukkit");
                        if (bukkit.contains("lastKnownName") &&
                                playerName.equalsIgnoreCase(bukkit.getString("lastKnownName"))) {

                            // Extrai a posição
                            if (data.contains("Pos")) {
                                ListTag posList = data.getList("Pos", 6);
                                return Optional.of(new BlockPos(
                                        (int) posList.getDouble(0),
                                        (int) posList.getDouble(1),
                                        (int) posList.getDouble(2)
                                ));
                            }
                        }
                    }
                } catch (IOException e) {
                    // Continua procurando
                }
            }
        }
        return Optional.empty();
    }
}