package com.taczvr.forge.client.event;

import com.mojang.blaze3d.vertex.PoseStack;
import com.taczvr.forge.eventbus.api.Event;
import net.minecraft.client.Camera;

/**
 * A point while the level is drawn, once per eye in VR. The pose stack is the level's: the camera's rotation is on it,
 * its position isn't.
 */
public class RenderLevelStageEvent extends Event {
    public enum Stage {
        AFTER_ENTITIES,
        /**
         * Forge sends it right after the translucent blocks, here the particles are drawn as well.
         */
        AFTER_TRANSLUCENT_BLOCKS,
        /**
         * The level is done, the hand isn't drawn yet.
         */
        AFTER_LEVEL
    }

    private final Stage stage;
    private final PoseStack poseStack;
    private final float partialTick;
    private final Camera camera;

    public RenderLevelStageEvent(Stage stage, PoseStack poseStack, float partialTick, Camera camera) {
        this.stage = stage;
        this.poseStack = poseStack;
        this.partialTick = partialTick;
        this.camera = camera;
    }

    public Stage getStage() {
        return this.stage;
    }

    public PoseStack getPoseStack() {
        return this.poseStack;
    }

    public float getPartialTick() {
        return this.partialTick;
    }

    public Camera getCamera() {
        return this.camera;
    }
}
