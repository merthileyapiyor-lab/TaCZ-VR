package com.taczvr.forge.event;

import cn.sh1rocu.tacz.api.LogicalSide;
import com.taczvr.forge.eventbus.api.Event;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class TickEvent extends Event {
    public enum Phase {
        START,
        END
    }

    public final LogicalSide side;
    public final Phase phase;

    public TickEvent(LogicalSide side, Phase phase) {
        this.side = side;
        this.phase = phase;
    }

    public static class ServerTickEvent extends TickEvent {
        public ServerTickEvent(Phase phase) {
            super(LogicalSide.SERVER, phase);
        }
    }

    public static class ClientTickEvent extends TickEvent {
        public ClientTickEvent(Phase phase) {
            super(LogicalSide.CLIENT, phase);
        }
    }

    /**
     * Only sent for server levels here.
     */
    public static class LevelTickEvent extends TickEvent {
        public final Level level;

        public LevelTickEvent(Phase phase, Level level) {
            super(level.isClientSide() ? LogicalSide.CLIENT : LogicalSide.SERVER, phase);
            this.level = level;
        }
    }

    public static class PlayerTickEvent extends TickEvent {
        public final Player player;

        public PlayerTickEvent(Phase phase, Player player) {
            super(player.level().isClientSide() ? LogicalSide.CLIENT : LogicalSide.SERVER, phase);
            this.player = player;
        }
    }
}
