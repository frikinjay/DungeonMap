package com.frikinjay.dungeonmap.api.client;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import java.util.UUID;

/**
 * A player the server shares beyond render distance.
 *
 * @param seen client game time the position arrived, for fading out stale ones
 */
public record TrackedPlayer(UUID id, String name, double x, double y, double z, ResourceKey<Level> dimension, long seen) {
}
