package com.taczvr.forge.eventbus.api;

/**
 * The order listeners are called in, highest first.
 */
public enum EventPriority {
    HIGHEST,
    HIGH,
    NORMAL,
    LOW,
    LOWEST
}
