package com.taczvr.forge.eventbus.api;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a public static method with one parameter, the event, for {@link IEventBus#register}.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface SubscribeEvent {
    EventPriority priority() default EventPriority.NORMAL;

    /**
     * Also call it when a listener before it canceled the event.
     */
    boolean receiveCanceled() default false;
}
