package com.frikinjay.dungeonmap.api.marker;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

/**
 * Supplies markers for one dimension. Called on the client thread, at most a few times a second per view, so keep
 * it cheap but don't bother caching per frame.
 * <pre>{@code
 * DungeonMapClientApi.addMarkers("mymod:shrines", (dimension, out) -> {
 *     for (Shrine s : MyClientData.shrines(dimension))
 *         out.accept(MapMarker.of(s.id(), s.x(), s.y(), s.z(), MapMarker.Icon.STAR, 0xB39DDB, s.name()));
 * });
 * }</pre>
 */
@FunctionalInterface
public interface MarkerProvider {

    void collect(ResourceKey<Level> dimension, Consumer<MapMarker> out);
}
