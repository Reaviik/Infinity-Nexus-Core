package com.Infinity.Nexus.Core.slots;

import com.Infinity.Nexus.Core.itemStackHandler.RestrictedItemStackHandler;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import org.jetbrains.annotations.NotNull;

public class FuelSlot extends RestrictiveSlot {
    public FuelSlot(RestrictedItemStackHandler itemHandler, int index, int xPosition, int yPosition) {
        super(itemHandler, index, xPosition, yPosition, 64);
    }
    @Override
    public boolean mayPlace(@NotNull ItemStack stack) {
        return stack.getBurnTime(RecipeType.SMELTING) > 0;
    }
}