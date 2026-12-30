package com.taczvr.forge.eventbus.api;

import cn.sh1rocu.tacz.api.event.ICancellableEvent;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Calls the {@link SubscribeEvent} methods of the registered classes. An event can be any object: this package's own
 * {@link Event}s and TaCZ's, which come from TaCZ's Fabric callbacks. A listener for a class also gets its subclasses.
 */
public final class IEventBus {
    private record Listener(Class<?> type, EventPriority priority, boolean receiveCanceled, MethodHandle handle) {
    }

    private final List<Listener> listeners = new ArrayList<>();
    // per event class, who gets it, in order
    private final Map<Class<?>, Listener[]> byType = new ConcurrentHashMap<>();

    public synchronized void register(Class<?> listenerClass) {
        for (Method method : listenerClass.getMethods()) {
            SubscribeEvent subscribe = method.getAnnotation(SubscribeEvent.class);
            if (subscribe == null || method.getDeclaringClass() != listenerClass) {
                continue;
            }
            if (method.getParameterCount() != 1) {
                throw new IllegalArgumentException(method + " needs exactly one parameter, the event");
            }
            try {
                MethodHandle handle = MethodHandles.publicLookup().unreflect(method)
                        .asType(MethodType.methodType(void.class, Object.class));
                this.listeners.add(new Listener(method.getParameterTypes()[0], subscribe.priority(), subscribe.receiveCanceled(), handle));
            } catch (IllegalAccessException e) {
                throw new IllegalArgumentException(method + " has to be public, in a public class", e);
            }
        }
        // stable: same priority stays in the order they were registered in
        this.listeners.sort(Comparator.comparing(Listener::priority));
        this.byType.clear();
    }

    private synchronized Listener[] listenersFor(Class<?> eventClass) {
        return this.byType.computeIfAbsent(eventClass, type -> this.listeners.stream()
                .filter(listener -> listener.type().isAssignableFrom(type)).toArray(Listener[]::new));
    }

    /**
     * @return whether the event was canceled
     */
    public boolean post(Object event) {
        Listener[] found = this.byType.get(event.getClass());
        if (found == null) {
            found = listenersFor(event.getClass());
        }
        for (Listener listener : found) {
            if (listener.receiveCanceled() || !isCanceled(event)) {
                try {
                    listener.handle().invokeExact(event);
                } catch (RuntimeException | Error e) {
                    throw e;
                } catch (Throwable t) {
                    throw new RuntimeException(t);
                }
            }
        }
        return isCanceled(event);
    }

    private static boolean isCanceled(Object event) {
        return event instanceof Event ours ? ours.isCanceled() : event instanceof ICancellableEvent tacz && tacz.isCanceled();
    }
}
