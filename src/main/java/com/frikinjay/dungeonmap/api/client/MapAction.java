package com.frikinjay.dungeonmap.api.client;

import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/**
 * An entry in the world map's right-click menu.
 * <pre>{@code
 * DungeonMapClientApi.addAction(new MapAction() {
 *     public Component label(MapView view, int x, int z) { return Component.literal("Mark as Danger"); }
 *     public void run(MapView view, int x, int z) { Danger.mark(view.dimension(), x, z); }
 * });
 * }</pre>
 */
public interface MapAction {

    /**
     * The menu text for this spot, or null to leave the action out here.
     */
    @Nullable
    Component label(MapView view, int blockX, int blockZ);

    void run(MapView view, int blockX, int blockZ);

    /**
     * Lower orders come first. Dungeon Map's own entries use 0 to 100.
     */
    default int order() {
        return 500;
    }
}
