package com.Infinity.Nexus.Core.events;

import com.Infinity.Nexus.Core.InfinityNexusCore;
import com.Infinity.Nexus.Core.commands.CopyPaste;
import com.Infinity.Nexus.Core.component.CoreDataComponents;
import com.Infinity.Nexus.Core.utils.GetFakePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.LevelEvent;

@EventBusSubscriber(modid = InfinityNexusCore.MOD_ID)
public class Listeners {
    @SubscribeEvent
    public static void onWorldLoad(LevelEvent.Load event) {
        GetFakePlayer.resetFakePlayer();
        InfinityNexusCore.LOGGER.info("FakePlayer resetado no carregamento do mundo!");
    }
    @SubscribeEvent
    public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        event.setCanceled(handleAxeInteraction(event.getEntity(), event.getPos(), true));
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        event.setCanceled(handleAxeInteraction(event.getEntity(), event.getPos(), false));
    }

    private static boolean handleAxeInteraction(Player player, BlockPos pos, boolean isLeftClick) {
        if (!(player instanceof ServerPlayer) || player.isSpectator()) {
            return false;
        }
        ItemStack handItem = player.getMainHandItem();
        if (handItem.is(Items.GOLDEN_AXE) && player.hasPermissions(4) && handItem.has(CoreDataComponents.GOLDEN_AXE_EDITOR)) {
            ServerPlayer serverPlayer = (ServerPlayer) player;
            String playerName = player.getName().getString();

            if (isLeftClick) {
                CopyPaste.playerPos1.put(playerName, pos);
                serverPlayer.sendSystemMessage(Component.literal(InfinityNexusCore.PREFIX + "§aPos1 set to: §e" + pos.toShortString() + " §a(Left-click with golden axe)"));
            } else {
                CopyPaste.playerPos2.put(playerName, pos);
                serverPlayer.sendSystemMessage(Component.literal(InfinityNexusCore.PREFIX + "§aPos2 set to: §e" + pos.toShortString() + " §a(Right-click with golden axe)"));
            }
            return true;
        }
        return false;
    }
}