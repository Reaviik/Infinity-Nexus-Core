package com.Infinity.Nexus.Core.renderer.area;

import net.minecraft.core.BlockPos;

/**
 * Interface que define os métodos necessários para que um BlockEntity possa ser renderizado com área
 */
public interface AreaRenderable {
    
    /**
     * Verifica se a área deve ser mostrada
     * @return true se a área deve ser renderizada
     */
    boolean shouldShowArea();
    
    /**
     * Obtém a posição mínima da área (canto inferior esquerdo)
     * @return BlockPos representando o canto mínimo da área
     */
    BlockPos getAreaMin();
    
    /**
     * Obtém a posição máxima da área (canto superior direito)
     * @return BlockPos representando o canto máximo da área
     */
    BlockPos getAreaMax();
    
    /**
     * Obtém a cor da área de renderização (RGBA)
     * @return array de 4 floats representando RGBA (0.0f a 1.0f)
     */
    default float[] getAreaColor() {
        return new float[]{0.0f, 1.0f, 0.0f, 1.0f}; // Verde por padrão
    }
    
    /**
     * Obtém a espessura das linhas da área
     * @return espessura das linhas (padrão: 1.0f)
     */
    default float getLineWidth() {
        return 1.0f;
    }
} 