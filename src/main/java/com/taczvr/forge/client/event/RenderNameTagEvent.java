package com.taczvr.forge.client.event;

import com.taczvr.forge.eventbus.api.Event;
import net.minecraft.world.entity.Entity;

/**
 * Whether an entity's name is drawn above it. Only {@link Event.Result#DENY} does something here.
 */
public class RenderNameTagEvent extends Event {
    private final Entity entity;

    public RenderNameTagEvent(Entity entity) {
        this.entity = entity;
    }

    public Entity getEntity() {
        return this.entity;
    }
}
