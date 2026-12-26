package com.Infinity.Nexus.Core.events;

import com.Infinity.Nexus.Core.InfinityNexusCore;
import com.Infinity.Nexus.Core.commands.CopyPaste;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.server.command.ConfigCommand;

@EventBusSubscriber(modid = InfinityNexusCore.MOD_ID)
public class CommandRegister {
    @SubscribeEvent
    public static void onCommandRegister(RegisterCommandsEvent event) {
        new CopyPaste(event.getDispatcher(), event.getBuildContext());
        ConfigCommand.register(event.getDispatcher());
    }
}