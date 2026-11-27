package com.frikinjay.dungeonmap.api;

import net.minecraft.server.level.ServerPlayer;

/**
 * Tells the server who counts as an ally for player tracking. Vanilla scoreboard teams are built in; party and
 * claim mods add their own. Any provider saying yes is enough. Called on the server thread.
 */
@FunctionalInterface
public interface AllyProvider {

    boolean allies(ServerPlayer a, ServerPlayer b);
}
