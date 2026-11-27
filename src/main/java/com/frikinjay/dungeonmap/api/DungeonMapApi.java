package com.frikinjay.dungeonmap.api;

import com.frikinjay.dungeonmap.server.MapServer;
import net.minecraft.server.level.ServerPlayer;

/**
 * Dungeon Map's server-side door. Everything that touches the screen, waypoints or markers is in
 * {@link com.frikinjay.dungeonmap.api.client.DungeonMapClientApi}.
 * <pre>{@code
 * DungeonMapApi.addAllies((a, b) -> MyParties.sameParty(a.getUUID(), b.getUUID()));
 * }</pre>
 * Check {@code isModLoaded("dungeonmap")} before touching this class when Dungeon Map is optional for you.
 */
public final class DungeonMapApi {

    /**
     * Bumped when something here changes in a way that matters to callers.
     */
    public static final int VERSION = 1;

    private DungeonMapApi() {}

    /**
     * Adds a rule for who counts as an ally when the server shares player positions with the "Allies" setting.
     * Call during mod init.
     */
    public static void addAllies(AllyProvider provider) {
        MapServer.addAllies(provider);
    }

    /**
     * Adds a veto for the "Allies" setting: when any of these says yes, {@code shown} isn't shared with
     * {@code viewer} even though they're allies (a party that turned location sharing off, say). Call during mod init.
     */
    public static void addHidden(AllyProvider hidden) {
        MapServer.addHidden(hidden);
    }

    /**
     * Whether Dungeon Map considers the two players allies right now.
     */
    public static boolean areAllies(ServerPlayer a, ServerPlayer b) {
        return MapServer.allies(a, b);
    }
}
