package com.taczvr.forge.client.event;

import com.taczvr.forge.eventbus.api.Event;
import net.minecraft.client.gui.GuiGraphics;

public class RenderGuiEvent extends Event {
    private final GuiGraphics guiGraphics;
    private final float partialTick;

    public RenderGuiEvent(GuiGraphics guiGraphics, float partialTick) {
        this.guiGraphics = guiGraphics;
        this.partialTick = partialTick;
    }

    public GuiGraphics getGuiGraphics() {
        return this.guiGraphics;
    }

    public float getPartialTick() {
        return this.partialTick;
    }

    /**
     * The HUD is drawn.
     */
    public static class Post extends RenderGuiEvent {
        public Post(GuiGraphics guiGraphics, float partialTick) {
            super(guiGraphics, partialTick);
        }
    }
}
