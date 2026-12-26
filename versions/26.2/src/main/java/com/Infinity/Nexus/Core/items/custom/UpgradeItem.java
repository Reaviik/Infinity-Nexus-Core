package com.Infinity.Nexus.Core.items.custom;

import com.Infinity.Nexus.Core.component.CoreDataComponents;
import com.Infinity.Nexus.Core.items.ModItems;
import com.Infinity.Nexus.Core.utils.ModUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

public class UpgradeItem extends Item {
    public UpgradeItem(Properties pProperties) {
        super(pProperties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> tooltipAdder, TooltipFlag flag) {
        if (Minecraft.getInstance().hasShiftDown()) {
            if(stack.getItem() == ModItems.SPEED_UPGRADE.get()) {
                tooltipAdder.accept(Component.translatable("item.infinity_nexus_core.speed_description"));
            } else if(stack.getItem() == ModItems.STRENGTH_UPGRADE.get()) {
                tooltipAdder.accept(Component.translatable("item.infinity_nexus_core.strength_description"));
            }else if(stack.getItem() == ModItems.MUFFLER_UPGRADE.get()) {
                tooltipAdder.accept(Component.translatable("item.infinity_nexus_core.muffler_description"));
            } else if(stack.getItem() == ModItems.PUSHER_UPGRADE.get()) {
                tooltipAdder.accept(Component.translatable("item.infinity_nexus_core.pusher_description"));
                tooltipAdder.accept(Component.literal("§c" + stack.getOrDefault(CoreDataComponents.PUSHER_DIRECTION, "up").toUpperCase()));
            }
            tooltipAdder.accept(Component.translatable("tooltip.infinity_nexus_core.upgrade_install"));
        } else {
            tooltipAdder.accept(Component.translatable("tooltip.infinity_nexus_core.pressShift"));
            if(stack.getItem() == ModItems.PUSHER_UPGRADE.get()) {
                tooltipAdder.accept(Component.literal("§c" + stack.getOrDefault(CoreDataComponents.PUSHER_DIRECTION, "up").toUpperCase()));
            }
        }
        super.appendHoverText(stack, context, tooltipDisplay, tooltipAdder, flag);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if(!level.isClientSide() && player.isShiftKeyDown()){
            ItemStack mainHand = player.getMainHandItem();
            if(mainHand.getItem().equals(ModItems.PUSHER_UPGRADE.get()) && Minecraft.getInstance().hasShiftDown()){
                String side = ModUtils.cycleSideValue(mainHand.getOrDefault(CoreDataComponents.PUSHER_DIRECTION, "up"));
                mainHand.set(CoreDataComponents.PUSHER_DIRECTION, side);
                level.playSound(null, player.blockPosition(), SoundEvents.UI_STONECUTTER_TAKE_RESULT, SoundSource.BLOCKS, 0.1f, 1.0f);

                MutableComponent message = Component.literal("Direction: " +  player.getMainHandItem().get(CoreDataComponents.PUSHER_DIRECTION));
                player.sendSystemMessage(message);
            }
        }
        return super.use(level, player, hand);
    }
}
