package com.frikinjay.dungeonmap.api.client;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.function.BooleanSupplier;
import java.util.function.Function;

/**
 * A page in the menu bar across the top of the map, like MAP and PARTY in the Dungeons II menu. Pages switch with
 * Q and E or a click. Any screen can draw the same bar with {@link MenuBar}, so moving between pages feels like one menu.
 *
 * @param id      unique id, such as {@code "mymod:journal"}
 * @param label   the tab text
 * @param order   sort order, lower first; the map itself is 0
 * @param visible whether the tab shows right now
 * @param open    builds the page's screen; it gets the screen to return to when the page is closed
 */
public record MenuTab(String id, Component label, int order, BooleanSupplier visible, Function<@Nullable Screen, Screen> open) {
}
