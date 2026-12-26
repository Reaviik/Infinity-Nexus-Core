package com.Infinity.Nexus.Core.commands.cp;

import com.Infinity.Nexus.Core.InfinityNexusCore;
import com.Infinity.Nexus.Core.commands.CopyPaste;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public class Rotate {
    public static int rotate(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = context.getSource().getPlayer();
        if (player == null) return 0;

        String playerName = player.getName().getString();
        CopiedArea area =  CopyPaste.playerSessions.get(playerName);
        if (area == null) {
            player.sendSystemMessage(Component.literal(InfinityNexusCore.PREFIX + "§cError: You haven't copied any area yet!"));
            return 0;
        }

        int rotation = IntegerArgumentType.getInteger(context, "degrees");

        rotation = ((rotation % 360) + 360) % 360;
        if (rotation % 90 != 0) {
            player.sendSystemMessage(Component.literal(InfinityNexusCore.PREFIX + "§cError: Rotation must be a multiple of 90 degrees!"));
            return 0;
        }

        area.rotation = rotation;
        player.sendSystemMessage(Component.literal(InfinityNexusCore.PREFIX + "§aRotation set to §e" + rotation + " §adegrees"));
        return 1;
    }
}
