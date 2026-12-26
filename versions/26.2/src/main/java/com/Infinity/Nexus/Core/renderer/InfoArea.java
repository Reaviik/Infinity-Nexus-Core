package com.Infinity.Nexus.Core.renderer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.state.gui.GuiRenderState;

public abstract class InfoArea extends GuiGraphicsExtractor {
    protected final ScreenRectangle area;

    protected InfoArea(Minecraft minecraft, GuiRenderState guiRenderState, ScreenRectangle area) {
        super(minecraft, guiRenderState, 0, 0);
        this.area = area;
    }

    protected InfoArea(Minecraft minecraft, GuiRenderState guiRenderState, int x, int y, int width, int height) {
        this(minecraft, guiRenderState, new ScreenRectangle(x, y, width, height));
    }

    public static void draw(GuiGraphicsExtractor transform) {
    }
}