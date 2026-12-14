package io.github.worldsmiths.prismatrix;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.worldsmiths.core.FakeEngineServices;
import io.github.worldsmiths.core.FakeInput;
import io.github.worldsmiths.core.FakeLocalization;
import io.github.worldsmiths.core.Key;
import java.util.HashMap;
import java.util.Map;
import io.github.worldsmiths.core.ui.FakeUiKit;
import io.github.worldsmiths.core.ui.UiBounds;
import io.github.worldsmiths.prismatrix.menu.AppSettings;
import io.github.worldsmiths.prismatrix.menu.MatchSettings;
import io.github.worldsmiths.prismatrix.pvp.PvpChromeUi;
import io.github.worldsmiths.prismatrix.menu.MenuHub;
import io.github.worldsmiths.prismatrix.menu.MenuPhase;
import io.github.worldsmiths.prismatrix.menu.WorldSelect;
import io.github.worldsmiths.prismatrix.optics.OrbColorPalette;
import io.github.worldsmiths.prismatrix.puzzle.PuzzleChrome;
import io.github.worldsmiths.prismatrix.scenes.SceneNames;
import java.util.List;
import org.junit.jupiter.api.Test;

class PrismatrixGameTest {

    private static final String MINIMAL_LEVEL =
            "{"
                    + "\"id\":\"w1-01\","
                    + "\"gridSize\":6,"
                    + "\"mirrorBudget\":1,"
                    + "\"goals\":["
                    + "{\"entryPort\":\"T2\",\"exitPort\":\"L2\",\"colorMask\":0}"
                    + "]"
                    + "}";

    @Test
    void createEstablishesSceneAndSetsPrismatrixTitle() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();

        assertDoesNotThrow(() -> game.create(services));
        assertEquals("Prismatrix", services.graphics().lastTitle());
        assertEquals(SceneNames.HUB, services.scenes().current().name);
        assertTrue(game.menuModeForTest());
        game.renderOverlay();

