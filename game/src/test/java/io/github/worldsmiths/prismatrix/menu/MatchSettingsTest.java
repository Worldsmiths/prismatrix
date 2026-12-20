package io.github.worldsmiths.prismatrix.menu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.worldsmiths.core.ui.FakeUiKit;
import io.github.worldsmiths.core.ui.Insets;
import io.github.worldsmiths.core.ui.UiBounds;
import io.github.worldsmiths.prismatrix.optics.OrbColorPalette;
import io.github.worldsmiths.prismatrix.pvp.MatchDraft;
import org.junit.jupiter.api.Test;

class MatchSettingsTest {

    @Test
    void buildShowsEveryExclusiveChoiceWithClassicDefaults() {
        FakeUiKit kit = new FakeUiKit();
        seedMeasures(kit);

        MatchSettings.MatchLeaves leaves = MatchSettings.build(kit, MatchDraft.defaults());

        assertTrue(leaves.novice.enabled());
        assertTrue(leaves.tactician.enabled());
        assertTrue(leaves.novice.selected());
        assertFalse(leaves.tactician.selected());
        assertEquals(MatchSettings.LABEL_NOVICE, leaves.novice.label());

        assertTrue(leaves.ryb.enabled());
        assertTrue(leaves.rgb.enabled());
        assertTrue(leaves.ryb.selected());
        assertFalse(leaves.rgb.selected());
        assertEquals(MatchSettings.LABEL_RYB, leaves.ryb.label());
        assertEquals(MatchSettings.LABEL_RGB, leaves.rgb.label());

        assertTrue(leaves.grid8.enabled());
        assertTrue(leaves.grid6.enabled());
        assertTrue(leaves.grid8.selected());
        assertFalse(leaves.grid6.selected());
        assertEquals(MatchSettings.LABEL_GRID_8, leaves.grid8.label());
        assertEquals(MatchSettings.LABEL_GRID_6, leaves.grid6.label());

        assertTrue(leaves.orbsOnly.enabled());
        assertTrue(leaves.orbsAndMirrors.enabled());
        assertTrue(leaves.orbsOnly.selected());
        assertFalse(leaves.orbsAndMirrors.selected());
        assertEquals(MatchSettings.LABEL_ORBS_ONLY, leaves.orbsOnly.label());
        assertEquals(MatchSettings.LABEL_ORBS_AND_MIRRORS, leaves.orbsAndMirrors.label());

        assertTrue(leaves.guessesUnlimited.enabled());
        assertTrue(leaves.guesses3.enabled());
        assertTrue(leaves.guesses5.enabled());
        assertTrue(leaves.guessesUnlimited.selected());
        assertEquals(MatchSettings.LABEL_UNLIMITED, leaves.guessesUnlimited.label());

        assertTrue(leaves.setupOff.enabled());
        assertTrue(leaves.setup30.enabled());
        assertTrue(leaves.setupOff.selected());
        assertEquals(MatchSettings.LABEL_OFF, leaves.setupOff.label());
        assertEquals(MatchSettings.LABEL_SETUP_30, leaves.setup30.label());

        assertTrue(leaves.matchOff.enabled());
        assertTrue(leaves.match3Min.enabled());
        assertTrue(leaves.matchOff.selected());
        assertEquals(MatchSettings.LABEL_MATCH_3_MIN, leaves.match3Min.label());

        assertTrue(leaves.historyFull.enabled());
        assertTrue(leaves.historyLast3.enabled());
        assertTrue(leaves.historyBlind.enabled());
        assertTrue(leaves.historyFull.selected());
        assertEquals(MatchSettings.LABEL_FULL, leaves.historyFull.label());
        assertEquals(MatchSettings.LABEL_LAST_3, leaves.historyLast3.label());
        assertEquals(MatchSettings.LABEL_BLIND, leaves.historyBlind.label());

        assertTrue(leaves.start.enabled());
        assertTrue(leaves.back.enabled());
        assertEquals(MatchSettings.LABEL_START, leaves.start.label());
        assertEquals(MatchSettings.LABEL_BACK, leaves.back.label());
    }

    @Test
    void buildExposesBackSoPhoneCanLeaveWithoutEscape() {
        FakeUiKit kit = new FakeUiKit();
        seedMeasures(kit);

        MatchSettings.MatchLeaves leaves =
                MatchSettings.build(kit, OrbColorPalette.Id.RED_YELLOW_BLUE, false);

        assertEquals(MatchSettings.ID_BACK, leaves.back.id());
        assertTrue(leaves.back.enabled());
    }

    @Test
    void buildKeepsSelectedNoviceEnabledAndLabeledByDefault() {
        FakeUiKit kit = new FakeUiKit();
        seedMeasures(kit);

        MatchSettings.MatchLeaves leaves =
                MatchSettings.build(kit, OrbColorPalette.Id.RED_YELLOW_BLUE, false);

        assertTrue(leaves.novice.enabled());
        assertTrue(leaves.tactician.enabled());
        assertTrue(leaves.novice.selected());
        assertFalse(leaves.tactician.selected());
        assertEquals(MatchSettings.LABEL_NOVICE, leaves.novice.label());
        assertEquals(MatchSettings.ID_NOVICE, leaves.tier.selectedId());
        assertTrue(leaves.start.enabled());
        assertTrue(leaves.ryb.enabled());
        assertTrue(leaves.ryb.selected());
        assertEquals(MatchSettings.LABEL_RYB, leaves.ryb.label());
    }

