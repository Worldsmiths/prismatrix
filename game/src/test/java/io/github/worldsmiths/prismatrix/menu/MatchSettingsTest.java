package io.github.worldsmiths.prismatrix.menu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.worldsmiths.core.ui.FakeUiKit;
import io.github.worldsmiths.prismatrix.optics.OrbColorPalette;
import org.junit.jupiter.api.Test;

class MatchSettingsTest {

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
        assertTrue(leaves.colors.enabled());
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
        kit.seedMeasureAdvance(MatchSettings.LABEL_COLORS, 48f);
        kit.seedMeasureAdvance(MatchSettings.LABEL_BACK, 32f);
    }
}
