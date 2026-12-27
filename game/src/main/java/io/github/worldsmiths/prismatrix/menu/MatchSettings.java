package io.github.worldsmiths.prismatrix.menu;

import io.github.worldsmiths.core.ui.Button;
import io.github.worldsmiths.core.ui.Dock;
import io.github.worldsmiths.core.ui.Label;
import io.github.worldsmiths.core.ui.Panel;
import io.github.worldsmiths.core.ui.Radio;
import io.github.worldsmiths.core.ui.RadioGroup;
import io.github.worldsmiths.core.ui.Scroll;
import io.github.worldsmiths.core.ui.UiKit;
import io.github.worldsmiths.core.ui.VBox;
import io.github.worldsmiths.prismatrix.PrismatrixTheme;
import io.github.worldsmiths.prismatrix.optics.OrbColorPalette;
import io.github.worldsmiths.prismatrix.pvp.HistoryMode;
import io.github.worldsmiths.prismatrix.pvp.MatchDraft;

/** Pure builder for Match settings exclusive knobs, Start, and Back. */
public final class MatchSettings {

    public static final String ID_START = "match-start";
    public static final String ID_TRAY = "match-tray";
    public static final String ID_SCROLL = "match-scroll";
    public static final String ID_ROWS = "match-rows";
    public static final String ID_STICKY = "match-sticky";
    public static final String ID_TIER = "match-tier";
    public static final String ID_NOVICE = "match-novice";
    public static final String ID_TACTICIAN = "match-tactician";
    public static final String ID_PALETTE = "match-palette";
    public static final String ID_RYB = "match-ryb";
    public static final String ID_RGB = "match-rgb";
    public static final String ID_GRID = "match-grid";
    public static final String ID_GRID_8 = "match-grid-8";
    public static final String ID_GRID_6 = "match-grid-6";
    public static final String ID_WIN = "match-win";
    public static final String ID_ORBS_ONLY = "match-orbs-only";
    public static final String ID_ORBS_AND_MIRRORS = "match-orbs-mirrors";
    public static final String ID_GUESSES = "match-guesses";
    public static final String ID_GUESSES_UNLIMITED = "match-guesses-unlimited";
    public static final String ID_GUESSES_3 = "match-guesses-3";
    public static final String ID_GUESSES_5 = "match-guesses-5";
    public static final String ID_SETUP = "match-setup";
    public static final String ID_SETUP_OFF = "match-setup-off";
    public static final String ID_SETUP_30 = "match-setup-30";
    public static final String ID_MATCH_CLOCK = "match-clock";
    public static final String ID_MATCH_OFF = "match-clock-off";
    public static final String ID_MATCH_3_MIN = "match-clock-3min";
    public static final String ID_HISTORY = "match-history";
    public static final String ID_HISTORY_FULL = "match-history-full";
    public static final String ID_HISTORY_LAST_3 = "match-history-last3";
    public static final String ID_HISTORY_BLIND = "match-history-blind";
    public static final String ID_BACK = "match-back";
    public static final String ID_TITLE_PANEL = "match-title-panel";
    public static final String ID_TITLE = "match-title";
    public static final String ID_CAP_OPPONENT = "match-cap-opponent";
    public static final String ID_CAP_PALETTE = "match-cap-palette";
    public static final String ID_CAP_BOARD = "match-cap-board";
    public static final String ID_CAP_WIN = "match-cap-win";
    public static final String ID_CAP_GUESSES = "match-cap-guesses";
    public static final String ID_CAP_SETUP = "match-cap-setup";
    public static final String ID_CAP_MATCH = "match-cap-match";
    public static final String ID_CAP_HISTORY = "match-cap-history";

    public static final String TITLE_TEXT = "Match settings";
    public static final String LABEL_START = "Start";
    public static final String LABEL_NOVICE = "Novice";
    public static final String LABEL_TACTICIAN = "Tactician";
    public static final String LABEL_RYB = "RYB";
    public static final String LABEL_RGB = "RGB (hard)";
    public static final String LABEL_GRID_8 = "8×8";
    public static final String LABEL_GRID_6 = "6×6";
    public static final String LABEL_ORBS_ONLY = "Orbs Only";
    public static final String LABEL_ORBS_AND_MIRRORS = "Orbs + Mirrors";
    public static final String LABEL_UNLIMITED = "Unlimited";
    public static final String LABEL_GUESSES_3 = "3";
    public static final String LABEL_GUESSES_5 = "5";
    public static final String LABEL_OFF = "Off";
    public static final String LABEL_SETUP_30 = "30s";
    public static final String LABEL_MATCH_3_MIN = "3 min";
    public static final String LABEL_FULL = "Full";
    public static final String LABEL_LAST_3 = "Last 3";
    public static final String LABEL_BLIND = "Blind";
    public static final String LABEL_BACK = "Back";
    public static final String CAP_OPPONENT = "Opponent";
    public static final String CAP_PALETTE = "Palette";
    public static final String CAP_BOARD = "Board";
    public static final String CAP_WIN = "Win";
    public static final String CAP_GUESSES = "Guesses";
    public static final String CAP_SETUP = "Setup clock";
    public static final String CAP_MATCH = "Match clock";
    public static final String CAP_HISTORY = "History";

