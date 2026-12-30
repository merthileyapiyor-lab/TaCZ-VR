package com.taczvr.forge.client.event;

import com.taczvr.forge.eventbus.api.Event;

public class ClientPlayerNetworkEvent extends Event {
    /**
     * The client leaves a server or world.
     */
    public static class LoggingOut extends ClientPlayerNetworkEvent {
    }
}
