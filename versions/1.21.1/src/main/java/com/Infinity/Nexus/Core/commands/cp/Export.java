package com.Infinity.Nexus.Core.commands.cp;

import com.Infinity.Nexus.Core.InfinityNexusCore;
import com.Infinity.Nexus.Core.commands.CopyPaste;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class Export {
    public static int save(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = context.getSource().getPlayer();
        if (player == null) return 0;

        String filename = StringArgumentType.getString(context, "name");
        String playerName = player.getName().getString();
        CopiedArea area = CopyPaste.playerSessions.get(playerName);

        if (area == null) {
            player.sendSystemMessage(Component.literal(InfinityNexusCore.PREFIX + "§cError: You need to copy an area first!"));
            return 0;
        }

        if (!filename.endsWith(".nbt")) {
            filename += ".nbt";
        }

        Path schematicsDir = Path.of("config/infinitynexuscore/schematics");
        try {
            Files.createDirectories(schematicsDir);
            CompoundTag schematicTag = createSchematicTag(area);
            NbtIo.writeCompressed(schematicTag, schematicsDir.resolve(filename));

            player.sendSystemMessage(Component.literal(InfinityNexusCore.PREFIX + "§aSchematic saved successfully as §e" + filename));
            return 1;
        } catch (IOException e) {
            player.sendSystemMessage(Component.literal(InfinityNexusCore.PREFIX + "§cError saving schematic: " + e.getMessage()));
            return 0;
        }
    }

    private static CompoundTag createSchematicTag(CopiedArea area) {
        CompoundTag schematicTag = new CompoundTag();

        // Calculate dimensions
        BlockPos min = new BlockPos(
                Math.min(area.pos1.getX(), area.pos2.getX()),
                Math.min(area.pos1.getY(), area.pos2.getY()),
                Math.min(area.pos1.getZ(), area.pos2.getZ())
        );
        BlockPos max = new BlockPos(
                Math.max(area.pos1.getX(), area.pos2.getX()),
                Math.max(area.pos1.getY(), area.pos2.getY()),
                Math.max(area.pos1.getZ(), area.pos2.getZ())
        );

        int width = max.getX() - min.getX() + 1;
        int height = max.getY() - min.getY() + 1;
        int length = max.getZ() - min.getZ() + 1;

        // Create size array
        ListTag size = new ListTag();
        size.add(IntTag.valueOf(width));
        size.add(IntTag.valueOf(height));
        size.add(IntTag.valueOf(length));
        schematicTag.put("size", size);

        // Create palette and block data
        ListTag palette = new ListTag();
        Map<BlockState, Integer> paletteMap = new HashMap<>();
        ListTag blocks = new ListTag();
        ListTag entities = new ListTag();

        // First pass: build palette
        for (Map.Entry<BlockPos, BlockState> entry : area.blocks.entrySet()) {
            BlockState state = entry.getValue();

            // Skip conditions
            if ((!area.includeAir && state.isAir()) ||
                    (!area.includeWater && state.getBlock() instanceof LiquidBlock)) {
                continue;
            }

            if (!paletteMap.containsKey(state)) {
                paletteMap.put(state, paletteMap.size());
                palette.add(createPaletteEntry(state));
            }
        }

        // Second pass: create blocks list
        for (Map.Entry<BlockPos, BlockState> entry : area.blocks.entrySet()) {
            BlockPos relativePos = entry.getKey();
            BlockState state = entry.getValue();

            // Skip conditions
            if ((!area.includeAir && state.isAir()) ||
                    (!area.includeWater && state.getBlock() instanceof LiquidBlock)) {
                continue;
            }

            CompoundTag blockTag = new CompoundTag();
            ListTag pos = new ListTag();
            pos.add(IntTag.valueOf(relativePos.getX()));
            pos.add(IntTag.valueOf(relativePos.getY()));
            pos.add(IntTag.valueOf(relativePos.getZ()));
            blockTag.put("pos", pos);

            int stateIndex = paletteMap.get(state);
            blockTag.putInt("state", stateIndex);

            // Add block entity data if present
            if (area.includeBE && area.blockEntities.containsKey(relativePos)) {
                CompoundTag beTag = area.blockEntities.get(relativePos).copy();
                // Clean up the block entity tag
                CompoundTag cleanBeTag = new CompoundTag();
                if (beTag.contains("Items")) cleanBeTag.put("Items", beTag.getList("Items", 10));
                if (beTag.contains("TransferCooldown")) cleanBeTag.putInt("TransferCooldown", beTag.getInt("TransferCooldown"));
                if (beTag.contains("id")) cleanBeTag.putString("id", beTag.getString("id"));
                blockTag.put("nbt", cleanBeTag);
            }

            blocks.add(blockTag);
        }

        // Add to schematic
        schematicTag.put("blocks", blocks);
        schematicTag.put("entities", entities);
        schematicTag.put("palette", palette);
        schematicTag.putInt("DataVersion", net.minecraft.SharedConstants.getCurrentVersion().getDataVersion().getVersion());

        return schematicTag;
    }

    private static CompoundTag createPaletteEntry(BlockState state) {
        CompoundTag entry = new CompoundTag();
        entry.putString("Name", BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString());

        if (!state.getValues().isEmpty()) {
            CompoundTag properties = new CompoundTag();
            state.getValues().forEach((prop, value) -> {
                properties.putString(prop.getName(), value.toString());
            });
            entry.put("Properties", properties);
        }
        return entry;
    }
}