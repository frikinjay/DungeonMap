package com.frikinjay.dungeonmap.api.client;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

/**
 * Where the world map is looking, handed to layers and actions. Screen coordinates are GUI units, the same ones
 * {@code GuiGraphicsExtractor} uses.
 */
public interface MapView {

    ResourceKey<Level> dimension();

    /**
     * Screen units per block. Above 1 the map is zoomed in.
     */
    double scale();

    double centerX();

    double centerZ();

    /**
     * The map area on screen.
     */
    int left();

    int top();

    int width();

    int height();

    default double toScreenX(double worldX) {
        return left() + width() / 2.0 + (worldX - centerX()) * scale();
    }

    default double toScreenY(double worldZ) {
        return top() + height() / 2.0 + (worldZ - centerZ()) * scale();
    }

    default double toWorldX(double screenX) {
        return centerX() + (screenX - left() - width() / 2.0) / scale();
    }

    default double toWorldZ(double screenY) {
        return centerZ() + (screenY - top() - height() / 2.0) / scale();
    }

    default double minX() {
        return toWorldX(left());
    }

    default double maxX() {
        return toWorldX(left() + width());
    }

    default double minZ() {
        return toWorldZ(top());
    }

    default double maxZ() {
        return toWorldZ(top() + height());
    }

    /**
     * Whether terrain is painted on parchment right now, so overlays can pick fitting colours.
     */
    boolean parchment();

    /**
     * Seconds since the screen opened, for gentle animation.
     */
    float time();
}
