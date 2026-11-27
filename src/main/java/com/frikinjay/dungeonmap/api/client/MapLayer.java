package com.frikinjay.dungeonmap.api.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * Something drawn over the world map's terrain, below waypoints and pins: claims, zones, routes. Drawing is
 * clipped to the map area already.
 * <pre>{@code
 * DungeonMapClientApi.addLayer("mymod:zones", new MapLayer() {
 *     public void render(GuiGraphicsExtractor g, MapView view) {
 *         for (Zone z : Zones.visible(view.dimension()))
 *             g.fill((int) view.toScreenX(z.minX()), (int) view.toScreenY(z.minZ()),
 *                    (int) view.toScreenX(z.maxX()), (int) view.toScreenY(z.maxZ()), 0x403070FF);
 *     }
 * });
 * }</pre>
 */
public interface MapLayer {

    void render(GuiGraphicsExtractor graphics, MapView view);

    /**
     * Lines to add to the info panel for the block under the cursor.
     */
    default void describe(MapView view, int blockX, int blockZ, List<Component> lines) {
    }

    /**
     * Lower orders draw first.
     */
    default int order() {
        return 0;
    }
}
