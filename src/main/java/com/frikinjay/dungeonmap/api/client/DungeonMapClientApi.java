package com.frikinjay.dungeonmap.api.client;

import com.frikinjay.dungeonmap.api.marker.MapMarker;
import com.frikinjay.dungeonmap.api.marker.MarkerProvider;
import com.frikinjay.dungeonmap.api.waypoint.WaypointService;
import com.frikinjay.dungeonmap.client.MapClient;
import com.frikinjay.dungeonmap.client.MapRegistry;
import com.frikinjay.dungeonmap.client.data.Column;
import com.frikinjay.dungeonmap.client.data.MapWorld;
import com.frikinjay.dungeonmap.client.data.Region;
import com.frikinjay.dungeonmap.client.data.Sheet;
import com.frikinjay.dungeonmap.client.hud.MobIcons;
import com.frikinjay.dungeonmap.client.screen.WorldMapScreen;
import com.frikinjay.dungeonmap.config.MapConfig;
import com.frikinjay.dungeonmap.config.MapStyle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;

/**
 * Dungeon Map's client-side door: waypoints, markers, overlays, menu entries and the mapped terrain. Client thread
 * only. Guard calls with {@code isModLoaded("dungeonmap")} when Dungeon Map is optional for you, and keep them in
 * a class that only loads when it is.
 * <pre>{@code
 * DungeonMapClientApi.addMarkers("mymod:camps", (dim, out) ->
 *         Camps.inDimension(dim).forEach(c -> out.accept(MapMarker.of(c.id(), c.x(), c.y(), c.z(),
 *                 MapMarker.Icon.FLAG, 0xF2994A, c.name()))));
 * DungeonMapClientApi.addLayer("mymod:zones", new ZoneLayer());
 * DungeonMapClientApi.openMap(Level.OVERWORLD, 120, -340);
 * }</pre>
 */
public final class DungeonMapClientApi {

    private DungeonMapClientApi() {}

    /**
     * The waypoints of the world you're in.
     */
    public static WaypointService waypoints() {
        return MapClient.WAYPOINTS;
    }

    public static void addMarkers(String id, MarkerProvider provider) {
        MapRegistry.addMarkers(id, provider);
    }

    public static void removeMarkers(String id) {
        MapRegistry.removeMarkers(id);
    }

    /**
     * Every marker any mod supplies for {@code dimension}, quest markers included.
     */
    public static List<MapMarker> markers(ResourceKey<Level> dimension) {
        return MapRegistry.markers(dimension);
    }

    public static void addLayer(String id, MapLayer layer) {
        MapRegistry.addLayer(id, layer);
    }

    public static void removeLayer(String id) {
        MapRegistry.removeLayer(id);
    }

    public static void addAction(MapAction action) {
        MapRegistry.addAction(action);
    }

    public static void addSideTab(SideTab tab) {
        MapRegistry.addTab(tab);
    }

    /**
     * Adds a page to the menu bar across the top of the map. {@link MenuBar} draws the same bar on your page.
     */
    public static void addMenuTab(MenuTab tab) {
        MapRegistry.addMenuTab(tab);
    }

    public static void removeMenuTab(String id) {
        MapRegistry.removeMenuTab(id);
    }

    /**
     * Adds a chunk-selecting mode to the map, toggled with its key. See {@link MapTool}.
     */
    public static void addTool(MapTool tool) {
        MapRegistry.addTool(tool);
    }

    /**
     * Gives a mob an exact face icon from part of a texture, for mobs whose model Dungeon Map can't read a head from
     * (GeckoLib mobs, for example). Without this they get a portrait of the top of their body. A resource pack can do
     * the same with {@code assets/<namespace>/textures/dungeonmap/mob_faces/<entity path>.png}.
     *
     * @param entity  the entity type id, such as {@code mymod:wraith}
     * @param texture the texture holding the face
     * @param u       left edge of the face in the texture, in pixels
     * @param v       top edge of the face, in pixels
     * @param width   face width in pixels
     * @param height  face height in pixels
     * @param textureWidth  the texture's full width
     * @param textureHeight the texture's full height
     */
    public static void addMobFace(Identifier entity, Identifier texture, int u, int v, int width, int height,
                                  int textureWidth, int textureHeight) {
        MobIcons.addFace(entity, new MobIcons.Face(texture, u, v, width, height, textureWidth, textureHeight));
    }

    /**
     * Players the server shares beyond render distance (empty without Dungeon Map on the server).
     */
    public static Collection<TrackedPlayer> trackedPlayers() {
        return MapClient.trackedPlayers();
    }

