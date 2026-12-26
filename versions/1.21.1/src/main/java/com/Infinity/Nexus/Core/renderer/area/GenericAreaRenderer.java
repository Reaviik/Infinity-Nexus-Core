package com.Infinity.Nexus.Core.renderer.area;

import com.Infinity.Nexus.Core.InfinityNexusCore;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * Renderizador genérico para áreas de BlockEntities que implementam AreaRenderable
 */
@EventBusSubscriber(modid = InfinityNexusCore.MOD_ID, value = Dist.CLIENT)
public class GenericAreaRenderer {
    
    private static final int CHUNK_RADIUS = 16; // 16 chunks de raio
    private static final List<Class<? extends BlockEntity>> REGISTERED_ENTITIES = new ArrayList<>();
    
    /**
     * Registra uma classe de BlockEntity para renderização de área
     * @param entityClass classe do BlockEntity que implementa AreaRenderable
     */
    public static void registerEntityForAreaRendering(Class<? extends BlockEntity> entityClass) {
        if (!REGISTERED_ENTITIES.contains(entityClass)) {
            REGISTERED_ENTITIES.add(entityClass);
        }
    }
    
    /**
     * Remove o registro de uma classe de BlockEntity
     * @param entityClass classe do BlockEntity a ser removida
     */
    public static void unregisterEntityForAreaRendering(Class<? extends BlockEntity> entityClass) {
        REGISTERED_ENTITIES.remove(entityClass);
    }
    
    @SubscribeEvent
    public static void onRenderWorld(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRIPWIRE_BLOCKS) return;

        Minecraft mc = Minecraft.getInstance();
        ClientLevel clientLevel = mc.level;
        if (clientLevel == null || mc.player == null) return;

        BlockPos playerPos = mc.player.blockPosition();
        int playerChunkX = playerPos.getX() >> 4;
        int playerChunkZ = playerPos.getZ() >> 4;

        PoseStack poseStack = event.getPoseStack();
        double camX = mc.gameRenderer.getMainCamera().getPosition().x;
        double camY = mc.gameRenderer.getMainCamera().getPosition().y;
        double camZ = mc.gameRenderer.getMainCamera().getPosition().z;

        VertexConsumer consumer = mc.renderBuffers().bufferSource().getBuffer(RenderType.lines());

        for (int dx = -CHUNK_RADIUS; dx <= CHUNK_RADIUS; dx++) {
            for (int dz = -CHUNK_RADIUS; dz <= CHUNK_RADIUS; dz++) {
                int chunkX = playerChunkX + dx;
                int chunkZ = playerChunkZ + dz;
                LevelChunk chunk = clientLevel.getChunkSource().getChunk(chunkX, chunkZ, false);
                if (chunk == null) continue;
                
                for (BlockEntity be : chunk.getBlockEntities().values()) {
                    if (be instanceof AreaRenderable areaRenderable && areaRenderable.shouldShowArea()) {
                        renderArea(poseStack, consumer, areaRenderable, camX, camY, camZ);
                    }
                }
            }
        }

        // Finaliza o desenho das linhas
        mc.renderBuffers().bufferSource().endBatch(RenderType.lines());
    }
    
    /**
     * Renderiza a área de um BlockEntity específico
     * @param poseStack PoseStack para transformações
     * @param consumer VertexConsumer para desenho
     * @param areaRenderable BlockEntity que implementa AreaRenderable
     * @param camX posição X da câmera
     * @param camY posição Y da câmera
     * @param camZ posição Z da câmera
     */
    private static void renderArea(PoseStack poseStack, VertexConsumer consumer, 
                                 AreaRenderable areaRenderable, double camX, double camY, double camZ) {
        BlockPos min = areaRenderable.getAreaMin();
        BlockPos max = areaRenderable.getAreaMax();
        AABB box = new AABB(
            min.getX(), min.getY(), min.getZ(),
            max.getX() + 1, max.getY() + 1, max.getZ() + 1
        );

        float[] color = areaRenderable.getAreaColor();
        
        poseStack.pushPose();
        poseStack.translate(-camX, -camY, -camZ);

        LevelRenderer.renderLineBox(
            poseStack,
            consumer,
            box,
            color[0], color[1], color[2], color[3]
        );

        poseStack.popPose();
    }
} 