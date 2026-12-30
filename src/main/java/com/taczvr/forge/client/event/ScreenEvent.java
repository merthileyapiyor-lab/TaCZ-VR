package com.taczvr.forge.client.event;

import com.taczvr.forge.eventbus.api.Event;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;

public class ScreenEvent extends Event {
    private final Screen screen;

    public ScreenEvent(Screen screen) {
        this.screen = screen;
    }

    public Screen getScreen() {
        return this.screen;
    }

    public static class Init extends ScreenEvent {
        public Init(Screen screen) {
            super(screen);
        }

        /**
         * A screen has put its widgets together.
         */
        public static class Post extends Init {
            public Post(Screen screen) {
                super(screen);
            }

            public void addListener(AbstractWidget widget) {
                Screens.getButtons(getScreen()).add(widget);
            }
        }
    }
}