    /**
     * Whether Dungeon Map is mapping a cave layer right now because you're underground.
     */
    public static boolean mappingCaves() {
        return MapClient.SCANNER.caveLayer() != Sheet.SURFACE;
    }

    /**
     * Whether waypoints of {@code from} should show while looking at {@code to} (Overworld and Nether, scaled by 8), as
     * the player set it on the map.
     */
    public static boolean showsWaypointsAcross(ResourceKey<Level> from, ResourceKey<Level> to) {
        if (from.equals(Level.OVERWORLD) && to.equals(Level.NETHER)) return MapConfig.OVERWORLD_IN_NETHER.get();
        if (from.equals(Level.NETHER) && to.equals(Level.OVERWORLD)) return MapConfig.NETHER_IN_OVERWORLD.get();
        return false;
    }

    public static boolean serverHasDungeonMap() {
        return MapClient.serverHasMod();
    }

    /**
     * Whether the map paints terrain on parchment right now.
     */
    public static boolean parchment() {
        return MapConfig.STYLE.get() == MapStyle.DUNGEONS;
    }

    /**
     * Whether Dungeon Map draws waypoint icons in the world, so a minimap doesn't draw them a second time.
     */
    public static boolean drawsWorldIcons() {
        return MapConfig.WORLD_ICONS.get();
    }

    public static void openMap() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null) mc.gui.setScreen(new WorldMapScreen(mc.gui.screen(), null, Double.NaN, Double.NaN));
    }

    public static void openMap(ResourceKey<Level> dimension, double x, double z) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null) mc.gui.setScreen(new WorldMapScreen(mc.gui.screen(), dimension, x, z));
    }

    public static boolean isMapScreen(@Nullable Screen screen) {
        return screen instanceof WorldMapScreen;
    }

    /**
     * The mapped surface colour at a block as RGB, or -1 when that spot isn't explored or its region isn't in memory.
     * Never loads from disk, so it's safe to call every frame.
     */
    public static int surfaceColor(ResourceKey<Level> dimension, int x, int z) {
        Region r = region(dimension, x, z);
        if (r == null) return -1;
        int col = r.column(x & (Region.BLOCKS - 1), z & (Region.BLOCKS - 1));
        return col == 0 || Column.isWall(col) ? -1 : Column.rgb(col);
    }

    /**
     * The mapped surface height at a block, or {@link Integer#MIN_VALUE} when unknown. Same rules as
     * {@link #surfaceColor}.
     */
    public static int surfaceHeight(ResourceKey<Level> dimension, int x, int z) {
        Region r = region(dimension, x, z);
        if (r == null || r.column(x & (Region.BLOCKS - 1), z & (Region.BLOCKS - 1)) == 0) return Integer.MIN_VALUE;
        return r.height(x & (Region.BLOCKS - 1), z & (Region.BLOCKS - 1));
    }

    public static boolean isExplored(ResourceKey<Level> dimension, int chunkX, int chunkZ) {
        MapWorld w = MapClient.world();
        if (w == null) return false;
        Sheet s = w.existing(dimension, Sheet.SURFACE);
        Region r = s == null ? null : s.peek(chunkX >> 5, chunkZ >> 5);
        return r != null && r.has(chunkX & 31, chunkZ & 31);
    }

    /**
     * Asks Dungeon Map to load the region around a block if it's on disk, for callers that will read terrain there
     * soon. Returns straight away.
     */
    public static void prefetch(ResourceKey<Level> dimension, BlockPos pos) {
        MapWorld w = MapClient.world();
        if (w != null) w.sheet(dimension, Sheet.SURFACE).request(pos.getX() >> 9, pos.getZ() >> 9);
    }

    @Nullable
    private static Region region(ResourceKey<Level> dimension, int x, int z) {
        MapWorld w = MapClient.world();
        if (w == null) return null;
        Sheet s = w.existing(dimension, Sheet.SURFACE);
        return s == null ? null : s.peek(x >> 9, z >> 9);
    }

    /**
     * Whether the player has the light-level overlay on.
     */
    public static boolean lightLevelsShown() {
        return com.frikinjay.dungeonmap.config.MapConfig.LIGHT_LEVELS.get();
    }

    /**
     * Whether the player has the slime-chunk overlay on.
     */
    public static boolean slimeChunksShown() {
        return com.frikinjay.dungeonmap.config.MapConfig.SLIME_CHUNKS.get();
    }

    /**
     * 1 for a slime chunk, 0 for not, -1 while it's unknown. Asks the server when needed.
     */
    public static int slimeChunk(ResourceKey<Level> dimension, int chunkX, int chunkZ) {
        return com.frikinjay.dungeonmap.client.overlay.SlimeChunks.at(dimension, chunkX, chunkZ);
    }
}
