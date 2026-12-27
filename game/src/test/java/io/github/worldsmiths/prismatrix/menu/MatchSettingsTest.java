package io.github.worldsmiths.prismatrix.menu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.worldsmiths.core.FakeDraw2D;
import io.github.worldsmiths.core.FakeEngineServices;
import io.github.worldsmiths.core.Font;
import io.github.worldsmiths.core.ui.FakeUiKit;
import io.github.worldsmiths.core.ui.Insets;
import io.github.worldsmiths.core.ui.RadioGroup;
import io.github.worldsmiths.core.ui.Theme;
import io.github.worldsmiths.core.ui.UiBounds;
import io.github.worldsmiths.prismatrix.PrismatrixTheme;
import io.github.worldsmiths.prismatrix.optics.OrbColorPalette;
import io.github.worldsmiths.prismatrix.pvp.MatchDraft;
import java.util.List;
import org.junit.jupiter.api.Test;

class MatchSettingsTest {

    @Test
    void restyleAuthorsGhostChipCaptionBannerAndPractice() {
        Theme theme = PrismatrixTheme.restyle();

        assertTrue(theme.buttonVariation("ghost") != null, "restyle must author Button ghost");
        assertTrue(theme.radioVariation("chip") != null, "restyle must author Radio chip");
        assertTrue(theme.labelVariation("caption") != null, "restyle must author Label caption");
        assertTrue(theme.labelVariation("banner") != null, "restyle must author Label banner");
        assertTrue(theme.labelVariation("practice") != null, "restyle must author Label practice");
    }

    @Test
    void exclusiveRadioGroupsWrapHorizontallyOn360() {
        FakeUiKit kit = new FakeUiKit();
        seedMeasures(kit);
        kit.setViewport(360, 640, Insets.ZERO, 1f);

        MatchSettings.MatchLeaves leaves = MatchSettings.build(kit, MatchDraft.defaults());
        kit.layout();

        assertWraps(leaves.tier);
        assertWraps(leaves.palette);
        assertWraps(leaves.grid);
        assertWraps(leaves.win);
        assertWraps(leaves.guesses);
        assertWraps(leaves.setup);
        assertWraps(leaves.matchClock);
        assertWraps(leaves.history);
        assertEquals(leaves.novice.bounds().y, leaves.tactician.bounds().y, 0.01f);
        assertTrue(
                leaves.tactician.bounds().x > leaves.novice.bounds().x,
                "Tactician chip sits beside Novice");
    }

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
    void selectedChipStaysEnabledAndLabeled() {
        FakeUiKit kit = new FakeUiKit();
        seedMeasures(kit);

        MatchSettings.MatchLeaves leaves =
                MatchSettings.build(kit, OrbColorPalette.Id.RED_GREEN_BLUE, true);

        assertTrue(leaves.tactician.enabled());
        assertTrue(leaves.tactician.selected());
        assertEquals(MatchSettings.LABEL_TACTICIAN, leaves.tactician.label());
        assertTrue(leaves.rgb.enabled());
        assertTrue(leaves.rgb.selected());
        assertEquals("RGB (hard)", leaves.rgb.label());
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
        assertTrue(start.y > 320f, "Start stays pinned in the bottom dock");
        assertTrue(back.y > start.y, "Back stays pinned below Start");
    }

    @Test
    void exclusiveRadiosUseChipVariation() {
        FakeUiKit kit = new FakeUiKit();
        seedMeasures(kit);

        MatchSettings.MatchLeaves leaves = MatchSettings.build(kit, MatchDraft.defaults());

        assertEquals("chip", leaves.novice.variation());
        assertEquals("chip", leaves.tactician.variation());
        assertEquals("chip", leaves.ryb.variation());
        assertEquals("chip", leaves.rgb.variation());
        assertEquals("chip", leaves.grid8.variation());
        assertEquals("chip", leaves.grid6.variation());
        assertEquals("chip", leaves.orbsOnly.variation());
        assertEquals("chip", leaves.orbsAndMirrors.variation());
        assertEquals("chip", leaves.guessesUnlimited.variation());
        assertEquals("chip", leaves.guesses3.variation());
        assertEquals("chip", leaves.guesses5.variation());
        assertEquals("chip", leaves.setupOff.variation());
        assertEquals("chip", leaves.setup30.variation());
        assertEquals("chip", leaves.matchOff.variation());
        assertEquals("chip", leaves.match3Min.variation());
        assertEquals("chip", leaves.historyFull.variation());
        assertEquals("chip", leaves.historyLast3.variation());
        assertEquals("chip", leaves.historyBlind.variation());
    }

