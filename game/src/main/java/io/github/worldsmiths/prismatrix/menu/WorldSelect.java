package io.github.worldsmiths.prismatrix.menu;

import io.github.worldsmiths.core.ui.Button;
import io.github.worldsmiths.core.ui.Panel;
import io.github.worldsmiths.core.ui.UiKit;
import io.github.worldsmiths.prismatrix.PrismatrixTheme;
import io.github.worldsmiths.core.ui.VBox;

/** Pure builder for World Select (W1 levels 01–05 + Back). */
public final class WorldSelect {

    public static final String ID_TRAY = "world-tray";
    public static final String ID_BACK = "world-back";
    public static final String ID_TITLE_PANEL = "world-title-panel";
    public static final String ID_TITLE = "world-title";

    public static final String TITLE_TEXT = "World Select";
    public static final String LABEL_BACK = "Back";

    private static final String LEVEL_ID_PREFIX = "world-level-";

    private WorldSelect() {}

    public static String levelId(int levelOneThroughFive) {
        if (levelOneThroughFive < 1 || levelOneThroughFive > 5) {
            throw new IllegalArgumentException("level: " + levelOneThroughFive);
        }
        return LEVEL_ID_PREFIX + String.format("%02d", levelOneThroughFive);
    }

    public static String levelLabel(int levelOneThroughFive) {
        return String.format("%02d", levelOneThroughFive);
    }

    public static String levelPathForMenuId(String id) {
        if (id == null || !id.startsWith(LEVEL_ID_PREFIX)) {
            return null;
        }
        String suffix = id.substring(LEVEL_ID_PREFIX.length());
        if (suffix.length() != 2) {
            return null;
        }
        return "levels/w1/" + suffix + ".json";
    }

    /** Builds World Select leaves into {@code kit} and returns hittable buttons. */
    public static WorldLeaves build(UiKit kit) {
        if (kit == null) {
            throw new NullPointerException("kit");
        }
        kit.setTheme(PrismatrixTheme.restyle());
        Panel titlePanel = kit.panel(ID_TITLE_PANEL);
        titlePanel.label(ID_TITLE, TITLE_TEXT);
        VBox menu = kit.vbox(ID_TRAY);
        Button[] levels = new Button[5];
        for (int i = 1; i <= 5; i++) {
            Button level = kit.button(levelId(i), levelLabel(i));
            levels[i - 1] = level;
            menu.add(level);
            kit.focusScope().add(level);
        }
        Button back = kit.button(ID_BACK, LABEL_BACK);
        menu.add(back);
        kit.focusScope().add(back);
        return new WorldLeaves(levels, back);
    }

    /** World Select buttons after {@link #build(UiKit)}. */
    public static final class WorldLeaves {
        private final Button[] levels;
        public final Button back;

        WorldLeaves(Button[] levels, Button back) {
            this.levels = levels;
            this.back = back;
        }

        public Button levelButton(int levelOneThroughFive) {
            return levels[levelOneThroughFive - 1];
        }
    }
}