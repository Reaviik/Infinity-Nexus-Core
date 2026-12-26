package com.Infinity.Nexus.Core.slots;

import com.Infinity.Nexus.Core.itemStackHandler.RestrictedItemStackHandler;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import org.jetbrains.annotations.NotNull;

public class SwordSlot extends RestrictiveSlot {
    public SwordSlot(RestrictedItemStackHandler itemHandler, int index, int xPosition, int yPosition) {
        super(itemHandler, index, xPosition, yPosition, 1);
    }
    @Override
    public boolean mayPlace(@NotNull ItemStack stack) {
        return stack.getItem() instanceof SwordItem;
    }
}