    @Test
    void captionsUseCaptionVariation() {
        FakeUiKit kit = new FakeUiKit();
        seedMeasures(kit);

        MatchSettings.MatchLeaves leaves = MatchSettings.build(kit, MatchDraft.defaults());

        assertEquals("caption", leaves.capOpponent.variation());
        assertEquals("caption", leaves.capPalette.variation());
        assertEquals("caption", leaves.capBoard.variation());
        assertEquals("caption", leaves.capWin.variation());
        assertEquals("caption", leaves.capGuesses.variation());
        assertEquals("caption", leaves.capSetup.variation());
        assertEquals("caption", leaves.capMatch.variation());
        assertEquals("caption", leaves.capHistory.variation());
    }

    @Test
    void rgbChoiceReadsRgbHardAndRybStaysRyb() {
        FakeUiKit kit = new FakeUiKit();
        seedMeasures(kit);

        MatchSettings.MatchLeaves leaves = MatchSettings.build(kit, MatchDraft.defaults());

        assertEquals("RGB (hard)", MatchSettings.LABEL_RGB);
        assertEquals("RGB (hard)", leaves.rgb.label());
        assertEquals("RYB", MatchSettings.LABEL_RYB);
        assertEquals("RYB", leaves.ryb.label());
    }

    @Test
    void backUsesGhostVariation() {
        FakeUiKit kit = new FakeUiKit();
        seedMeasures(kit);

        MatchSettings.MatchLeaves leaves = MatchSettings.build(kit, MatchDraft.defaults());

        assertEquals("ghost", leaves.back.variation());
        assertTrue(leaves.back.enabled());
        assertEquals(MatchSettings.LABEL_BACK, leaves.back.label());
    }

    @Test
    void matchSettingsTitlePanelDrawsWithNineSliceSkin() {
        FakeEngineServices services = new FakeEngineServices();
        services.ui().putFont("fonts/hud.fnt");
        Font font = services.ui().createFont("fonts/hud.fnt");
        FakeUiKit kit = services.uiKit();
        seedMeasures(kit);
        services.textures()
                .putTexture(
                        PrismatrixTheme.PANEL_NINE,
                        PrismatrixTheme.PANEL_NINE_TEXELS,
                        PrismatrixTheme.PANEL_NINE_TEXELS);
        kit.bindMeasure(font);
        kit.setViewport(360, 640, Insets.ZERO, 1f);

        MatchSettings.build(kit, MatchDraft.defaults());
        kit.layout();
        kit.draw(services.draw2d(), font);

        assertTrue(
                containsTexturedRegion(services.draw2d().commands(), PrismatrixTheme.PANEL_NINE),
                "Match settings title Panel must paint Theme nine-slice " + PrismatrixTheme.PANEL_NINE);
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

    private static void assertWraps(RadioGroup group) {
        assertEquals(RadioGroup.Orientation.HORIZONTAL, group.orientation());
        assertTrue(group.wrap(), group.toString() + " must wrap");
    }

    private static void seedMeasures(FakeUiKit kit) {
        kit.seedMeasureAdvance(MatchSettings.TITLE_TEXT, 112f);
        kit.seedMeasureAdvance(MatchSettings.LABEL_START, 40f);
        kit.seedMeasureAdvance(MatchSettings.LABEL_NOVICE, 48f);
        kit.seedMeasureAdvance(MatchSettings.LABEL_TACTICIAN, 72f);
        kit.seedMeasureAdvance(MatchSettings.LABEL_RYB, 32f);
        kit.seedMeasureAdvance(MatchSettings.LABEL_RGB, 80f);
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

    private static boolean containsTexturedRegion(List<FakeDraw2D.Command> commands, String path) {
        for (FakeDraw2D.Command command : commands) {
            if (command.kind == FakeDraw2D.Command.Kind.TEXTURED_REGION && path.equals(command.path)) {
                return true;
            }
        }
        return false;
    }
}
