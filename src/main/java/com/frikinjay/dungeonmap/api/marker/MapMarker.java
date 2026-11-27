package com.frikinjay.dungeonmap.api.marker;

import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/**
 * A pin another mod puts on the map, the minimap integration and the in-world icons. Markers aren't saved; your
 * {@link MarkerProvider} hands them out each time they're needed.
 *
 * @param id       unique within your provider, used to keep hover and selection stable between frames
 * @param x        block x (fractions allowed)
 * @param y        block y, used for distance and in-world icons
 * @param z        block z
 * @param icon     the pin's shape
 * @param color    RGB colour of the pin
 * @param label    name shown on hover and in the world, or null for none
 * @param detail   second line on hover, or null
 * @param inWorld  whether the pin also shows as an icon in the world
 * @param priority higher pins draw on top and win when pins overlap
 */
public record MapMarker(String id, double x, double y, double z, Icon icon, int color, @Nullable Component label,
                        @Nullable Component detail, boolean inWorld, int priority) {

    public static MapMarker of(String id, double x, double y, double z, Icon icon, int color, @Nullable Component label) {
        return new MapMarker(id, x, y, z, icon, color, label, null, false, 0);
    }

    /**
     * The pin shapes, drawn as pixel art in the Dungeons style.
     */
    public enum Icon {
        /** Hollow diamond with an inner mark, like a point of interest. */
        DIAMOND,
        /** Solid diamond in the objective style, for quests and goals. */
        OBJECTIVE,
        /** Small round dot. */
        DOT,
        /** Flag on a pole. */
        FLAG,
        /** Skull, for danger or deaths. */
        SKULL,
        /** House, for homes and bases. */
        HOUSE,
        /** Star, for anything special. */
        STAR
    }
}
