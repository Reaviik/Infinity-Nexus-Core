package com.Infinity.Nexus.Core.items.custom;

import com.Infinity.Nexus.Core.component.CoreDataComponents;
import com.Infinity.Nexus.Core.items.ModItems;
import com.Infinity.Nexus.Core.utils.ModUtils;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class ComponentItem extends Item {
    private final String durability;

    public ComponentItem(Properties pProperties, String durability) {
        super(pProperties);
        this.durability = durability;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext tooltip, List<Component> components, TooltipFlag flag) {
        if (Screen.hasShiftDown()) {
            components.add(Component.literal("§eLevel: §9" + ModUtils.getComponentLevel(stack)));
            if (stack.getItem() == ModItems.ANCESTRAL_COMPONENT.get()) {
                components.add(Component.literal("§2Uses:" + (stack.has(CoreDataComponents.ANCESTRAL_COMPONENT_DURABILITY)?
                        " §5∞ " : " ") + "§e" + (stack.has(CoreDataComponents.ANCESTRAL_COMPONENT_USES) ? stack.get(CoreDataComponents.ANCESTRAL_COMPONENT_USES).intValue() : 1)));
                components.add(Component.translatable("tooltip.infinity_nexus_core.infinity_ancestral_component"));
            } else {
                components.add(Component.literal(durability));
            }
            components.add(Component.translatable("tooltip.infinity_nexus_core.component_install"));
            super.appendHoverText(stack, tooltip, components, flag);
        }else {
                components.add(Component.translatable("tooltip.infinity_nexus_core.pressShift"));
        }
    }
    @Override
    public boolean isEnchantable(ItemStack stack) {
        return true;
    }


    @Override
    public InteractionResultHolder<ItemStack> use(Level pLevel, Player pPlayer, InteractionHand pUsedHand) {
        if(!pLevel.isClientSide()){
            ItemStack mainHand = pPlayer.getMainHandItem();
            ItemStack offHand = pPlayer.getOffhandItem();

            if(mainHand.getItem().equals(ModItems.ANCESTRAL_COMPONENT.get()) && !mainHand.getOrDefault(CoreDataComponents.ANCESTRAL_COMPONENT_DURABILITY, false)){
                if(offHand.getItem().equals(ModItems.INFINITY_COMPONENT.get())){
                    pPlayer.getMainHandItem().setDamageValue(0);
                    mainHand.set(CoreDataComponents.ANCESTRAL_COMPONENT_DURABILITY, true);
                    offHand.shrink(1);
                }
            }
        }
        return super.use(pLevel, pPlayer, pUsedHand);
    }

    @Override
    public int getEnchantmentValue() {
        return 1;
    }

    @Override
    public boolean isFoil(ItemStack pStack) {
        return Boolean.TRUE.equals(pStack.get(CoreDataComponents.ANCESTRAL_COMPONENT_DURABILITY));
    }
}