    private MatchSettings() {}

    /**
     * Compatibility builder used by older tests. Prefer {@link #build(UiKit, MatchDraft)}.
     *
     * @param draftTactician false = Novice selected, true = Tactician selected
     */
    public static MatchLeaves build(
            UiKit kit, OrbColorPalette.Id palette, boolean draftTactician) {
        MatchDraft draft = MatchDraft.defaults();
        if (palette != null) {
            draft.setPalette(palette);
        }
        draft.setTactician(draftTactician);
        return build(kit, draft);
    }

    /**
     * Builds Match settings leaves into {@code kit}. Every exclusive choice is a RadioGroup;
     * the selected option stays enabled and labeled.
     */
    public static MatchLeaves build(UiKit kit, MatchDraft draft) {
        if (kit == null) {
            throw new NullPointerException("kit");
        }
        if (draft == null) {
            draft = MatchDraft.defaults();
        }
        kit.setTheme(PrismatrixTheme.restyle());
        Panel titlePanel = kit.panel(ID_TITLE_PANEL);
        titlePanel.pad(6f);
        titlePanel.label(ID_TITLE, TITLE_TEXT);
        kit.dock(titlePanel, Dock.TOP);
        Scroll scroll = kit.scroll(ID_SCROLL);
        scroll.followFocus(true);
        VBox menu = kit.vbox(ID_ROWS);
        scroll.add(menu);
        VBox sticky = kit.vbox(ID_STICKY);
        Button start = kit.button(ID_START, LABEL_START);
        RadioGroup tier = wrapGroup(kit.radioGroup(ID_TIER));
        Radio novice = addRadio(kit, tier, ID_NOVICE, LABEL_NOVICE);
        Radio tactician = addRadio(kit, tier, ID_TACTICIAN, LABEL_TACTICIAN);
        RadioGroup palette = wrapGroup(kit.radioGroup(ID_PALETTE));
        Radio ryb = addRadio(kit, palette, ID_RYB, LABEL_RYB);
        Radio rgb = addRadio(kit, palette, ID_RGB, LABEL_RGB);
        RadioGroup grid = wrapGroup(kit.radioGroup(ID_GRID));
        Radio grid8 = addRadio(kit, grid, ID_GRID_8, LABEL_GRID_8);
        Radio grid6 = addRadio(kit, grid, ID_GRID_6, LABEL_GRID_6);
        RadioGroup win = wrapGroup(kit.radioGroup(ID_WIN));
        Radio orbsOnly = addRadio(kit, win, ID_ORBS_ONLY, LABEL_ORBS_ONLY);
        Radio orbsAndMirrors = addRadio(kit, win, ID_ORBS_AND_MIRRORS, LABEL_ORBS_AND_MIRRORS);
        RadioGroup guesses = wrapGroup(kit.radioGroup(ID_GUESSES));
        Radio guessesUnlimited = addRadio(kit, guesses, ID_GUESSES_UNLIMITED, LABEL_UNLIMITED);
        Radio guesses3 = addRadio(kit, guesses, ID_GUESSES_3, LABEL_GUESSES_3);
        Radio guesses5 = addRadio(kit, guesses, ID_GUESSES_5, LABEL_GUESSES_5);
        RadioGroup setup = wrapGroup(kit.radioGroup(ID_SETUP));
        Radio setupOff = addRadio(kit, setup, ID_SETUP_OFF, LABEL_OFF);
        Radio setup30 = addRadio(kit, setup, ID_SETUP_30, LABEL_SETUP_30);
        RadioGroup matchClock = wrapGroup(kit.radioGroup(ID_MATCH_CLOCK));
        Radio matchOff = addRadio(kit, matchClock, ID_MATCH_OFF, LABEL_OFF);
        Radio match3Min = addRadio(kit, matchClock, ID_MATCH_3_MIN, LABEL_MATCH_3_MIN);
        RadioGroup history = wrapGroup(kit.radioGroup(ID_HISTORY));
        Radio historyFull = addRadio(kit, history, ID_HISTORY_FULL, LABEL_FULL);
        Radio historyLast3 = addRadio(kit, history, ID_HISTORY_LAST_3, LABEL_LAST_3);
        Radio historyBlind = addRadio(kit, history, ID_HISTORY_BLIND, LABEL_BLIND);
        Button back = kit.button(ID_BACK, LABEL_BACK).variation("ghost");
        applyDraft(tier, palette, grid, win, guesses, setup, matchClock, history, draft);
        Label capOpponent = kit.label(ID_CAP_OPPONENT, CAP_OPPONENT).variation("caption");
        Label capPalette = kit.label(ID_CAP_PALETTE, CAP_PALETTE).variation("caption");
        Label capBoard = kit.label(ID_CAP_BOARD, CAP_BOARD).variation("caption");
        Label capWin = kit.label(ID_CAP_WIN, CAP_WIN).variation("caption");
        Label capGuesses = kit.label(ID_CAP_GUESSES, CAP_GUESSES).variation("caption");
        Label capSetup = kit.label(ID_CAP_SETUP, CAP_SETUP).variation("caption");
        Label capMatch = kit.label(ID_CAP_MATCH, CAP_MATCH).variation("caption");
        Label capHistory = kit.label(ID_CAP_HISTORY, CAP_HISTORY).variation("caption");
        menu.add(capOpponent);
        menu.add(tier);
        menu.add(capPalette);
        menu.add(palette);
        menu.add(capBoard);
        menu.add(grid);
        menu.add(capWin);
        menu.add(win);
        menu.add(capGuesses);
        menu.add(guesses);
        menu.add(capSetup);
        menu.add(setup);
        menu.add(capMatch);
        menu.add(matchClock);
        menu.add(capHistory);
        menu.add(history);
        sticky.add(start);
        sticky.add(back);
        kit.dock(sticky, Dock.BOTTOM);
        kit.focusScope().add(start);
        kit.focusScope().add(novice);
        kit.focusScope().add(tactician);
        kit.focusScope().add(ryb);
        kit.focusScope().add(rgb);
        kit.focusScope().add(grid8);
        kit.focusScope().add(grid6);
        kit.focusScope().add(orbsOnly);
        kit.focusScope().add(orbsAndMirrors);
        kit.focusScope().add(guessesUnlimited);
        kit.focusScope().add(guesses3);
        kit.focusScope().add(guesses5);
        kit.focusScope().add(setupOff);
        kit.focusScope().add(setup30);
        kit.focusScope().add(matchOff);
        kit.focusScope().add(match3Min);
        kit.focusScope().add(historyFull);
        kit.focusScope().add(historyLast3);
        kit.focusScope().add(historyBlind);
        kit.focusScope().add(back);
        return new MatchLeaves(
                start,
                novice,
                tactician,
                ryb,
                rgb,
                grid8,
                grid6,
                orbsOnly,
                orbsAndMirrors,
                guessesUnlimited,
                guesses3,
                guesses5,
                setupOff,
                setup30,
                matchOff,
                match3Min,
                historyFull,
                historyLast3,
                historyBlind,
                back,
                tier,
                palette,
                grid,
                win,
                guesses,
                setup,
                matchClock,
                history,
                capOpponent,
                capPalette,
                capBoard,
                capWin,
                capGuesses,
                capSetup,
                capMatch,
                capHistory);
    }

