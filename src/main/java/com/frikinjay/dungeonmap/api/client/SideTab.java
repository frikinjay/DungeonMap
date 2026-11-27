package com.frikinjay.dungeonmap.api.client;

import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

/**
 * A ribbon on the left edge of the world map, like the Quests ribbon Trailmark gets. Clicking it runs
 * {@link #open}, usually to open your own screen.
 *
 * @param id      unique id, for ordering and to replace your own tab
 * @param label   the ribbon text
 * @param color   ribbon colour (RGB); 0 uses the theme's ribbon colour
 * @param key     key name shown on the chip, such as "J", or empty; asked each time the ribbon is drawn
 * @param visible whether the ribbon shows right now
 * @param open    what clicking it does
 */
public record SideTab(String id, Component label, int color, Supplier<String> key, BooleanSupplier visible, Runnable open) {
}
