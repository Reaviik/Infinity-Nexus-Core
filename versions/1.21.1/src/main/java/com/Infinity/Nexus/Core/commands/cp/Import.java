package com.Infinity.Nexus.Core.commands.cp;

import com.Infinity.Nexus.Core.InfinityNexusCore;
import com.Infinity.Nexus.Core.commands.CopyPaste;
import com.Infinity.Nexus.Core.utils.GetResourceLocation;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class Import {
    private static final long MAX_SCHEMATIC_SIZE = 10 * 1024 * 1024; // 10MB
    private static final int MAX_PALETTE_SIZE = 65536; // Máximo de blocos únicos
    private static final int MAX_DIMENSION = 1024; // Máximo em qualquer dimensão

    public static int load(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = context.getSource().getPlayer();
        if (player == null) return 0;

        String filename = StringArgumentType.getString(context, "name");
        String playerName = player.getName().getString();

        if (!filename.endsWith(".nbt")) {
            filename += ".nbt";
        }

        Path schematicsDir = Path.of("config/infinitynexuscore/schematics");
        Path schematicFile = schematicsDir.resolve(filename);

        if (!Files.exists(schematicFile)) {
            player.sendSystemMessage(Component.literal(InfinityNexusCore.PREFIX + "§cError: Schematic file not found!"));
            return 0;
        }

        try {
            NbtAccounter accounter = new NbtAccounter(MAX_SCHEMATIC_SIZE, 512); // 10MB max
            CompoundTag schematicTag = NbtIo.readCompressed(schematicFile, accounter);

            // Read dimensions from "size" list
            ListTag sizeTag = schematicTag.getList("size", IntTag.TAG_INT);
            int width = sizeTag.getInt(0);
            int height = sizeTag.getInt(1);
            int length = sizeTag.getInt(2);

            // Read palette
            ListTag paletteTag = schematicTag.getList("palette", CompoundTag.TAG_COMPOUND);
            BlockState[] palette = new BlockState[paletteTag.size()];
            for (int i = 0; i < paletteTag.size(); i++) {
                CompoundTag entry = paletteTag.getCompound(i);
                Block block = BuiltInRegistries.BLOCK.get(GetResourceLocation.parse(entry.getString("Name")));
                BlockState state = block.defaultBlockState();

                if (entry.contains("Properties")) {
                    CompoundTag properties = entry.getCompound("Properties");
                    for (String key : properties.getAllKeys()) {
                        Property<?> property = block.getStateDefinition().getProperty(key);
                        if (property != null) {
                            state = setProperty(state, property, properties.getString(key));
                        }
                    }
                }
                palette[i] = state;
            }

            // Read blocks and block entities
            ListTag blocksTag = schematicTag.getList("blocks", CompoundTag.TAG_COMPOUND);
            Map<BlockPos, BlockState> blocks = new HashMap<>();
            Map<BlockPos, CompoundTag> blockEntities = new HashMap<>();

            for (Tag tag : blocksTag) {
                CompoundTag blockTag = (CompoundTag) tag;
                ListTag posTag = blockTag.getList("pos", IntTag.TAG_INT);
                BlockPos pos = new BlockPos(
                        posTag.getInt(0),
                        posTag.getInt(1),
                        posTag.getInt(2)
                );

                int stateIndex = blockTag.getInt("state");
                if (stateIndex >= 0 && stateIndex < palette.length) {
                    blocks.put(pos, palette[stateIndex]);
                }

                if (blockTag.contains("nbt")) {
                    blockEntities.put(pos, blockTag.getCompound("nbt"));
                }
            }

            // Create a dummy pos1 and pos2 for the schematic
            BlockPos pos1 = player.blockPosition();
            BlockPos pos2 = pos1.offset(width - 1, height - 1, length - 1);
            BlockPos playerRelativePos = BlockPos.ZERO; // No offset in this format

            // Create and store the copied area
            CopyPaste.playerSessions.put(playerName, new CopiedArea(
                    filename.replace(".nbt", ""),
                    pos1, pos2, playerRelativePos,
                    blocks, blockEntities,
                    true, true, true,
                    true
            ));

            player.sendSystemMessage(Component.literal(InfinityNexusCore.PREFIX + "§aSchematic loaded successfully! Use §e//paste §ato paste it."));
            return 1;
        } catch (IOException e) {
            player.sendSystemMessage(Component.literal(InfinityNexusCore.PREFIX + "§cError loading schematic: " + e.getMessage()));
            return 0;
        }
    }
    @SuppressWarnings("unchecked")
    private static <T extends Comparable<T>> BlockState setProperty(BlockState state, Property<T> property, String value) {
        return property.getValue(value)
                .map(v -> state.setValue(property, v))
                .orElse(state);
    }
}
