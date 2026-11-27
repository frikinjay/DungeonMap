package com.frikinjay.dungeonmap.api.waypoint;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

/**
 * The waypoints of the world the player is in. Changes are saved for you. Everything here belongs on the client
 * thread; the lists returned are snapshots you can keep.
 */
public interface WaypointService {

    /**
     * Whether a world is open, so there's somewhere to keep waypoints.
     */
    boolean isReady();

    List<Waypoint> all();

    List<Waypoint> in(ResourceKey<Level> dimension);

    @Nullable
    Waypoint get(UUID id);

    /**
     * Adds a waypoint, or replaces the one with the same id. Returns false when no world is open.
     */
    boolean add(Waypoint waypoint);

    boolean update(Waypoint waypoint);

    boolean remove(UUID id);

    /**
     * Bumps whenever anything changes, so you can rebuild caches only when needed.
     */
    int revision();

    void addListener(Listener listener);

    void removeListener(Listener listener);

    @FunctionalInterface
    interface Listener {
        /**
         * Something was added, changed or removed, or the world changed. Fired on the client thread.
         */
        void changed();
    }
}
