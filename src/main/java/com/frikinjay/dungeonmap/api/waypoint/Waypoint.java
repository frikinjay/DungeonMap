package com.frikinjay.dungeonmap.api.waypoint;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;

import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

/**
 * One saved place. Waypoints are immutable; change one with the {@code with*} methods and hand the copy to
 * {@link WaypointService#update(Waypoint)}.
 * <pre>{@code
 * Waypoint home = Waypoint.create("Home", player.blockPosition(), player.level().dimension())
 *         .withColor(0x4FC3F7)
 *         .withGroup("Bases");
 * DungeonMapClientApi.waypoints().add(home);
 * }</pre>
 *
 * @param id        stable id, also used to update or remove it
 * @param name      shown on the map and in the world
 * @param symbol    one or two characters drawn inside the icon; empty uses the first letter of the name
 * @param color     RGB colour of the icon
 * @param pos       the block it points at
 * @param dimension the dimension it lives in
 * @param kind      what made it, which decides its icon and how it behaves
 * @param visible   whether it shows on maps and in the world (it stays in the list either way)
 * @param group     a folder name for the list, empty for none
 * @param created   when it was made, in epoch millis
 */
public record Waypoint(UUID id, String name, String symbol, int color, BlockPos pos, ResourceKey<Level> dimension,
                       Kind kind, boolean visible, String group, long created) {

    public static final int MAX_NAME = 48;
    public static final int MAX_GROUP = 32;

    public Waypoint {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(pos, "pos");
        Objects.requireNonNull(dimension, "dimension");
        name = clip(name == null || name.isBlank() ? "Waypoint" : name.strip(), MAX_NAME);
        symbol = symbol == null ? "" : clip(symbol.strip(), 2);
        group = group == null ? "" : clip(group.strip(), MAX_GROUP);
        color &= 0xFFFFFF;
        kind = kind == null ? Kind.NORMAL : kind;
    }

    public static Waypoint create(String name, BlockPos pos, ResourceKey<Level> dimension) {
        return new Waypoint(UUID.randomUUID(), name, "", Palette.pick(name), pos.immutable(), dimension, Kind.NORMAL, true, "",
                System.currentTimeMillis());
    }

    /**
     * The characters drawn inside the icon.
     */
    public String initials() {
        if (!symbol.isEmpty()) return symbol;
        int cp = name.codePointAt(0);
        return new String(Character.toChars(Character.toUpperCase(cp)));
    }

    public Waypoint withName(String value) {
        return new Waypoint(id, value, symbol, color, pos, dimension, kind, visible, group, created);
    }

    public Waypoint withSymbol(String value) {
        return new Waypoint(id, name, value, color, pos, dimension, kind, visible, group, created);
    }

    public Waypoint withColor(int value) {
        return new Waypoint(id, name, symbol, value, pos, dimension, kind, visible, group, created);
    }

    public Waypoint withPos(BlockPos value) {
        return new Waypoint(id, name, symbol, color, value.immutable(), dimension, kind, visible, group, created);
    }

    public Waypoint withDimension(ResourceKey<Level> value) {
        return new Waypoint(id, name, symbol, color, pos, value, kind, visible, group, created);
    }

    public Waypoint withKind(Kind value) {
        return new Waypoint(id, name, symbol, color, pos, dimension, value, visible, group, created);
    }

    public Waypoint withVisible(boolean value) {
        return new Waypoint(id, name, symbol, color, pos, dimension, kind, value, group, created);
    }

    public Waypoint withGroup(String value) {
        return new Waypoint(id, name, symbol, color, pos, dimension, kind, visible, value, created);
    }

    public static ResourceKey<Level> dimension(String id) {
        Identifier rl = Identifier.tryParse(id.toLowerCase(Locale.ROOT));
        return ResourceKey.create(Registries.DIMENSION, rl == null ? Level.OVERWORLD.identifier() : rl);
    }

    private static String clip(String s, int max) {
        return s.length() <= max ? s : s.substring(0, s.offsetByCodePoints(0, Math.min(max, s.codePointCount(0, s.length()))));
    }

    /**
     * What a waypoint is for.
     */
    public enum Kind {
        /** Made by the player. */
        NORMAL,
        /** Removed once the player gets close. */
        TEMPORARY,
        /** Placed where the player died. */
        DEATH,
        /** Added from a link someone shared in chat. */
        SHARED
    }

    /**
     * The colours new waypoints get, picked from the name so the same name always gets the same colour.
     */
    public static final class Palette {
        public static final int[] COLORS = {0xF2C744, 0x4FC3F7, 0x7BD88F, 0xF2994A, 0xE06C9F, 0xB39DDB, 0x5EE0C8, 0xEF5350,
                0xFFFFFF, 0xA1887F};

        private Palette() {}

        public static int pick(String name) {
            return COLORS[Math.floorMod(name == null ? 0 : name.hashCode(), COLORS.length)];
        }
    }
}
