package com.Infinity.Nexus.Core.items.custom;

import com.Infinity.Nexus.Core.component.CoreDataComponents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;

import java.util.function.Consumer;

public class LinkingTool extends Item {
    public LinkingTool(Properties pProperties) {
        super(pProperties);
    }


    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> tooltipAdder, TooltipFlag flag) {if (Minecraft.getInstance().hasShiftDown()) {
        tooltipAdder.accept(Component.literal("***WIPE***"));
        tooltipAdder.accept(Component.translatable("tooltip.infinity_nexus_core.linking_tool"));
    } else {
        tooltipAdder.accept(Component.translatable("tooltip.infinity_nexus_core.pressShift"));
    }
        super.appendHoverText(stack, context, tooltipDisplay, tooltipAdder, flag);
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Player player = context.getPlayer();
        if (!(Minecraft.getInstance().hasShiftDown())){
            return super.onItemUseFirst(stack, context);
        }
        if (player != null && !context.getLevel().isClientSide()) {
            int x = context.getClickedPos().getX();
            int y = context.getClickedPos().getY();
            int z = context.getClickedPos().getZ();
            MutableComponent message = Component.literal("X: " + x + ", Y: " + y + ", Z: " + z);
            player.getMainHandItem().set(DataComponents.ITEM_NAME, Component.literal("w=0,x=" + x + ",y=" + y + ",z=" + z));
            player.getMainHandItem().set(CoreDataComponents.LINKINGTOOL_COORDS, context.getClickedPos());
            player.sendSystemMessage(message);
        }
        return super.onItemUseFirst(stack, context);
    }
}
