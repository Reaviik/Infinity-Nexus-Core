package com.Infinity.Nexus.Core.commands;

import com.Infinity.Nexus.Core.commands.cp.*;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.blocks.BlockStateArgument;
import net.minecraft.core.BlockPos;

import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

public class CopyPaste {

    public static Map<String, Deque<PasteHistory>> playerHistory = new HashMap<>();
    public static Map<String, CopiedArea> playerSessions = new HashMap<>();
    public static Map<String, BlockPos> playerPos1 = new HashMap<>();
    public static Map<String, BlockPos> playerPos2 = new HashMap<>();

    public CopyPaste(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context) {
        dispatcher.register(Commands.literal("//")
                .requires(source -> source.getPlayer().isCreative())
                .requires(source -> source.hasPermission(4))
                .then(Commands.literal("pos1").executes(Pos::pos1))
                .then(Commands.literal("pos2").executes(Pos::pos2))
                .then(Commands.literal("undo").executes(Undo::undo))
                .then(Commands.literal("wand").executes(Wand::give))
                .then(Commands.literal("help").executes(Help::help))
                .then(Commands.literal("up")
                        .then(Commands.argument("value", IntegerArgumentType.integer())
                                .executes(Up::up)
                                .then(Commands.argument("batchSize", IntegerArgumentType.integer(1))
                                        .executes(Up::up))))
                .then(Commands.literal("tpo")
                        .then(Commands.argument("player", StringArgumentType.word()).executes(Tpo::tpo)))
                .then(Commands.literal("clear").executes(Clear::clear)
                        .then(Commands.literal("history").executes(Clear::history)))
                .then(Commands.literal("rotate")
                        .then(Commands.argument("degrees", IntegerArgumentType.integer(0))
                                .executes(Rotate::rotate)))
                .then(Commands.literal("set")
                        .then(Commands.argument("block", BlockStateArgument.block(context))
                                .executes(Set::set)
                                .then(Commands.argument("save", BoolArgumentType.bool())
                                        .executes(context1 -> Set.set(context1, BoolArgumentType.getBool(context1, "save"))))))
                .then(Commands.literal("replace")
                        .then(Commands.argument("from", BlockStateArgument.block(context))
                                .then(Commands.argument("to", BlockStateArgument.block(context))
                                        .executes(Replace::replace)
                                        .then(Commands.argument("skipFrom", BoolArgumentType.bool())
                                                .executes(Replace::replace)))))
                .then(Commands.literal("schematic")
                        .then(Commands.literal("list").executes(SchematicList::list)))
                        .then(Commands.literal("load")
                                .then(Commands.argument("name", StringArgumentType.word()).executes(Import::load)))
                        .then(Commands.literal("save")
                                .then(Commands.argument("name", StringArgumentType.word()).executes(Export::save)))
                .then(Commands.literal("copy")
                        .then(Commands.literal("-a").executes(ctx -> Copy.copy(ctx, false, true, true))) // Exclui ar
                        .then(Commands.literal("-b").executes(ctx -> Copy.copy(ctx, true, false, true))) // Exclui block entities
                        .then(Commands.literal("-w").executes(ctx -> Copy.copy(ctx, true, true, false))) // Exclui fluidos
                        .then(Commands.literal("-ab").executes(ctx -> Copy.copy(ctx, false, false, true))) // Exclui ar e block entities
                        .then(Commands.literal("-aw").executes(ctx -> Copy.copy(ctx, false, true, false))) // Exclui ar e fluidos
                        .then(Commands.literal("-bw").executes(ctx -> Copy.copy(ctx, true, false, false))) // Exclui block entities e fluidos
                        .then(Commands.literal("-abw").executes(ctx -> Copy.copy(ctx, false, false, false))) // Exclui tudo
                        .executes(ctx -> Copy.copy(ctx, true, true, true))) // Inclui tudo (padrão)
                .then(Commands.literal("paste")
                        .then(Commands.literal("-a").executes(ctx -> Paste.paste(ctx, false, true, true))) // Exclui ar
                        .then(Commands.literal("-b").executes(ctx -> Paste.paste(ctx, true, false, true))) // Exclui block entities
                        .then(Commands.literal("-w").executes(ctx -> Paste.paste(ctx, true, true, false))) // Exclui fluidos
                        .then(Commands.literal("-ab").executes(ctx -> Paste.paste(ctx, false, false, true))) // Exclui ar e block entities
                        .then(Commands.literal("-aw").executes(ctx -> Paste.paste(ctx, false, true, false))) // Exclui ar e fluidos
                        .then(Commands.literal("-bw").executes(ctx -> Paste.paste(ctx, true, false, false))) // Exclui block entities e fluidos
                        .then(Commands.literal("-abw").executes(ctx -> Paste.paste(ctx, false, false, false))) // Exclui tudo
                        .executes(ctx -> Paste.paste(ctx, true, true, true))) // Inclui tudo (padrão)
        );
    }
}