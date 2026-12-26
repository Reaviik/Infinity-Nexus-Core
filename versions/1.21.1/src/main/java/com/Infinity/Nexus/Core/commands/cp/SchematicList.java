package com.Infinity.Nexus.Core.commands.cp;

import com.Infinity.Nexus.Core.InfinityNexusCore;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class SchematicList {
    public static int list(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = context.getSource().getPlayer();
        if (player == null) return 0;

        try {
            Path schematicsDir = Path.of("config/infinitynexuscore/schematics");
            if (!Files.exists(schematicsDir)) {
                player.sendSystemMessage(Component.literal(InfinityNexusCore.PREFIX + "§cNo schematics directory found"));
                return 0;
            }

            List<Path> schematics;
            try (Stream<Path> paths = Files.list(schematicsDir)) {
                schematics = paths
                        .filter(Files::isRegularFile)
                        .filter(p -> p.toString().endsWith(".nbt"))
                        .collect(Collectors.toList());
            }

            if (schematics.isEmpty()) {
                player.sendSystemMessage(Component.literal(InfinityNexusCore.PREFIX + "§cNo schematics found"));
                return 0;
            }

            player.sendSystemMessage(Component.literal(InfinityNexusCore.PREFIX + "§aAvailable schematics:"));
            String first = "├";

            for (Path schematic : schematics) {
                String fileName = schematic.getFileName().toString().replace(".nbt", "");
                MutableComponent message = Component.literal("§f" + first + "§f[§e§o" + fileName + "§f]")
                        .withStyle(style -> style
                                .withClickEvent(new ClickEvent(
                                        ClickEvent.Action.RUN_COMMAND,
                                        "// schematic load " + fileName
                                ))
                                .withHoverEvent(new HoverEvent(
                                        HoverEvent.Action.SHOW_TEXT,
                                        Component.literal("§aClick to load schematic")
                                ))
                        );

                first = schematics.indexOf(schematic) == schematics.size() - 2 ? "└" : "├";
                player.sendSystemMessage(message);
            }

            return 1;
        } catch (IOException e) {
            player.sendSystemMessage(Component.literal(InfinityNexusCore.PREFIX + "§cError listing schematics: " + e.getMessage()));
            return 0;
        }
    }
}