        assertDoesNotThrow(() -> game.update(0.016f));
        assertDoesNotThrow(() -> game.render());
        assertDoesNotThrow(game::dispose);
    }

    @Test
    void createBindMeasurePrecedesMenuLayout() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);
        assertBindMeasureBeforeLayout(services.uiKit().commands());
        game.dispose();
    }

    @Test
    void pointerOnHubPuzzleOpensWorldSelect() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);

        tapMenuButton(services.input(), game, MenuHub.ID_PUZZLE);

        assertEquals(PrismatrixGame.PlayMode.MENU, game.playMode());
        assertEquals(MenuPhase.WORLD_SELECT, game.menuPhase());

        game.dispose();
    }

    @Test
    void pointerOnHubPvpOpensMatchSettings() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);

        tapMenuButton(services.input(), game, MenuHub.ID_PVP);

        assertEquals(PrismatrixGame.PlayMode.MENU, game.playMode());
        assertEquals(MenuPhase.MATCH_SETTINGS, game.menuPhase());

        game.dispose();
    }

    @Test
    void pointerOnHubSettingsOpensAppSettings() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);

        tapMenuButton(services.input(), game, MenuHub.ID_SETTINGS);

        assertEquals(PrismatrixGame.PlayMode.MENU, game.playMode());
        assertEquals(MenuPhase.APP_SETTINGS, game.menuPhase());

        game.dispose();
    }

    @Test
    void focusActivateOnHubPuzzleOpensWorldSelect() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);

        pressKey(services.input(), game, Key.ENTER);

        assertEquals(PrismatrixGame.PlayMode.MENU, game.playMode());
        assertEquals(MenuPhase.WORLD_SELECT, game.menuPhase());

        game.dispose();
    }

    @Test
    void focusTabThenSpaceOpensMatchSettings() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);
        FakeInput input = services.input();

        pressKey(input, game, Key.TAB);
        pressKey(input, game, Key.SPACE);

        assertEquals(PrismatrixGame.PlayMode.MENU, game.playMode());
        assertEquals(MenuPhase.MATCH_SETTINGS, game.menuPhase());

        game.dispose();
    }

    @Test
    void focusTabTwiceThenEnterOpensAppSettings() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);
        FakeInput input = services.input();

        pressKey(input, game, Key.TAB);
        pressKey(input, game, Key.TAB);
        pressKey(input, game, Key.ENTER);

        assertEquals(PrismatrixGame.PlayMode.MENU, game.playMode());
        assertEquals(MenuPhase.APP_SETTINGS, game.menuPhase());

        game.dispose();
    }

    @Test
    void digitsOnHubOpenStubPhases() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);
        FakeInput input = services.input();

        pressKey(input, game, Key.NUM_1);
        assertEquals(MenuPhase.WORLD_SELECT, game.menuPhase());
        assertEquals(PrismatrixGame.PlayMode.MENU, game.playMode());

        game.goToMenuPhase(MenuPhase.HUB);
        pressKey(input, game, Key.NUM_2);
        assertEquals(MenuPhase.MATCH_SETTINGS, game.menuPhase());
        assertEquals(PrismatrixGame.PlayMode.MENU, game.playMode());

        game.goToMenuPhase(MenuPhase.HUB);
        pressKey(input, game, Key.NUM_3);
        assertEquals(MenuPhase.APP_SETTINGS, game.menuPhase());
        assertEquals(PrismatrixGame.PlayMode.MENU, game.playMode());

        game.dispose();
    }

    @Test
    void digitsOnStubPhasesAreNoOp() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);
        FakeInput input = services.input();

        game.goToMenuPhase(MenuPhase.MATCH_SETTINGS);
        pressKey(input, game, Key.NUM_1);
        pressKey(input, game, Key.NUM_2);
        pressKey(input, game, Key.NUM_3);

        assertEquals(MenuPhase.MATCH_SETTINGS, game.menuPhase());
        assertEquals(PrismatrixGame.PlayMode.MENU, game.playMode());

        game.dispose();
    }

    @Test
    void keyCDoesNotToggleMenuOrbColors() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);
        FakeInput input = services.input();

        assertEquals(OrbColorPalette.Id.RED_YELLOW_BLUE, game.menuOrbColors());
        pressKey(input, game, Key.C);
        assertEquals(OrbColorPalette.Id.RED_YELLOW_BLUE, game.menuOrbColors());

        game.dispose();
    }

    @Test
    void pointerOnWorldLevel01EntersPuzzle() {
        FakeEngineServices services = bootServices(true);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);

        game.goToMenuPhase(MenuPhase.WORLD_SELECT);
        tapMenuButton(services.input(), game, WorldSelect.levelId(1));

        assertEquals(PrismatrixGame.PlayMode.PUZZLE, game.playMode());
        assertEquals("levels/w1/01.json", game.selectedLevelPath());

        game.dispose();
    }

    @Test
    void focusActivateOnWorldLevel01EntersPuzzle() {
        FakeEngineServices services = bootServices(true);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);

        game.goToMenuPhase(MenuPhase.WORLD_SELECT);
        pressKey(services.input(), game, Key.ENTER);

        assertEquals(PrismatrixGame.PlayMode.PUZZLE, game.playMode());

        game.dispose();
    }

    @Test
    void worldSelectLevels01Through05SetPackagedPaths() {
        for (int level = 1; level <= 5; level++) {
            FakeEngineServices services = bootServices(false);
            String path = "levels/w1/" + String.format("%02d", level) + ".json";
            services.files().putInternal(path, MINIMAL_LEVEL);
            PrismatrixGame game = new PrismatrixGame();
            game.create(services);

            game.goToMenuPhase(MenuPhase.WORLD_SELECT);
            tapMenuButton(services.input(), game, WorldSelect.levelId(level));

            assertEquals(PrismatrixGame.PlayMode.PUZZLE, game.playMode());
            assertEquals(path, game.selectedLevelPath());

            game.dispose();
        }
    }

    @Test
    void pointerOnWorldBackReturnsToHub() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);

        game.goToMenuPhase(MenuPhase.WORLD_SELECT);
        tapMenuButton(services.input(), game, WorldSelect.ID_BACK);

        assertEquals(PrismatrixGame.PlayMode.MENU, game.playMode());
        assertEquals(MenuPhase.HUB, game.menuPhase());

        game.dispose();
    }

    @Test
    void focusActivateOnWorldBackReturnsToHub() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);
        FakeInput input = services.input();

        game.goToMenuPhase(MenuPhase.WORLD_SELECT);
        for (int i = 0; i < 5; i++) {
            pressKey(input, game, Key.TAB);
        }
        pressKey(input, game, Key.ENTER);

        assertEquals(PrismatrixGame.PlayMode.MENU, game.playMode());
        assertEquals(MenuPhase.HUB, game.menuPhase());

        game.dispose();
    }

    @Test
    void matchTierAndColorsWithoutStartStayInMenu() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);
        FakeInput input = services.input();

        game.goToMenuPhase(MenuPhase.MATCH_SETTINGS);
        tapMenuButton(input, game, MatchSettings.ID_TACTICIAN);
        tapMenuButton(input, game, MatchSettings.ID_COLORS);
        tapMenuButton(input, game, MatchSettings.ID_NOVICE);

        assertEquals(PrismatrixGame.PlayMode.MENU, game.playMode());
        assertEquals(MenuPhase.MATCH_SETTINGS, game.menuPhase());
        assertEquals(OrbColorPalette.Id.RED_GREEN_BLUE, game.menuOrbColors());

        game.dispose();
    }

    @Test
    void matchStartAfterNoviceEntersPvpNovice() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);
        FakeInput input = services.input();

        game.goToMenuPhase(MenuPhase.MATCH_SETTINGS);
        tapMenuButton(input, game, MatchSettings.ID_NOVICE);
        tapMenuButton(input, game, MatchSettings.ID_START);

        assertEquals(PrismatrixGame.PlayMode.PVP, game.playMode());
        assertEquals(false, game.lastPvpTactician());
        assertEquals(OrbColorPalette.Id.RED_YELLOW_BLUE, game.menuOrbColors());

        game.dispose();
    }

    @Test
    void matchStartAfterTacticianEntersPvpTactician() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);
        FakeInput input = services.input();

        game.goToMenuPhase(MenuPhase.MATCH_SETTINGS);
        tapMenuButton(input, game, MatchSettings.ID_TACTICIAN);
        tapMenuButton(input, game, MatchSettings.ID_START);

        assertEquals(PrismatrixGame.PlayMode.PVP, game.playMode());
        assertEquals(true, game.lastPvpTactician());

        game.dispose();
    }

    @Test
    void matchColorsThenStartAppliesToggledPalette() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);
        FakeInput input = services.input();

        game.goToMenuPhase(MenuPhase.MATCH_SETTINGS);
        assertEquals(OrbColorPalette.Id.RED_YELLOW_BLUE, game.menuOrbColors());
        tapMenuButton(input, game, MatchSettings.ID_COLORS);
        assertEquals(OrbColorPalette.Id.RED_GREEN_BLUE, game.menuOrbColors());
        tapMenuButton(input, game, MatchSettings.ID_START);

        assertEquals(PrismatrixGame.PlayMode.PVP, game.playMode());
        assertEquals(OrbColorPalette.Id.RED_GREEN_BLUE, game.menuOrbColors());
        assertEquals(false, game.lastPvpTactician());

        game.dispose();
    }

    @Test
    void escapeFromMatchSettingsReturnsToHub() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);

        game.goToMenuPhase(MenuPhase.MATCH_SETTINGS);
        pressEscape(services.input(), game);

        assertEquals(PrismatrixGame.PlayMode.MENU, game.playMode());
        assertEquals(MenuPhase.HUB, game.menuPhase());

        game.dispose();
    }

    @Test
    void focusActivateOnMatchStartEntersPvpNovice() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);

        game.goToMenuPhase(MenuPhase.MATCH_SETTINGS);
        pressKey(services.input(), game, Key.ENTER);

        assertEquals(PrismatrixGame.PlayMode.PVP, game.playMode());
        assertEquals(false, game.lastPvpTactician());
        assertEquals(OrbColorPalette.Id.RED_YELLOW_BLUE, game.menuOrbColors());

        game.dispose();
    }

    @Test
    void focusActivateMatchTacticianThenStartEntersPvpTactician() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);
        FakeInput input = services.input();

        game.goToMenuPhase(MenuPhase.MATCH_SETTINGS);
        // Focus ring: Start → Novice → Tactician → Colors → Back
        pressKey(input, game, Key.TAB);
        pressKey(input, game, Key.TAB);
        pressKey(input, game, Key.ENTER);
        game.menuUi().focusOn(MatchSettings.ID_START);
        pressKey(input, game, Key.ENTER);

        assertEquals(PrismatrixGame.PlayMode.PVP, game.playMode());
        assertEquals(true, game.lastPvpTactician());

        game.dispose();
    }

    @Test
    void focusActivateMatchColorsTogglesPaletteWithoutLeavingMenu() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);
        FakeInput input = services.input();

        game.goToMenuPhase(MenuPhase.MATCH_SETTINGS);
        pressKey(input, game, Key.TAB);
        pressKey(input, game, Key.TAB);
        pressKey(input, game, Key.TAB);
        pressKey(input, game, Key.ENTER);

        assertEquals(PrismatrixGame.PlayMode.MENU, game.playMode());
        assertEquals(MenuPhase.MATCH_SETTINGS, game.menuPhase());
        assertEquals(OrbColorPalette.Id.RED_GREEN_BLUE, game.menuOrbColors());

        game.dispose();
    }

    @Test
    void focusActivateMatchColorsThenEnterOrSpaceStaysInMenu() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);
        FakeInput input = services.input();

        game.goToMenuPhase(MenuPhase.MATCH_SETTINGS);
        // Focus ring: Start → Novice → Tactician → Colors → Back
        pressKey(input, game, Key.TAB);
        pressKey(input, game, Key.TAB);
        pressKey(input, game, Key.TAB);
        pressKey(input, game, Key.ENTER);
        assertEquals(OrbColorPalette.Id.RED_GREEN_BLUE, game.menuOrbColors());

        // Rebuild must not leave focus on Start; following Enter/Space must not commit PvP.
        pressKey(input, game, Key.ENTER);
        assertEquals(PrismatrixGame.PlayMode.MENU, game.playMode());
        assertEquals(MenuPhase.MATCH_SETTINGS, game.menuPhase());
        assertEquals(OrbColorPalette.Id.RED_YELLOW_BLUE, game.menuOrbColors());

        pressKey(input, game, Key.SPACE);
        assertEquals(PrismatrixGame.PlayMode.MENU, game.playMode());
        assertEquals(MenuPhase.MATCH_SETTINGS, game.menuPhase());
        assertEquals(OrbColorPalette.Id.RED_GREEN_BLUE, game.menuOrbColors());

        game.dispose();
    }

    @Test
    void matchTacticianThenColorsThenStartKeepsTacticianDraft() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);
        FakeInput input = services.input();

        game.goToMenuPhase(MenuPhase.MATCH_SETTINGS);
        tapMenuButton(input, game, MatchSettings.ID_TACTICIAN);
        tapMenuButton(input, game, MatchSettings.ID_COLORS);
        tapMenuButton(input, game, MatchSettings.ID_START);

        assertEquals(PrismatrixGame.PlayMode.PVP, game.playMode());
        assertEquals(true, game.lastPvpTactician());
        assertEquals(OrbColorPalette.Id.RED_GREEN_BLUE, game.menuOrbColors());

        game.dispose();
    }

    @Test
    void hubPointerAndFocusRecordFakeUiKitHitAndActivateIds() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);
        FakeUiKit uiKit = services.uiKit();

        assertTrue(
                containsCommand(uiKit.commands(), FakeUiKit.Command.Kind.CREATE, MenuHub.ID_PUZZLE),
                "CREATE hub-puzzle");
        assertTrue(
                containsCommand(uiKit.commands(), FakeUiKit.Command.Kind.CREATE, MenuHub.ID_PVP),
                "CREATE hub-pvp");
        assertTrue(
                containsCommand(
                        uiKit.commands(), FakeUiKit.Command.Kind.CREATE, MenuHub.ID_SETTINGS),
                "CREATE hub-settings");

        uiKit.clearCommands();
        tapMenuButton(services.input(), game, MenuHub.ID_PUZZLE);
        assertTrue(
                containsCommand(uiKit.commands(), FakeUiKit.Command.Kind.HIT, MenuHub.ID_PUZZLE),
                "HIT hub-puzzle");
        assertEquals(MenuPhase.WORLD_SELECT, game.menuPhase());

        game.goToMenuPhase(MenuPhase.HUB);
        uiKit.clearCommands();
        pressKey(services.input(), game, Key.ENTER);
        assertTrue(
                containsCommand(
                        uiKit.commands(), FakeUiKit.Command.Kind.ACTIVATE, MenuHub.ID_PUZZLE),
                "ACTIVATE hub-puzzle");
        assertEquals(MenuPhase.WORLD_SELECT, game.menuPhase());

        game.dispose();
    }

    @Test
    void pointerOnSettingsBackReturnsToHub() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);

        game.goToMenuPhase(MenuPhase.APP_SETTINGS);
        tapMenuButton(services.input(), game, AppSettings.ID_BACK);

        assertEquals(PrismatrixGame.PlayMode.MENU, game.playMode());
        assertEquals(MenuPhase.HUB, game.menuPhase());

        game.dispose();
    }

    @Test
    void focusActivateOnSettingsBackReturnsToHub() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);

        game.goToMenuPhase(MenuPhase.APP_SETTINGS);
        game.menuUi().focusOn(AppSettings.ID_BACK);
        pressKey(services.input(), game, Key.ENTER);

        assertEquals(PrismatrixGame.PlayMode.MENU, game.playMode());
        assertEquals(MenuPhase.HUB, game.menuPhase());

        game.dispose();
    }

    @Test
    void escapeFromStubPhasesReturnsToHub() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);
        FakeInput input = services.input();

        for (MenuPhase stub :
                new MenuPhase[] {
                    MenuPhase.WORLD_SELECT, MenuPhase.MATCH_SETTINGS, MenuPhase.APP_SETTINGS
                }) {
            game.goToMenuPhase(stub);
            assertEquals(PrismatrixGame.PlayMode.MENU, game.playMode());
            assertEquals(stub, game.menuPhase());

            pressEscape(input, game);

            assertEquals(PrismatrixGame.PlayMode.MENU, game.playMode());
            assertEquals(MenuPhase.HUB, game.menuPhase());
        }

        game.dispose();
    }

    @Test
    void escapeFromPlayReturnsToMenuHubNotPriorStub() {
        FakeEngineServices services = bootServices(true);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);

        game.goToMenuPhase(MenuPhase.WORLD_SELECT);
        game.enterPuzzleForTest();
        assertEquals(PrismatrixGame.PlayMode.PUZZLE, game.playMode());

        pressEscape(services.input(), game);
        assertEquals(PrismatrixGame.PlayMode.MENU, game.playMode());
        assertEquals(MenuPhase.HUB, game.menuPhase());

        game.goToMenuPhase(MenuPhase.MATCH_SETTINGS);
        game.enterPvpForTest(false);
        assertEquals(PrismatrixGame.PlayMode.PVP, game.playMode());

        pressEscape(services.input(), game);
        assertEquals(PrismatrixGame.PlayMode.MENU, game.playMode());
        assertEquals(MenuPhase.HUB, game.menuPhase());

        game.dispose();
    }

    @Test
    void pointerOnMatchSettingsBackReturnsToHub() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);

        game.goToMenuPhase(MenuPhase.MATCH_SETTINGS);
        tapMenuButton(services.input(), game, MatchSettings.ID_BACK);

        assertEquals(PrismatrixGame.PlayMode.MENU, game.playMode());
        assertEquals(MenuPhase.HUB, game.menuPhase());

        game.dispose();
    }

    @Test
    void pointerOnPuzzleBackReturnsToHubWithoutEscape() {
        FakeEngineServices services = bootServices(true);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);

        game.goToMenuPhase(MenuPhase.WORLD_SELECT);
        game.enterPuzzleForTest();
        assertEquals(PrismatrixGame.PlayMode.PUZZLE, game.playMode());

        tapPuzzleChrome(services.input(), game, PuzzleChrome.ID_LEAVE);

        assertEquals(PrismatrixGame.PlayMode.MENU, game.playMode());
        assertEquals(MenuPhase.HUB, game.menuPhase());

        game.dispose();
    }

    @Test
    void pointerOnPvpBackReturnsToHubWithoutEscape() {
        FakeEngineServices services = bootServices(true);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);

        game.goToMenuPhase(MenuPhase.MATCH_SETTINGS);
        game.enterPvpForTest(false);
        assertEquals(PrismatrixGame.PlayMode.PVP, game.playMode());

        tapPvpChrome(services.input(), game, PvpChromeUi.ID_LEAVE);

        assertEquals(PrismatrixGame.PlayMode.MENU, game.playMode());
        assertEquals(MenuPhase.HUB, game.menuPhase());

        game.dispose();
    }

    @Test
    void escapeOnHubIsNoOp() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);
        FakeInput input = services.input();

        assertEquals(PrismatrixGame.PlayMode.MENU, game.playMode());
        assertEquals(MenuPhase.HUB, game.menuPhase());

        pressEscape(input, game);

        assertEquals(PrismatrixGame.PlayMode.MENU, game.playMode());
        assertEquals(MenuPhase.HUB, game.menuPhase());

        game.dispose();
    }

    private static FakeEngineServices bootServices(boolean withLevel) {
        FakeEngineServices services = new FakeEngineServices();
        if (withLevel) {
            services.files().putInternal(PrismatrixGame.FIRST_LEVEL_PATH, MINIMAL_LEVEL);
        }
        services.ui().putFont(PrismatrixGame.HUD_FONT);
        services.graphics().setSize(800, 600);
        PlayMetrics.configurePhoneViewport(services.viewport());
        services.viewport().onWindowResize(800, 600);
        seedPackagedStrings(services);
        seedHubMeasures(services.uiKit());
        return services;
    }

    static void seedPackagedStrings(FakeEngineServices services) {
        services.files().putInternal(PrismatrixGame.STRINGS_PATH, PACKAGED_SETTINGS_CSV);
        FakeLocalization loc = services.localization();
        Map<String, String> en = new HashMap<String, String>();
        en.put(AppSettings.TR_TITLE, "Settings");
        en.put(AppSettings.TR_MUSIC, "Music");
        en.put(AppSettings.TR_VOLUME, "Volume");
        en.put(AppSettings.TR_LOCALE_TOGGLE, "Español");
        Map<String, String> es = new HashMap<String, String>();
        es.put(AppSettings.TR_TITLE, "Ajustes");
        es.put(AppSettings.TR_MUSIC, "Música");
        es.put(AppSettings.TR_VOLUME, "Volumen");
        es.put(AppSettings.TR_LOCALE_TOGGLE, "English");
        loc.putTable("en", en);
        loc.putTable("es", es);
    }

    private static final String PACKAGED_SETTINGS_CSV =
            "key,en,es\n"
                    + "settings.title,Settings,Ajustes\n"
                    + "settings.music,Music,Música\n"
                    + "settings.volume,Volume,Volumen\n"
                    + "settings.locale_toggle,Español,English\n";

    static void seedHubMeasures(FakeUiKit uiKit) {
        uiKit.seedMeasureAdvance(MenuHub.TITLE_TEXT, 96f);
        uiKit.seedMeasureAdvance(MenuHub.LABEL_PUZZLE, 48f);
        uiKit.seedMeasureAdvance(MenuHub.LABEL_PVP, 32f);
        uiKit.seedMeasureAdvance(MenuHub.LABEL_SETTINGS, 64f);
        uiKit.seedMeasureAdvance(WorldSelect.TITLE_TEXT, 96f);
        // Shared label text "Back" (World Select / Match / puzzle leave / PvP leave).
        uiKit.seedMeasureAdvance(WorldSelect.LABEL_BACK, 40f);
        for (int i = 1; i <= 5; i++) {
            uiKit.seedMeasureAdvance(WorldSelect.levelLabel(i), 32f);
        }
        uiKit.seedMeasureAdvance("Ajustes", 80f);
        uiKit.seedMeasureAdvance("Music", 56f);
        uiKit.seedMeasureAdvance("Música", 64f);
        uiKit.seedMeasureAdvance("Volume", 64f);
        uiKit.seedMeasureAdvance("Volumen", 72f);
        uiKit.seedMeasureAdvance("Español", 72f);
        uiKit.seedMeasureAdvance("English", 64f);
        uiKit.seedMeasureAdvance(MatchSettings.TITLE_TEXT, 112f);
        uiKit.seedMeasureAdvance(MatchSettings.LABEL_START, 40f);
        uiKit.seedMeasureAdvance(MatchSettings.LABEL_NOVICE, 48f);
        uiKit.seedMeasureAdvance(MatchSettings.LABEL_TACTICIAN, 72f);
        uiKit.seedMeasureAdvance(MatchSettings.LABEL_COLORS, 48f);
        uiKit.seedMeasureAdvance(PvpChromeUi.HUD_STATUS_PLACEHOLDER, 120f);
        uiKit.seedMeasureAdvance(PvpChromeUi.LABEL_READY, 48f);
        uiKit.seedMeasureAdvance(PvpChromeUi.LABEL_FIRE, 32f);
        uiKit.seedMeasureAdvance(PvpChromeUi.LABEL_GUESS, 40f);
        uiKit.seedMeasureAdvance(PvpChromeUi.LABEL_ORB_1, 16f);
        uiKit.seedMeasureAdvance(PvpChromeUi.LABEL_ORB_2, 16f);
        uiKit.seedMeasureAdvance(PvpChromeUi.LABEL_ORB_3, 16f);
        // Shared tray glyphs "/" and "\" (puzzle + PvP).
        uiKit.seedMeasureAdvance(PvpChromeUi.LABEL_FORWARD, 16f);
        uiKit.seedMeasureAdvance(PvpChromeUi.LABEL_BACK, 16f);
        uiKit.seedMeasureAdvance(PuzzleChrome.LABEL_VERIFY, 48f);
    }

    private static void tapMenuButton(FakeInput input, PrismatrixGame game, String leafId) {
        game.renderOverlay();
        UiBounds bounds = game.menuButtonBounds(leafId);
        int cx = (int) bounds.centerX();
        int cy = (int) bounds.centerY();
        input.tap(cx, cy);
        game.update(0.016f);
        input.beginFrame();
        input.release();
        game.update(0.016f);
    }

    private static void tapPuzzleChrome(FakeInput input, PrismatrixGame game, String leafId) {
        game.renderOverlay();
        UiBounds bounds = game.puzzleChromeButtonBounds(leafId);
        input.tap((int) bounds.centerX(), (int) bounds.centerY());
        game.update(0.016f);
        input.beginFrame();
        input.release();
        game.update(0.016f);
    }

    private static void tapPvpChrome(FakeInput input, PrismatrixGame game, String leafId) {
        game.renderOverlay();
        UiBounds bounds = game.pvpChromeButtonBounds(leafId);
        input.tap((int) bounds.centerX(), (int) bounds.centerY());
        game.update(0.016f);
        input.beginFrame();
        input.release();
        game.update(0.016f);
    }

    private static void pressEscape(FakeInput input, PrismatrixGame game) {
        pressKey(input, game, Key.ESCAPE);
    }

    private static void pressKey(FakeInput input, PrismatrixGame game, Key key) {
        input.setKeyDown(key, true);
        game.update(0.016f);
        input.setKeyDown(key, false);
        game.update(0.016f);
    }

    private static boolean containsCommand(
            List<FakeUiKit.Command> commands, FakeUiKit.Command.Kind kind, String id) {
        for (FakeUiKit.Command command : commands) {
            if (command.kind == kind && id.equals(command.id)) {
                return true;
            }
        }
        return false;
    }

    private static void assertBindMeasureBeforeLayout(List<FakeUiKit.Command> commands) {
        int bind = -1;
        int layout = -1;
        for (int i = 0; i < commands.size(); i++) {
            FakeUiKit.Command.Kind kind = commands.get(i).kind;
            if (kind == FakeUiKit.Command.Kind.BIND_MEASURE && bind < 0) {
                bind = i;
            }
            if (kind == FakeUiKit.Command.Kind.LAYOUT && layout < 0) {
                layout = i;
            }
        }
        assertTrue(bind >= 0, "create must call bindMeasure when HUD Font exists");
        assertTrue(layout >= 0, "create must layout UiKit");
        assertTrue(bind < layout, "bindMeasure must precede layout");
    }
}
