package com.Infinity.Nexus.Core.items.custom;

import com.Infinity.Nexus.Core.component.CoreDataComponents;
import com.Infinity.Nexus.Core.items.ModItems;
import com.Infinity.Nexus.Core.utils.ModUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

public class ComponentItem extends Item {
    private final String durability;

    public ComponentItem(Properties pProperties, String durability) {
        super(pProperties);
        this.durability = durability;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> tooltipAdder, TooltipFlag flag) {
        if (Minecraft.getInstance().hasShiftDown()) {
            tooltipAdder.accept(Component.literal("§eLevel: §9" + ModUtils.getComponentLevel(stack)));
            if (stack.getItem() == ModItems.ANCESTRAL_COMPONENT.get()) {
                tooltipAdder.accept(Component.literal("§2Uses:" + (stack.has(CoreDataComponents.ANCESTRAL_COMPONENT_DURABILITY)?
                        " §5∞ " : " ") + "§e" + (stack.has(CoreDataComponents.ANCESTRAL_COMPONENT_USES) ? stack.get(CoreDataComponents.ANCESTRAL_COMPONENT_USES).intValue() : 1)));
                tooltipAdder.accept(Component.translatable("tooltip.infinity_nexus_core.infinity_ancestral_component"));
            } else {
                tooltipAdder.accept(Component.literal(durability));
            }
            tooltipAdder.accept(Component.translatable("tooltip.infinity_nexus_core.component_install"));
            super.appendHoverText(stack, context, tooltipDisplay, tooltipAdder, flag);
        }else {
            tooltipAdder.accept(Component.translatable("tooltip.infinity_nexus_core.pressShift"));
        }
        super.appendHoverText(stack, context, tooltipDisplay, tooltipAdder, flag);
    }

    @Override
    public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
        return true;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if(!level.isClientSide()){
            ItemStack mainHand = player.getMainHandItem();
            ItemStack offHand = player.getOffhandItem();

            if(mainHand.getItem().equals(ModItems.ANCESTRAL_COMPONENT.get()) && !mainHand.getOrDefault(CoreDataComponents.ANCESTRAL_COMPONENT_DURABILITY, false)){
                if(offHand.getItem().equals(ModItems.INFINITY_COMPONENT.get())){
                    player.getMainHandItem().setDamageValue(0);
                    mainHand.set(CoreDataComponents.ANCESTRAL_COMPONENT_DURABILITY, true);
                    offHand.shrink(1);
                }
            }
        }
        return super.use(level, player, hand);
    }

    @Override
    public int getEnchantmentLevel(ItemInstance stack, Holder<Enchantment> enchantment) {
        return 1;
    }

    @Override
    public boolean isFoil(ItemStack pStack) {
        return Boolean.TRUE.equals(pStack.get(CoreDataComponents.ANCESTRAL_COMPONENT_DURABILITY));
    }
}