    @Test
    void buildKeepsSelectedTacticianEnabledWhenDraftTrue() {
        FakeUiKit kit = new FakeUiKit();
        seedMeasures(kit);

        MatchSettings.MatchLeaves leaves =
                MatchSettings.build(kit, OrbColorPalette.Id.RED_GREEN_BLUE, true);

        assertTrue(leaves.novice.enabled());
        assertTrue(leaves.tactician.enabled());
        assertFalse(leaves.novice.selected());
        assertTrue(leaves.tactician.selected());
        assertEquals(MatchSettings.LABEL_TACTICIAN, leaves.tactician.label());
        assertEquals(MatchSettings.ID_TACTICIAN, leaves.tier.selectedId());
    }

    @Test
    void startAndBackStayReachableOn360x640WithoutScrollingPastThem() {
        FakeUiKit kit = new FakeUiKit();
        seedMeasures(kit);
        kit.setViewport(360, 640, Insets.ZERO, 1f);

        MatchSettings.MatchLeaves leaves = MatchSettings.build(kit, MatchDraft.defaults());
        kit.layout();

        UiBounds start = leaves.start.bounds();
        UiBounds back = leaves.back.bounds();
        assertTrue(start.width > 0f && start.height > 0f, "Start must layout");
        assertTrue(back.width > 0f && back.height > 0f, "Back must layout");
        assertTrue(start.y >= 0f && start.y + start.height <= 640f, "Start stays on-screen");
        assertTrue(back.y >= 0f && back.y + back.height <= 640f, "Back stays on-screen");
        assertTrue(
                leaves.historyBlind.bounds().y > 640f
                        || leaves.setup30.bounds().y > start.y,
                "clocks or later rows sit below the fold while Start stays pinned");
    }

    @Test
    void applyExclusiveTierSelectsTacticianWithoutDisablingIt() {
        FakeUiKit kit = new FakeUiKit();
        seedMeasures(kit);
        MatchSettings.MatchLeaves leaves =
                MatchSettings.build(kit, OrbColorPalette.Id.RED_YELLOW_BLUE, false);

        MatchSettings.applyExclusiveTier(leaves.tier, true);

        assertTrue(leaves.novice.enabled());
        assertTrue(leaves.tactician.enabled());
        assertTrue(leaves.tactician.selected());
        assertEquals(MatchSettings.ID_TACTICIAN, leaves.tier.selectedId());
    }

    private static void seedMeasures(FakeUiKit kit) {
        kit.seedMeasureAdvance(MatchSettings.TITLE_TEXT, 112f);
        kit.seedMeasureAdvance(MatchSettings.LABEL_START, 40f);
        kit.seedMeasureAdvance(MatchSettings.LABEL_NOVICE, 48f);
        kit.seedMeasureAdvance(MatchSettings.LABEL_TACTICIAN, 72f);
        kit.seedMeasureAdvance(MatchSettings.LABEL_RYB, 32f);
        kit.seedMeasureAdvance(MatchSettings.LABEL_RGB, 32f);
        kit.seedMeasureAdvance(MatchSettings.LABEL_GRID_8, 32f);
        kit.seedMeasureAdvance(MatchSettings.LABEL_GRID_6, 32f);
        kit.seedMeasureAdvance(MatchSettings.LABEL_ORBS_ONLY, 72f);
        kit.seedMeasureAdvance(MatchSettings.LABEL_ORBS_AND_MIRRORS, 112f);
        kit.seedMeasureAdvance(MatchSettings.LABEL_UNLIMITED, 72f);
        kit.seedMeasureAdvance(MatchSettings.LABEL_GUESSES_3, 16f);
        kit.seedMeasureAdvance(MatchSettings.LABEL_GUESSES_5, 16f);
        kit.seedMeasureAdvance(MatchSettings.LABEL_OFF, 24f);
        kit.seedMeasureAdvance(MatchSettings.LABEL_SETUP_30, 32f);
        kit.seedMeasureAdvance(MatchSettings.LABEL_MATCH_3_MIN, 40f);
        kit.seedMeasureAdvance(MatchSettings.LABEL_FULL, 32f);
        kit.seedMeasureAdvance(MatchSettings.LABEL_LAST_3, 48f);
        kit.seedMeasureAdvance(MatchSettings.LABEL_BLIND, 40f);
        kit.seedMeasureAdvance(MatchSettings.CAP_OPPONENT, 64f);
        kit.seedMeasureAdvance(MatchSettings.CAP_PALETTE, 56f);
        kit.seedMeasureAdvance(MatchSettings.CAP_BOARD, 40f);
        kit.seedMeasureAdvance(MatchSettings.CAP_WIN, 24f);
        kit.seedMeasureAdvance(MatchSettings.CAP_GUESSES, 56f);
        kit.seedMeasureAdvance(MatchSettings.CAP_SETUP, 80f);
        kit.seedMeasureAdvance(MatchSettings.CAP_MATCH, 80f);
        kit.seedMeasureAdvance(MatchSettings.CAP_HISTORY, 56f);
        kit.seedMeasureAdvance(MatchSettings.LABEL_BACK, 32f);
    }
}
