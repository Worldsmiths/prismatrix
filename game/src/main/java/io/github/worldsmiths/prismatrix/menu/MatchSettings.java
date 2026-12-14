package io.github.worldsmiths.prismatrix.menu;

import io.github.worldsmiths.core.ui.Button;
import io.github.worldsmiths.core.ui.Panel;
import io.github.worldsmiths.core.ui.Theme;
import io.github.worldsmiths.core.ui.UiKit;
import io.github.worldsmiths.core.ui.VBox;
import io.github.worldsmiths.prismatrix.optics.OrbColorPalette;

/** Pure builder for Match settings (Start + Novice / Tactician / Colors). */
public final class MatchSettings {

    public static final String ID_START = "match-start";
    public static final String ID_TRAY = "match-tray";
    public static final String ID_NOVICE = "match-novice";
    public static final String ID_TACTICIAN = "match-tactician";
    public static final String ID_COLORS = "match-colors";
    public static final String ID_BACK = "match-back";
    public static final String ID_TITLE_PANEL = "match-title-panel";
    public static final String ID_TITLE = "match-title";

    public static final String TITLE_TEXT = "Match settings";
    public static final String LABEL_START = "Start";
    public static final String LABEL_NOVICE = "Novice";
    public static final String LABEL_TACTICIAN = "Tactician";
    public static final String LABEL_COLORS = "Colors";
    public static final String LABEL_BACK = "Back";

    private MatchSettings() {}

    /**
     * Builds Match settings leaves into {@code kit} and returns hittable buttons. Exclusive draft
     * tier disables the selected Novice or Tactician button ({@code draftTactician} false =
     * Novice selected).
     */
    public static MatchLeaves build(
            UiKit kit, OrbColorPalette.Id palette, boolean draftTactician) {
        if (kit == null) {
            throw new NullPointerException("kit");
        }
        OrbColorPalette.Id colors =
                palette == null ? OrbColorPalette.Id.RED_YELLOW_BLUE : palette;
        kit.setTheme(Theme.defaults());
        Panel titlePanel = kit.panel(ID_TITLE_PANEL);
        titlePanel.label(ID_TITLE, TITLE_TEXT);
        VBox menu = kit.vbox(ID_TRAY);
        Button start = kit.button(ID_START, LABEL_START);
        Button novice = kit.button(ID_NOVICE, LABEL_NOVICE);
        Button tactician = kit.button(ID_TACTICIAN, LABEL_TACTICIAN);
        Button colorsButton = kit.button(ID_COLORS, LABEL_COLORS);
        Button back = kit.button(ID_BACK, LABEL_BACK);
        applyExclusiveTier(novice, tactician, draftTactician);
        menu.add(start);
        menu.add(novice);
        menu.add(tactician);
        menu.add(colorsButton);
        menu.add(back);
        kit.focusScope().add(start);
        kit.focusScope().add(novice);
        kit.focusScope().add(tactician);
        kit.focusScope().add(colorsButton);
        kit.focusScope().add(back);
        return new MatchLeaves(start, novice, tactician, colorsButton, back);
    }

    /**
     * XOR enabled state: selected draft tier is disabled, the other tier stays enabled.
     *
     * @param draftTactician false = Novice selected, true = Tactician selected
     */
    public static void applyExclusiveTier(
            Button novice, Button tactician, boolean draftTactician) {
        if (novice != null) {
            novice.enabled(draftTactician);
        }
        if (tactician != null) {
            tactician.enabled(!draftTactician);
        }
    }

    /** Match settings buttons after {@link #build(UiKit, OrbColorPalette.Id, boolean)}. */
    public static final class MatchLeaves {
        public final Button start;
        public final Button novice;
        public final Button tactician;
        public final Button colors;
        public final Button back;

        MatchLeaves(Button start, Button novice, Button tactician, Button colors, Button back) {
            this.start = start;
            this.novice = novice;
            this.tactician = tactician;
            this.colors = colors;
            this.back = back;
        }
    }
}