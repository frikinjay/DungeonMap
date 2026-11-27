package com.frikinjay.dungeonmap.api.client;

import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/**
 * A mode for the world map that turns dragging into selecting chunks, like Dungeon Claims' claim mode. The player
 * toggles it with its key or the footer prompt; while it's on, a left drag and a right drag each select a rectangle of
 * chunks and hand it to {@link #apply}, and the map pans with the middle mouse button or the arrow keys.
 * <pre>{@code
 * DungeonMapClientApi.addTool(new MapTool() {
 *     public String id() { return "mymod:zones"; }
 *     public Component label() { return Component.literal("Zones"); }
 *     public int key() { return InputConstants.KEY_Z; }
 *     public void apply(MapView view, int x0, int z0, int x1, int z1, int button) { Zones.mark(view.dimension(), x0, z0, x1, z1); }
 * });
 * }</pre>
 */
public interface MapTool {

    String id();

    /**
     * The name in the footer prompt and the mode banner.
     */
    Component label();

    /**
     * Key (an InputConstants.KEY_* code) that toggles the tool on the map screen, or -1 for none.
     */
    int key();

    /**
     * Whether the tool can be used right now (for example only when the server runs your mod).
     */
    default boolean available() {
        return true;
    }

    /**
     * What a left drag does, shown in the banner; null when the left button does nothing.
     */
    @Nullable
    default Component leftAction() {
        return null;
    }

    /**
     * What a right drag does, shown in the banner; null when the right button does nothing.
     */
    @Nullable
    default Component rightAction() {
        return null;
    }

    /**
     * Colour (RGB) of the selection rectangle for a button: 0 left, 1 right.
     */
    default int selectionColor(int button) {
        return button == 0 ? 0x7BD88F : 0xE0473C;
    }

    /**
     * The player finished selecting chunks {@code x0..x1} by {@code z0..z1} (inclusive, x0 <= x1, z0 <= z1) with
     * {@code button} (0 left, 1 right) in the map's dimension.
     */
    void apply(MapView view, int x0, int z0, int x1, int z1, int button);
}