    public static void applyExclusiveTier(RadioGroup tier, boolean draftTactician) {
        if (tier == null) {
            return;
        }
        tier.selected(draftTactician ? ID_TACTICIAN : ID_NOVICE);
    }

    public static void applyDraft(
            RadioGroup tier,
            RadioGroup palette,
            RadioGroup grid,
            RadioGroup win,
            RadioGroup guesses,
            RadioGroup setup,
            RadioGroup matchClock,
            RadioGroup history,
            MatchDraft draft) {
        if (draft == null) {
            draft = MatchDraft.defaults();
        }
        if (tier != null) {
            applyExclusiveTier(tier, draft.tactician());
        }
        if (palette != null) {
            palette.selected(
                    draft.palette() == OrbColorPalette.Id.RED_GREEN_BLUE ? ID_RGB : ID_RYB);
        }
        if (grid != null) {
            grid.selected(draft.gridSize() == 6 ? ID_GRID_6 : ID_GRID_8);
        }
        if (win != null) {
            win.selected(draft.guessMirrors() ? ID_ORBS_AND_MIRRORS : ID_ORBS_ONLY);
        }
        if (guesses != null) {
            Integer cap = draft.maxGuesses();
            if (cap != null && cap.intValue() == 3) {
                guesses.selected(ID_GUESSES_3);
            } else if (cap != null && cap.intValue() == 5) {
                guesses.selected(ID_GUESSES_5);
            } else {
                guesses.selected(ID_GUESSES_UNLIMITED);
            }
        }
        if (setup != null) {
            setup.selected(timed(draft.setupSeconds()) ? ID_SETUP_30 : ID_SETUP_OFF);
        }
        if (matchClock != null) {
            matchClock.selected(timed(draft.matchSeconds()) ? ID_MATCH_3_MIN : ID_MATCH_OFF);
        }
        if (history != null) {
            HistoryMode mode = draft.history();
            if (mode == HistoryMode.LAST_3) {
                history.selected(ID_HISTORY_LAST_3);
            } else if (mode == HistoryMode.BLIND) {
                history.selected(ID_HISTORY_BLIND);
            } else {
                history.selected(ID_HISTORY_FULL);
            }
        }
    }

