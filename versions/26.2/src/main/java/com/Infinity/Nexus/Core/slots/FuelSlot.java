package com.Infinity.Nexus.Core.slots;

import com.Infinity.Nexus.Core.itemStackHandler.RestrictedItemStackHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.transfer.IndexModifier;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.jetbrains.annotations.NotNull;

public class FuelSlot extends RestrictiveSlot {
    private final Level level;

    public FuelSlot(RestrictedItemStackHandler itemHandler, int index, int xPosition, int yPosition, Level level) {
        super(itemHandler, index, xPosition, yPosition, 64);
        this.level = level;
    }

    @Override
    public boolean mayPlace(@NotNull ItemStack stack) {
        return stack.getBurnTime(RecipeType.SMELTING, this.level.fuelValues()) > 0;
    }
}
