package com.Infinity.Nexus.Core.commands.cp;

import com.Infinity.Nexus.Core.InfinityNexusCore;
import com.Infinity.Nexus.Core.commands.CopyPaste;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public class Pos {

    public static int pos1(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = context.getSource().getPlayer();
        if (player == null) return 0;

        String playerName = player.getName().getString();
        CopyPaste.playerPos1.put(playerName, player.blockPosition());
        player.sendSystemMessage(Component.literal(InfinityNexusCore.PREFIX + "§aPos1 set to: §e" + CopyPaste.playerPos1.get(playerName).toShortString()));
        return 1;
    }

    public static int pos2(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = context.getSource().getPlayer();
        if (player == null) return 0;

        String playerName = player.getName().getString();
        CopyPaste.playerPos2.put(playerName, player.blockPosition());
        player.sendSystemMessage(Component.literal(InfinityNexusCore.PREFIX + "§aPos2 set to: §e" + CopyPaste.playerPos2.get(playerName).toShortString()));
        return 1;
    }
}
