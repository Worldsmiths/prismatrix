package io.github.worldsmiths.prismatrix.menu;

import io.github.worldsmiths.core.ui.Button;
import io.github.worldsmiths.core.ui.Panel;
import io.github.worldsmiths.core.ui.UiKit;
import io.github.worldsmiths.prismatrix.PrismatrixTheme;
import io.github.worldsmiths.core.ui.VBox;

/** Pure builder for the hub menu (Puzzle / PvP / Settings). */
public final class MenuHub {

    public static final String ID_TRAY = "hub-tray";
    public static final String ID_PUZZLE = "hub-puzzle";
    public static final String ID_PVP = "hub-pvp";
    public static final String ID_SETTINGS = "hub-settings";
    public static final String ID_TITLE_PANEL = "hub-title-panel";
    public static final String ID_TITLE = "hub-title";

    public static final String TITLE_TEXT = "Prismatrix";
    public static final String LABEL_PUZZLE = "Puzzle";
    public static final String LABEL_PVP = "PvP";
    public static final String LABEL_SETTINGS = "Settings";

    private MenuHub() {}

    /** Builds hub leaves into {@code kit} and returns buttons for bounds/focus. */
    public static HubLeaves build(UiKit kit) {
        if (kit == null) {
            throw new NullPointerException("kit");
        }
        kit.setTheme(PrismatrixTheme.restyle());
        Panel titlePanel = kit.panel(ID_TITLE_PANEL);
        titlePanel.label(ID_TITLE, TITLE_TEXT);
        VBox menu = kit.vbox(ID_TRAY);
        Button puzzle = kit.button(ID_PUZZLE, LABEL_PUZZLE);
        Button pvp = kit.button(ID_PVP, LABEL_PVP);
        Button settings = kit.button(ID_SETTINGS, LABEL_SETTINGS);
        menu.add(puzzle);
        menu.add(pvp);
        menu.add(settings);
        kit.focusScope().add(puzzle);
        kit.focusScope().add(pvp);
        kit.focusScope().add(settings);
        return new HubLeaves(puzzle, pvp, settings);
    }

    /** Hub buttons after {@link #build(UiKit)}. */
    public static final class HubLeaves {
        public final Button puzzle;
        public final Button pvp;
        public final Button settings;

        HubLeaves(Button puzzle, Button pvp, Button settings) {
            this.puzzle = puzzle;
            this.pvp = pvp;
            this.settings = settings;
        }
    }
}