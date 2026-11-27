package com.frikinjay.dungeonmap.api.client;

import com.frikinjay.dungeonconfig.client.ui.DungeonsCanvas;
import com.frikinjay.dungeonconfig.client.ui.DungeonsFonts.Role;
import com.frikinjay.dungeonmap.DungeonMap;
import com.frikinjay.dungeonmap.client.MapRegistry;
import com.frikinjay.dungeonmap.client.ui.Kit;
import com.frikinjay.dungeonmap.client.ui.Ui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import org.jetbrains.annotations.Nullable;
import com.mojang.blaze3d.platform.InputConstants;

import java.util.List;
import java.util.Locale;

/**
 * The Dungeons II menu bar: a dark strip of page tabs between Q and E keycaps, with an orange underline and glow under
 * the open page. Draw it from your screen's render and pass clicks and keys on, so the player can switch pages.
 * <pre>{@code
 * int bar = MenuBar.draw(g, "mymod:journal", mouseX, mouseY);
 * if (MenuBar.mouseClicked(mouseX, mouseY, "mymod:journal", parent)) return true;
 * if (MenuBar.keyPressed(key, "mymod:journal", parent)) return true;
 * }</pre>
 */
public final class MenuBar {

    /**
     * Bar height in canvas units.
     */
    public static final int HEIGHT = 26;

    private static int[] hitX = new int[0];
    private static int[] hitW = new int[0];
    private static List<MenuTab> shown = List.of();
    private static float shownScale = 1F;

    private MenuBar() {}

    /**
     * Every visible page, in order.
     */
    public static List<MenuTab> tabs() {
        return MapRegistry.menuTabs();
    }

    /**
     * Draws the bar across the top of the screen in its own canvas. Returns its height in GUI pixels.
     */
    public static int draw(GuiGraphicsExtractor g, String selected, int mouseX, int mouseY) {
        float u = Ui.scale(g.guiWidth(), g.guiHeight());
        DungeonsCanvas c = Ui.begin(g, u);
        try {
            draw(c, (int) Math.floor(g.guiWidth() / u), selected, mouseX / u, mouseY / u);
        } finally {
            c.end();
        }
        return (int) Math.ceil(HEIGHT * u);
    }

    /**
     * Draws the bar on a canvas you already have, in its units.
     */
    public static void draw(DungeonsCanvas c, int width, String selected, double mx, double my) {
        shownScale = c.scale;
        int h = HEIGHT;
        var bar = com.frikinjay.dungeonmap.style.Styles.MENU_BAR;
        int drop = bar.color("shadow-color");
        c.gradientV(0, 0, width, h, bar.color("background"), bar.color("background-bottom"));
        c.fill(0, h - 1, width, h, bar.color("border-color"));
        c.gradientV(0, h, width, h + 5, drop, drop & 0xFFFFFF);
        List<MenuTab> tabs = tabs();
        shown = tabs;
        hitX = new int[tabs.size()];
        hitW = new int[tabs.size()];
        int cy = h / 2;
        int x = 12;
        boolean many = tabs.size() > 1;
        if (many) x += Kit.key(c, "Q", x, cy) + 10;
        for (int i = 0; i < tabs.size(); i++) {
            MenuTab t = tabs.get(i);
            String label = t.label().getString().toUpperCase(Locale.ROOT);
            int tw = Math.round(Kit.inkWidth(c, label, Role.BODY, Ui.CAP));
            int cell = Math.max(56, tw + 26);
            boolean sel = t.id().equals(selected);
            boolean hov = !sel && mx >= x && mx < x + cell && my >= 0 && my < h;
            if (sel) {
                var on = com.frikinjay.dungeonmap.style.Styles.MENU_TAB_SELECTED;
                int line = Math.max(1, on.integer("underline-height"));
                Kit.glow(c, x + 2, 1, x + cell - 2, h - 3, on.color("glow"));
                c.fill(x + 4, h - 2 - line, x + cell - 4, h - 2, on.color("underline"));
                c.fill(x + 4, h - 2, x + cell - 4, h - 1, on.color("underline-shade"));
            }
            Kit.center(c, label, Role.BODY, Ui.CAP, x + cell / 2F, cy - 1, (sel ? com.frikinjay.dungeonmap.style.Styles.MENU_TAB_SELECTED
                    : hov ? com.frikinjay.dungeonmap.style.Styles.MENU_TAB_HOVER : com.frikinjay.dungeonmap.style.Styles.MENU_TAB).color("color"),
                    com.frikinjay.dungeonmap.style.Styles.MENU_TAB.color("text-shadow"));
            hitX[i] = x;
            hitW[i] = cell;
            x += cell + 4;
        }
        if (many) Kit.key(c, "E", x + 6, cy);
    }

    /**
     * Opens the clicked page, if the click was on a tab. Pass the screen your page returns to. Clicks anywhere on the
     * bar are taken, so they never fall through to what's under it.
     */
    public static boolean mouseClicked(double mouseX, double mouseY, String selected, @Nullable Screen parent) {
        double mx = mouseX / shownScale;
        double my = mouseY / shownScale;
        if (my < 0 || my >= HEIGHT) return false;
        for (int i = 0; i < hitX.length && i < shown.size(); i++) {
            if (mx >= hitX[i] && mx < hitX[i] + hitW[i]) {
                open(shown.get(i), selected, parent);
                return true;
            }
        }
        return true;
    }

    /**
     * Q and E move to the previous and next page.
     */
    public static boolean keyPressed(int key, String selected, @Nullable Screen parent) {
        if (key != InputConstants.KEY_Q && key != InputConstants.KEY_E) return false;
        List<MenuTab> tabs = tabs();
        if (tabs.size() < 2) return false;
        int i = 0;
        for (int k = 0; k < tabs.size(); k++) if (tabs.get(k).id().equals(selected)) i = k;
        int next = Math.floorMod(i + (key == InputConstants.KEY_E ? 1 : -1), tabs.size());
        open(tabs.get(next), selected, parent);
        return true;
    }

    private static void open(MenuTab tab, String selected, @Nullable Screen parent) {
        if (tab.id().equals(selected)) return;
        try {
            Minecraft.getInstance().gui.setScreen(tab.open().apply(parent));
        } catch (RuntimeException | LinkageError e) {
            DungeonMap.LOGGER.warn("Menu page {} failed to open: {}", tab.id(), e.toString());
        }
    }
}
