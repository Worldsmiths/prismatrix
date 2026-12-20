package io.github.worldsmiths.prismatrix.menu;

import io.github.worldsmiths.core.ui.Button;
import io.github.worldsmiths.core.ui.Panel;
import io.github.worldsmiths.core.ui.Radio;
import io.github.worldsmiths.core.ui.RadioGroup;
import io.github.worldsmiths.core.ui.Theme;
import io.github.worldsmiths.core.ui.UiKit;
import io.github.worldsmiths.core.ui.VBox;
import io.github.worldsmiths.prismatrix.optics.OrbColorPalette;

/** Pure builder for Match settings (Start + Novice / Tactician radios / Colors). */
public final class MatchSettings {

    public static final String ID_START = "match-start";
    public static final String ID_TRAY = "match-tray";
    public static final String ID_TIER = "match-tier";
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
     * Builds Match settings leaves into {@code kit}. Exclusive AI tier is a RadioGroup; the
     * selected Novice or Tactician stays enabled and labeled ({@code draftTactician} false =
     * Novice selected). Colors stays today's palette toggle.
     */
    public static MatchLeaves build(
            UiKit kit, OrbColorPalette.Id palette, boolean draftTactician) {
        if (kit == null) {
            throw new NullPointerException("kit");
        }
        if (palette == null) {
            palette = OrbColorPalette.Id.RED_YELLOW_BLUE;
        }
        kit.setTheme(Theme.defaults());
        Panel titlePanel = kit.panel(ID_TITLE_PANEL);
        titlePanel.label(ID_TITLE, TITLE_TEXT);
        VBox menu = kit.vbox(ID_TRAY);
        Button start = kit.button(ID_START, LABEL_START);
        RadioGroup tier = kit.radioGroup(ID_TIER);
        Radio novice = kit.radio(ID_NOVICE, LABEL_NOVICE);
        Radio tactician = kit.radio(ID_TACTICIAN, LABEL_TACTICIAN);
        tier.add(novice);
        tier.add(tactician);
        Button colorsButton = kit.button(ID_COLORS, LABEL_COLORS);
        Button back = kit.button(ID_BACK, LABEL_BACK);
        applyExclusiveTier(tier, draftTactician);
        menu.add(start);
        menu.add(tier);
        menu.add(colorsButton);
        menu.add(back);
        kit.focusScope().add(start);
        kit.focusScope().add(novice);
        kit.focusScope().add(tactician);
        kit.focusScope().add(colorsButton);
        kit.focusScope().add(back);
        return new MatchLeaves(start, novice, tactician, colorsButton, back, tier);
    }

    /**
     * Selects the draft tier radio. The selected option stays enabled.
     *
     * @param draftTactician false = Novice selected, true = Tactician selected
     */
    public static void applyExclusiveTier(RadioGroup tier, boolean draftTactician) {
        if (tier == null) {
            return;
        }
        tier.selected(draftTactician ? ID_TACTICIAN : ID_NOVICE);
    }

    /** Match settings controls after {@link #build(UiKit, OrbColorPalette.Id, boolean)}. */
    public static final class MatchLeaves {
        public final Button start;
        public final Radio novice;
        public final Radio tactician;
        public final Button colors;
        public final Button back;
        public final RadioGroup tier;

        MatchLeaves(
                Button start,
                Radio novice,
                Radio tactician,
                Button colors,
                Button back,
                RadioGroup tier) {
            this.start = start;
            this.novice = novice;
            this.tactician = tactician;
            this.colors = colors;
            this.back = back;
            this.tier = tier;
        }
    }
}
