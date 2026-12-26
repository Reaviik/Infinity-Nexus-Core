package com.Infinity.Nexus.Core.renderer;

import com.Infinity.Nexus.Core.items.ModItems;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.stream.Collectors;

public class RenderScreenTooltips {

    public static void renderComponentSlotTooltip(GuiGraphicsExtractor guiGraphicsExtractor, Identifier texture, int x, int y, int uOffset, int vOffset, int uWidth, int vHeight) {
        guiGraphicsExtractor.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, (float)uOffset, (float)vOffset, uWidth, vHeight, uWidth, vHeight, 256, 256);
    }

    public static void renderComponentSlotTooltip(GuiGraphicsExtractor guiGraphicsExtractor, Identifier texture, int x, int y, int uOffset, int vOffset, int uWidth, int vHeight, int imgWidthSize, int imgHeightSize) {
        guiGraphicsExtractor.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, (float)uOffset, (float)vOffset, uWidth, vHeight, uWidth, vHeight, imgWidthSize, imgHeightSize);
    }

    public static void renderUpgradeSlotTooltipAndItems(Font font, GuiGraphicsExtractor guiGraphicsExtractor, int mouseX, int mouseY, int x, int y) {
        // Converte Component para FormattedCharSequence e depois para ClientTooltipComponent
        List<ClientTooltipComponent> tooltipLines = List.of(
                ClientTooltipComponent.create(Component.translatable("tooltip.infinity_nexus_core.upgrades").getVisualOrderText())
        );

        guiGraphicsExtractor.tooltip(
                font,
                tooltipLines,
                mouseX - x,
                mouseY - y,
                DefaultTooltipPositioner.INSTANCE,
                null,
                false
        );

        int upgradePos = 7;
        List<ItemStack> upgradeList = List.of(
                new ItemStack(ModItems.SPEED_UPGRADE.get(), 1),
                new ItemStack(ModItems.STRENGTH_UPGRADE.get(), 1),
                new ItemStack(ModItems.MUFFLER_UPGRADE.get(), 1),
                new ItemStack(ModItems.PUSHER_UPGRADE.get(), 1)
        );

        for (ItemStack itemStack : upgradeList) {
            guiGraphicsExtractor.fakeItem(itemStack, (mouseX - x) + upgradePos, mouseY - y);
            upgradePos += 16;
        }
    }

    public static void renderComponentSlotTooltipAndItems(Font font, GuiGraphicsExtractor guiGraphicsExtractor, int mouseX, int mouseY, int x, int y) {
        List<ClientTooltipComponent> tooltipLines = List.of(
                ClientTooltipComponent.create(Component.translatable("tooltip.infinity_nexus_core.component").getVisualOrderText())
        );

        guiGraphicsExtractor.tooltip(
                font,
                tooltipLines,
                mouseX - x,
                mouseY - y,
                DefaultTooltipPositioner.INSTANCE,
                null,
                false
        );

        int componentPos = 7;
        List<ItemStack> upgradeList = List.of(
                new ItemStack(ModItems.REDSTONE_COMPONENT.get(), 1),
                new ItemStack(ModItems.BASIC_COMPONENT.get(), 1),
                new ItemStack(ModItems.REINFORCED_COMPONENT.get(), 1),
                new ItemStack(ModItems.LOGIC_COMPONENT.get(), 1),
                new ItemStack(ModItems.ADVANCED_COMPONENT.get(), 1),
                new ItemStack(ModItems.REFINED_COMPONENT.get(), 1),
                new ItemStack(ModItems.INTEGRAL_COMPONENT.get(), 1),
                new ItemStack(ModItems.INFINITY_COMPONENT.get(), 1),
                new ItemStack(ModItems.ANCESTRAL_COMPONENT.get(), 1)
        );

        for (ItemStack itemStack : upgradeList) {
            guiGraphicsExtractor.fakeItem(itemStack, (mouseX - x) + componentPos, mouseY - y);
            componentPos += 16;
        }
    }

    public static void renderLinkToolSlotTooltipAndItem(Font font, GuiGraphicsExtractor guiGraphicsExtractor, int mouseX, int mouseY, int x, int y) {
        List<ClientTooltipComponent> tooltipLines = List.of(
                ClientTooltipComponent.create(Component.translatable("tooltip.infinity_nexus_core.linking").getVisualOrderText())
        );

        guiGraphicsExtractor.tooltip(
                font,
                tooltipLines,
                mouseX - x,
                mouseY - y,
                DefaultTooltipPositioner.INSTANCE,
                null,
                false
        );

        int upgradePos = 7;
        List<ItemStack> upgradeList = List.of(
                new ItemStack(ModItems.SPEED_UPGRADE.get(), 1),
                new ItemStack(ModItems.STRENGTH_UPGRADE.get(), 1),
                new ItemStack(ModItems.MUFFLER_UPGRADE.get(), 1),
                new ItemStack(ModItems.PUSHER_UPGRADE.get(), 1)
        );

        for (ItemStack itemStack : upgradeList) {
            guiGraphicsExtractor.fakeItem(itemStack, (mouseX - x) + upgradePos, mouseY - y);
            upgradePos += 16;
        }
    }

    public static void renderTooltipArea(Font font, GuiGraphicsExtractor guiGraphicsExtractor, List<Component> componentsTooltip, int mouseX, int mouseY, int x, int y) {
        // Converte a lista de Component para ClientTooltipComponent
        List<ClientTooltipComponent> tooltipLines = componentsTooltip.stream()
                .map(component -> ClientTooltipComponent.create(component.getVisualOrderText()))
                .collect(Collectors.toList());

        guiGraphicsExtractor.tooltip(
                font,
                tooltipLines,
                mouseX - x,
                mouseY - y,
                DefaultTooltipPositioner.INSTANCE,
                null,
                false
        );
    }
}