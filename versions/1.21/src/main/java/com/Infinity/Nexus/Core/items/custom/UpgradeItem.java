package com.Infinity.Nexus.Core.items.custom;

import com.Infinity.Nexus.Core.component.CoreDataComponents;
import com.Infinity.Nexus.Core.items.ModItems;
import com.Infinity.Nexus.Core.utils.ModUtils;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class UpgradeItem extends Item {
    public UpgradeItem(Properties pProperties) {
        super(pProperties);
    }

    @Override
        public void appendHoverText(ItemStack stack, TooltipContext tooltip, List<Component> components, TooltipFlag flag) {
        if (Screen.hasShiftDown()) {
            if(stack.getItem() == ModItems.SPEED_UPGRADE.get()) {
                components.add(Component.translatable("item.infinity_nexus_core.speed_description"));
            } else if(stack.getItem() == ModItems.STRENGTH_UPGRADE.get()) {
                components.add(Component.translatable("item.infinity_nexus_core.strength_description"));
            }else if(stack.getItem() == ModItems.MUFFLER_UPGRADE.get()) {
                components.add(Component.translatable("item.infinity_nexus_core.muffler_description"));
            } else if(stack.getItem() == ModItems.PUSHER_UPGRADE.get()) {
                components.add(Component.translatable("item.infinity_nexus_core.pusher_description"));
                components.add(Component.literal("§c" + stack.getOrDefault(CoreDataComponents.PUSHER_DIRECTION, "up").toUpperCase()));
            }
            components.add(Component.translatable("tooltip.infinity_nexus_core.upgrade_install"));
        } else {
            components.add(Component.translatable("tooltip.infinity_nexus_core.pressShift"));
            if(stack.getItem() == ModItems.PUSHER_UPGRADE.get()) {
                components.add(Component.literal("§c" + stack.getOrDefault(CoreDataComponents.PUSHER_DIRECTION, "up").toUpperCase()));
            }
        }

        super.appendHoverText(stack,tooltip, components, flag);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        if(!level.isClientSide() && player.isShiftKeyDown()){
            ItemStack mainHand = player.getMainHandItem();
            if(mainHand.getItem().equals(ModItems.PUSHER_UPGRADE.get())){
                String side = ModUtils.cycleSideValue(mainHand.getOrDefault(CoreDataComponents.PUSHER_DIRECTION, "up"));
                mainHand.set(CoreDataComponents.PUSHER_DIRECTION, side);
                level.playSound(null, player.blockPosition(), SoundEvents.UI_STONECUTTER_TAKE_RESULT, SoundSource.BLOCKS, 0.1f, 1.0f);
            }
        }
        return super.use(level, player, usedHand);
    }
}
