package com.Infinity.Nexus.Core.items.custom;

import com.Infinity.Nexus.Core.component.CoreDataComponents;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;

import java.util.List;

public class LinkingTool extends Item {
    public LinkingTool(Properties pProperties) {
        super(pProperties);
    }


    @Override
    public void appendHoverText(ItemStack stack, TooltipContext tooltip, List<Component> components, TooltipFlag flag) {
        if (Screen.hasShiftDown()) {
            components.add(Component.translatable("tooltip.infinity_nexus_core.linking_tool"));
        } else {
            components.add(Component.translatable("tooltip.infinity_nexus_core.pressShift"));
        }
        super.appendHoverText(stack, tooltip, components, flag);
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Player player = context.getPlayer();
        if (player != null && !context.getLevel().isClientSide) {
            int x = context.getClickedPos().getX();
            int y = context.getClickedPos().getY();
            int z = context.getClickedPos().getZ();
            MutableComponent message = Component.literal("§b[§aClick to Copy Coordinates§b]");
            Style style = Style.EMPTY.withClickEvent(new ClickEvent(ClickEvent.Action.COPY_TO_CLIPBOARD, Component.literal("w=0,x=" + x + ",y=" + y + ",z=" + z).getString()));
            message.withStyle(style);
            player.getMainHandItem().set(DataComponents.ITEM_NAME, Component.literal("w=0,x=" + x + ",y=" + y + ",z=" + z));
            player.getMainHandItem().set(CoreDataComponents.LINKINGTOOL_COORDS, context.getClickedPos());
            player.sendSystemMessage(message);
        }
        return super.onItemUseFirst(stack, context);
    }
}