    private static boolean timed(Integer seconds) {
        return seconds != null && seconds.intValue() > 0;
    }

    private static RadioGroup wrapGroup(RadioGroup group) {
        group.orientation(RadioGroup.Orientation.HORIZONTAL).wrap(true);
        return group;
    }

    private static Radio addRadio(UiKit kit, RadioGroup group, String id, String label) {
        Radio radio = kit.radio(id, label).variation("chip");
        group.add(radio);
        return radio;
    }

    /** Match settings controls after {@link #build(UiKit, MatchDraft)}. */
    public static final class MatchLeaves {
        public final Button start;
        public final Radio novice;
        public final Radio tactician;
        public final Radio ryb;
        public final Radio rgb;
        public final Radio grid8;
        public final Radio grid6;
        public final Radio orbsOnly;
        public final Radio orbsAndMirrors;
        public final Radio guessesUnlimited;
        public final Radio guesses3;
        public final Radio guesses5;
        public final Radio setupOff;
        public final Radio setup30;
        public final Radio matchOff;
        public final Radio match3Min;
        public final Radio historyFull;
        public final Radio historyLast3;
        public final Radio historyBlind;
        public final Button back;
        public final RadioGroup tier;
        public final RadioGroup palette;
        public final RadioGroup grid;
        public final RadioGroup win;
        public final RadioGroup guesses;
        public final RadioGroup setup;
        public final RadioGroup matchClock;
        public final RadioGroup history;
        public final Label capOpponent;
        public final Label capPalette;
        public final Label capBoard;
        public final Label capWin;
        public final Label capGuesses;
        public final Label capSetup;
        public final Label capMatch;
        public final Label capHistory;

        MatchLeaves(
                Button start,
                Radio novice,
                Radio tactician,
                Radio ryb,
                Radio rgb,
                Radio grid8,
                Radio grid6,
                Radio orbsOnly,
                Radio orbsAndMirrors,
                Radio guessesUnlimited,
                Radio guesses3,
                Radio guesses5,
                Radio setupOff,
                Radio setup30,
                Radio matchOff,
                Radio match3Min,
                Radio historyFull,
                Radio historyLast3,
                Radio historyBlind,
                Button back,
                RadioGroup tier,
                RadioGroup palette,
                RadioGroup grid,
                RadioGroup win,
                RadioGroup guesses,
                RadioGroup setup,
                RadioGroup matchClock,
                RadioGroup history,
                Label capOpponent,
                Label capPalette,
                Label capBoard,
                Label capWin,
                Label capGuesses,
                Label capSetup,
                Label capMatch,
                Label capHistory) {
            this.start = start;
            this.novice = novice;
            this.tactician = tactician;
            this.ryb = ryb;
            this.rgb = rgb;
            this.grid8 = grid8;
            this.grid6 = grid6;
            this.orbsOnly = orbsOnly;
            this.orbsAndMirrors = orbsAndMirrors;
            this.guessesUnlimited = guessesUnlimited;
            this.guesses3 = guesses3;
            this.guesses5 = guesses5;
            this.setupOff = setupOff;
            this.setup30 = setup30;
            this.matchOff = matchOff;
            this.match3Min = match3Min;
            this.historyFull = historyFull;
            this.historyLast3 = historyLast3;
            this.historyBlind = historyBlind;
            this.back = back;
            this.tier = tier;
            this.palette = palette;
            this.grid = grid;
            this.win = win;
            this.guesses = guesses;
            this.setup = setup;
            this.matchClock = matchClock;
            this.history = history;
            this.capOpponent = capOpponent;
            this.capPalette = capPalette;
            this.capBoard = capBoard;
            this.capWin = capWin;
            this.capGuesses = capGuesses;
            this.capSetup = capSetup;
            this.capMatch = capMatch;
            this.capHistory = capHistory;
        }
    }
}
