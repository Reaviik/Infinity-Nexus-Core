package com.Infinity.Nexus.Core.fluid;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.environment.FogEnvironment;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidType;
import org.joml.Vector4f;

import javax.annotation.Nullable;

/**
 * Basic implementation of {@link FluidType} that supports specifying still and flowing textures in the constructor.
 *
 * @author Choonster (<a href="https://github.com/Choonster-Minecraft-Mods/TestMod3/blob/1.19.x/LICENSE.txt">MIT License</a>)
 * Change by: Kaupenjoe
 * Updated to use IClientFluidTypeExtensions
 */
public class BaseFluidType extends FluidType {
    private final Identifier stillTexture;
    private final Identifier flowingTexture;
    private final Identifier overlayTexture;
    private final int tintColor;
    private final Vector4f fogColor;
    private final float fogStart;
    private final float fogEnd;

    public BaseFluidType(final Identifier stillTexture, final Identifier flowingTexture,
                         final Identifier overlayTexture, final int tintColor,
                         final Vector4f fogColor, final Properties properties) {
        this(stillTexture, flowingTexture, overlayTexture, tintColor, fogColor, 1.0f, 6.0f, properties);
    }

    public BaseFluidType(final Identifier stillTexture, final Identifier flowingTexture,
                         final Identifier overlayTexture, final int tintColor,
                         final Vector4f fogColor, float fogStart, float fogEnd,
                         final Properties properties) {
        super(properties);
        this.stillTexture = stillTexture;
        this.flowingTexture = flowingTexture;
        this.overlayTexture = overlayTexture;
        this.tintColor = tintColor;
        this.fogColor = fogColor;
        this.fogStart = fogStart;
        this.fogEnd = fogEnd;
    }

    public IClientFluidTypeExtensions getClientFluidTypeExtensions() {
        return new IClientFluidTypeExtensions() {
            @Override
            public Identifier getRenderOverlayTexture(Minecraft mc) {
                return overlayTexture;
            }

            @Override
            public void modifyFogColor(Camera camera, float partialTick, ClientLevel level,
                                       int renderDistance, float darkenWorldAmount,
                                       Vector4f fluidFogColor) {
                // Modifica a cor do fog com a cor especificada
                if (fogColor != null) {
                    fluidFogColor.set(fogColor);
                }
            }

            @Override
            public void modifyFogRender(Camera camera, FogEnvironment environment,
                                        float renderDistance, float partialTick,
                                        FogData fogData) {
                // Modifica os parâmetros do fog
                fogData.skyEnd = 0.1f;
            }
        };
    }

    // Método para compatibilidade com código que espera getStillTexture
    public Identifier getStillTexture() {
        return stillTexture;
    }

    // Método para compatibilidade com código que espera getFlowingTexture
    public Identifier getFlowingTexture() {
        return flowingTexture;
    }

    // Método para compatibilidade com código que espera getOverlayTexture
    public Identifier getOverlayTexture() {
        return overlayTexture;
    }

    // Método para compatibilidade com código que espera getTintColor
    public int getTintColor() {
        return tintColor;
    }
}