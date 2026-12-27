package io.github.worldsmiths.prismatrix;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.worldsmiths.core.FakeEngineServices;
import io.github.worldsmiths.core.FakeInput;
import io.github.worldsmiths.core.FakeLocalization;
import io.github.worldsmiths.core.Key;
import io.github.worldsmiths.core.d3.FakeD3;
import java.util.HashMap;
import java.util.Map;
import io.github.worldsmiths.core.ui.FakeUiKit;
import io.github.worldsmiths.core.ui.UiBounds;
import io.github.worldsmiths.prismatrix.menu.AppSettings;
import io.github.worldsmiths.prismatrix.menu.MatchSettings;
import io.github.worldsmiths.prismatrix.optics.PieceType;
import io.github.worldsmiths.prismatrix.optics.Port;
import io.github.worldsmiths.prismatrix.puzzle.PlacementBoard;
import io.github.worldsmiths.prismatrix.pvp.EndReason;
import io.github.worldsmiths.prismatrix.pvp.HistoryMode;
import io.github.worldsmiths.prismatrix.pvp.MatchPhase;
import io.github.worldsmiths.prismatrix.pvp.MatchRules;
import io.github.worldsmiths.prismatrix.pvp.SeatId;
import io.github.worldsmiths.prismatrix.pvp.PvpChromeUi;
import io.github.worldsmiths.prismatrix.pvp.PvpPresentation;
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
        activateMenuId(input, game, MatchSettings.ID_RGB);
        tapMenuButton(input, game, MatchSettings.ID_NOVICE);

        assertEquals(PrismatrixGame.PlayMode.MENU, game.playMode());
        assertEquals(MenuPhase.MATCH_SETTINGS, game.menuPhase());
        assertEquals(OrbColorPalette.Id.RED_GREEN_BLUE, game.menuOrbColors());

        game.dispose();
    }

    @Test
    void defaultStartLaunchesClassicMatch() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);
        FakeInput input = services.input();

        game.goToMenuPhase(MenuPhase.MATCH_SETTINGS);
        tapMenuButton(input, game, MatchSettings.ID_START);

        assertEquals(PrismatrixGame.PlayMode.PVP, game.playMode());
        PvpPresentation presentation = game.pvpPresentationForTest();
        MatchRules rules = presentation.rules();
        assertEquals(false, game.lastPvpTactician());
        assertEquals(OrbColorPalette.Id.RED_YELLOW_BLUE, rules.orbColors());
        assertEquals(8, rules.gridSize());
        assertEquals(false, rules.guessMirrors());
        assertEquals(null, rules.maxGuesses());
        assertEquals(null, rules.setupSeconds());
        assertEquals(null, rules.matchSeconds());
        assertEquals(HistoryMode.FULL, presentation.historyMode());
        assertEquals(8, presentation.secretBoard().gridSize());
        assertTrue(
                presentation.chromeModel().clockLine().isEmpty(),
                "untimed Classic must show no clock: " + presentation.chromeModel().clockLine());

        game.dispose();
    }

    @Test
    void configuredStartLaunchesTheChosenMatch() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);
        FakeInput input = services.input();

        game.goToMenuPhase(MenuPhase.MATCH_SETTINGS);
        activateMenuId(input, game, MatchSettings.ID_TACTICIAN);
        activateMenuId(input, game, MatchSettings.ID_RGB);
        activateMenuId(input, game, MatchSettings.ID_GRID_6);
        activateMenuId(input, game, MatchSettings.ID_ORBS_AND_MIRRORS);
        activateMenuId(input, game, MatchSettings.ID_GUESSES_3);
        activateMenuId(input, game, MatchSettings.ID_SETUP_30);
        activateMenuId(input, game, MatchSettings.ID_MATCH_3_MIN);
        activateMenuId(input, game, MatchSettings.ID_HISTORY_BLIND);
        activateMenuId(input, game, MatchSettings.ID_START);

        assertEquals(PrismatrixGame.PlayMode.PVP, game.playMode());
        PvpPresentation presentation = game.pvpPresentationForTest();
        MatchRules rules = presentation.rules();
        assertEquals(true, game.lastPvpTactician());
        assertEquals(OrbColorPalette.Id.RED_GREEN_BLUE, rules.orbColors());
        assertEquals(6, rules.gridSize());
        assertEquals(true, rules.guessMirrors());
        assertEquals(Integer.valueOf(3), rules.maxGuesses());
        assertEquals(Integer.valueOf(30), rules.setupSeconds());
        assertEquals(Integer.valueOf(180), rules.matchSeconds());
        assertEquals(HistoryMode.BLIND, presentation.historyMode());
        assertEquals(6, presentation.secretBoard().gridSize());
        assertEquals(6, presentation.deductionBoard().gridSize());

        game.dispose();
    }

    @Test
    void timedSetupForfeitsUnreadyHumanAfterAiReadyAtStart() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);
        FakeInput input = services.input();

        game.goToMenuPhase(MenuPhase.MATCH_SETTINGS);
        activateMenuId(input, game, MatchSettings.ID_SETUP_30);
        activateMenuId(input, game, MatchSettings.ID_START);

        PvpPresentation presentation = game.pvpPresentationForTest();
        assertEquals(MatchPhase.SETUP, presentation.kernelPhase());
        assertTrue(presentation.aiReady(), "timed setup Readies the AI at match start");
        assertFalse(presentation.humanReady());

        game.update(30f);

        presentation = game.pvpPresentationForTest();
        assertEquals(MatchPhase.ENDED, presentation.kernelPhase());
        assertEquals(EndReason.FORFEIT, presentation.endReason());
        assertEquals(SeatId.A, presentation.forfeiter());

        game.dispose();
    }

    @Test
    void forfeitResultHubReturnsToHubWithoutLeaveConfirm() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);
        FakeInput input = services.input();

        game.goToMenuPhase(MenuPhase.MATCH_SETTINGS);
        activateMenuId(input, game, MatchSettings.ID_SETUP_30);
        activateMenuId(input, game, MatchSettings.ID_START);
        game.update(30f);
        game.renderOverlay();

        PvpChromeUi.Model result = game.pvpPresentationForTest().chromeModel();
        assertEquals("You lose", result.resultTitle());
        assertEquals(
                "Time forfeit · setup clock",
                result.resultReason(),
                "forfeit modal must name the setup clock, was " + result.resultReason());
        tapPvpChrome(input, game, PvpChromeUi.ID_RESULT_HUB);

        assertEquals(PrismatrixGame.PlayMode.MENU, game.playMode());
        assertEquals(MenuPhase.HUB, game.menuPhase());

        game.dispose();
    }

    @Test
    void rematchRestartsTheSameSixBySixTacticianSettings() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);
        FakeInput input = services.input();

        game.goToMenuPhase(MenuPhase.MATCH_SETTINGS);
        activateMenuId(input, game, MatchSettings.ID_TACTICIAN);
        activateMenuId(input, game, MatchSettings.ID_RGB);
        activateMenuId(input, game, MatchSettings.ID_GRID_6);
        activateMenuId(input, game, MatchSettings.ID_ORBS_AND_MIRRORS);
        activateMenuId(input, game, MatchSettings.ID_GUESSES_3);
        activateMenuId(input, game, MatchSettings.ID_SETUP_30);
        activateMenuId(input, game, MatchSettings.ID_HISTORY_BLIND);
        activateMenuId(input, game, MatchSettings.ID_START);

        game.update(30f);
        game.renderOverlay();
        assertTrue(game.pvpPresentationForTest().chromeModel().resultOpen());
        tapPvpChrome(input, game, PvpChromeUi.ID_REMATCH);

        assertEquals(PrismatrixGame.PlayMode.PVP, game.playMode());
        PvpPresentation rematch = game.pvpPresentationForTest();
        assertEquals(MatchPhase.SETUP, rematch.kernelPhase());
        assertEquals(true, game.lastPvpTactician());
        MatchRules rules = rematch.rules();
        assertEquals(6, rules.gridSize());
        assertEquals(OrbColorPalette.Id.RED_GREEN_BLUE, rules.orbColors());
        assertEquals(true, rules.guessMirrors());
        assertEquals(Integer.valueOf(3), rules.maxGuesses());
        assertEquals(Integer.valueOf(30), rules.setupSeconds());
        assertEquals(HistoryMode.BLIND, rematch.historyMode());
        assertEquals(3, rematch.secretBoard().remainingOrbs());
        assertEquals(4, rematch.secretBoard().remainingMirrors());

        fillClassic6(rematch.secretBoard());
        game.update(0.016f);
        game.renderOverlay();
        tapPvpChrome(input, game, PvpChromeUi.ID_READY);
        reachOwnTurn(game, input);
        String starter = game.pvpPresentationForTest().chromeModel().starterLine();
        assertTrue(
                "You start".equals(starter) || "Opponent starts".equals(starter),
                "Rematch must announce who starts again, was " + starter);

        game.dispose();
    }

    @Test
    void resultAndroidBackDoesNotDismissTheResultOnTheSceneLoop() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);
        FakeInput input = services.input();

        game.goToMenuPhase(MenuPhase.MATCH_SETTINGS);
        activateMenuId(input, game, MatchSettings.ID_SETUP_30);
        activateMenuId(input, game, MatchSettings.ID_START);
        game.update(30f);
        game.renderOverlay();

        pressKey(input, game, Key.BACK);
        pressEscape(input, game);

        assertEquals(PrismatrixGame.PlayMode.PVP, game.playMode());
        assertTrue(game.pvpPresentationForTest().chromeModel().resultOpen());
        assertFalse(game.pvpPresentationForTest().leaveConfirmOpen());

        game.dispose();
    }

    @Test
    void timerForfeitDismissesLeaveConfirmThenOpensTheResult() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);
        FakeInput input = services.input();

        game.goToMenuPhase(MenuPhase.MATCH_SETTINGS);
        activateMenuId(input, game, MatchSettings.ID_SETUP_30);
        activateMenuId(input, game, MatchSettings.ID_START);
        game.update(0.016f);
        game.renderOverlay();
        tapPvpChrome(input, game, PvpChromeUi.ID_LEAVE);
        assertTrue(game.pvpPresentationForTest().leaveConfirmOpen());

        assertDoesNotThrow(() -> game.update(30f));
        game.renderOverlay();

        assertEquals(PrismatrixGame.PlayMode.PVP, game.playMode());
        assertFalse(
                game.pvpPresentationForTest().leaveConfirmOpen(),
                "timer forfeit must dismiss Leave-confirm before the result");
        assertTrue(game.pvpPresentationForTest().chromeModel().resultOpen());
        assertEquals(
                "Time forfeit · setup clock",
                game.pvpPresentationForTest().chromeModel().resultReason());

        game.dispose();
    }

    @Test
    void timedMatchForfeitsFromLiveKernelState() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);
        FakeInput input = services.input();

        game.goToMenuPhase(MenuPhase.MATCH_SETTINGS);
        activateMenuId(input, game, MatchSettings.ID_MATCH_3_MIN);
        activateMenuId(input, game, MatchSettings.ID_START);
        fillClassic(game.pvpPresentationForTest().secretBoard());
        game.update(0.016f);
        game.renderOverlay();
        tapPvpChrome(input, game, PvpChromeUi.ID_READY);
        reachOwnTurn(game, input);

        game.update(180f);

        PvpPresentation presentation = game.pvpPresentationForTest();
        assertEquals(MatchPhase.ENDED, presentation.kernelPhase());
        assertEquals(EndReason.FORFEIT, presentation.endReason());
        assertEquals(
                "Time forfeit · match clock",
                presentation.chromeModel().resultReason(),
                "match-clock forfeit must name the match clock");

        game.dispose();
    }

    @Test
    void guessAtBudgetZeroDisablesGuessAndLeavesFireLegal() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);
        FakeInput input = services.input();

        game.goToMenuPhase(MenuPhase.MATCH_SETTINGS);
        activateMenuId(input, game, MatchSettings.ID_GUESSES_3);
        activateMenuId(input, game, MatchSettings.ID_START);
        fillClassic(game.pvpPresentationForTest().secretBoard());
        game.update(0.016f);
        game.renderOverlay();
        tapPvpChrome(input, game, PvpChromeUi.ID_READY);

        for (int miss = 0; miss < 3; miss++) {
            reachOwnTurn(game, input);
            fillWrongGuess(game.pvpPresentationForTest().deductionBoard());
            game.update(0.016f);
            game.renderOverlay();
            tapPvpChrome(input, game, PvpChromeUi.ID_GUESS);
            pressKey(input, game, Key.ENTER);
        }
        reachOwnTurn(game, input);

        PvpPresentation presentation = game.pvpPresentationForTest();
        assertEquals(Integer.valueOf(0), presentation.guessesLeft());
        assertFalse(presentation.chromeModel().canGuess, "Guess disables at budget 0");
        assertTrue(
                presentation.chromeModel().guessesLeftLine().contains("0"),
                "guess-cap HUD must show own guesses left: "
                        + presentation.chromeModel().guessesLeftLine());
        presentation.practicePort(Port.of(Port.Side.T, 0, 8));
        game.update(0.016f);
        game.renderOverlay();
        assertTrue(presentation.chromeModel().canFire, "Fire stays legal at guess budget 0");
        tapPvpChrome(input, game, PvpChromeUi.ID_FIRE);
        assertEquals(PvpPresentation.UiPhase.FIRE_RESULT, game.pvpPresentationForTest().uiPhase());

        game.dispose();
    }

    @Test
    void configuredMatchStaysPlayableThroughReadyFireAndLeave() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);
        FakeInput input = services.input();

        game.goToMenuPhase(MenuPhase.MATCH_SETTINGS);
        activateMenuId(input, game, MatchSettings.ID_TACTICIAN);
        activateMenuId(input, game, MatchSettings.ID_RGB);
        activateMenuId(input, game, MatchSettings.ID_GRID_6);
        activateMenuId(input, game, MatchSettings.ID_ORBS_AND_MIRRORS);
        activateMenuId(input, game, MatchSettings.ID_GUESSES_3);
        activateMenuId(input, game, MatchSettings.ID_HISTORY_LAST_3);
        activateMenuId(input, game, MatchSettings.ID_START);

        PvpPresentation presentation = game.pvpPresentationForTest();
        assertEquals(6, presentation.secretBoard().gridSize());
        assertEquals(HistoryMode.LAST_3, presentation.historyMode());
        fillClassic6(presentation.secretBoard());
        game.update(0.016f);
        game.renderOverlay();
        tapPvpChrome(input, game, PvpChromeUi.ID_READY);
        reachOwnTurn(game, input);
        game.pvpPresentationForTest().practicePort(Port.of(Port.Side.T, 0, 6));
        game.update(0.016f);
        game.renderOverlay();
        tapPvpChrome(input, game, PvpChromeUi.ID_FIRE);
        assertEquals(PvpPresentation.UiPhase.FIRE_RESULT, game.pvpPresentationForTest().uiPhase());
        pressKey(input, game, Key.ENTER);
        reachOwnTurn(game, input);
        tapPvpChrome(input, game, PvpChromeUi.ID_LEAVE);
        assertTrue(game.pvpPresentationForTest().leaveConfirmOpen());
        game.renderOverlay();
        tapPvpChrome(input, game, PvpChromeUi.ID_CONFIRM_LEAVE);

        assertEquals(PrismatrixGame.PlayMode.MENU, game.playMode());
        assertEquals(MenuPhase.HUB, game.menuPhase());

        game.dispose();
    }

    @Test
    void untimedClassicDoesNotForfeitOnUpdate() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);
        FakeInput input = services.input();

        game.goToMenuPhase(MenuPhase.MATCH_SETTINGS);
        tapMenuButton(input, game, MatchSettings.ID_START);
        game.update(10_000f);

        PvpPresentation presentation = game.pvpPresentationForTest();
        assertEquals(MatchPhase.SETUP, presentation.kernelPhase());
        assertEquals(null, presentation.endReason());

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
        activateMenuId(input, game, MatchSettings.ID_RGB);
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
        // Radio ring: Start → Novice → Tactician → RYB → RGB. Selected Novice stays enabled.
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
    void focusActivateMatchRgbSelectsPaletteWithoutLeavingMenu() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);
        FakeInput input = services.input();

        game.goToMenuPhase(MenuPhase.MATCH_SETTINGS);
        // Radio ring keeps selected Novice focusable; RGB is the fourth Tab.
        pressKey(input, game, Key.TAB);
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
    void focusActivateMatchRgbThenEnterOrSpaceStaysInMenu() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);
        FakeInput input = services.input();

        game.goToMenuPhase(MenuPhase.MATCH_SETTINGS);
        // Radio ring: Start → Novice → Tactician → RYB → RGB
        pressKey(input, game, Key.TAB);
        pressKey(input, game, Key.TAB);
        pressKey(input, game, Key.TAB);
        pressKey(input, game, Key.TAB);
        pressKey(input, game, Key.ENTER);
        assertEquals(OrbColorPalette.Id.RED_GREEN_BLUE, game.menuOrbColors());

        // In-place radio write must not leave focus on Start; following Enter/Space stay RGB.
        pressKey(input, game, Key.ENTER);
        assertEquals(PrismatrixGame.PlayMode.MENU, game.playMode());
        assertEquals(MenuPhase.MATCH_SETTINGS, game.menuPhase());
        assertEquals(OrbColorPalette.Id.RED_GREEN_BLUE, game.menuOrbColors());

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
        activateMenuId(input, game, MatchSettings.ID_RGB);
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
        assertEquals(PrismatrixGame.PlayMode.PVP, game.playMode());
        assertTrue(game.pvpPresentationForTest().leaveConfirmOpen());
        game.renderOverlay();
        tapPvpChrome(services.input(), game, PvpChromeUi.ID_CONFIRM_LEAVE);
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
    void setupLeaveOpensConfirmAndStayKeepsTheMatch() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);
        FakeInput input = services.input();

        game.goToMenuPhase(MenuPhase.MATCH_SETTINGS);
        game.enterPvpForTest(false);
        game.update(0.016f);
        game.renderOverlay();

        tapPvpChrome(input, game, PvpChromeUi.ID_LEAVE);

        assertEquals(PrismatrixGame.PlayMode.PVP, game.playMode());
        assertTrue(game.pvpPresentationForTest().leaveConfirmOpen());
        game.renderOverlay();
        tapPvpChrome(input, game, PvpChromeUi.ID_STAY);

        assertEquals(PrismatrixGame.PlayMode.PVP, game.playMode());
        assertFalse(game.pvpPresentationForTest().leaveConfirmOpen());
        assertEquals(MatchPhase.SETUP, game.pvpPresentationForTest().kernelPhase());

        game.dispose();
    }

    @Test
    void confirmLeaveFromSetupDiscardsMatchAndHidesOpponentSecret() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);
        FakeInput input = services.input();

        game.goToMenuPhase(MenuPhase.MATCH_SETTINGS);
        game.enterPvpForTest(false);
        game.update(0.016f);
        game.renderOverlay();
        tapPvpChrome(input, game, PvpChromeUi.ID_LEAVE);
        game.renderOverlay();
        tapPvpChrome(input, game, PvpChromeUi.ID_CONFIRM_LEAVE);

        assertEquals(PrismatrixGame.PlayMode.MENU, game.playMode());
        assertEquals(MenuPhase.HUB, game.menuPhase());
        assertEquals(SceneNames.HUB, game.activeSceneNameForTest());

        game.dispose();
    }

    @Test
    void setupEscapeOpensConfirmThenLeaveReturnsToHub() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);
        FakeInput input = services.input();

        game.goToMenuPhase(MenuPhase.MATCH_SETTINGS);
        game.enterPvpForTest(false);
        game.update(0.016f);
        game.renderOverlay();

        pressEscape(input, game);
        assertEquals(PrismatrixGame.PlayMode.PVP, game.playMode());
        assertTrue(game.pvpPresentationForTest().leaveConfirmOpen());

        pressEscape(input, game);
        assertEquals(PrismatrixGame.PlayMode.PVP, game.playMode());
        assertFalse(game.pvpPresentationForTest().leaveConfirmOpen());

        pressEscape(input, game);
        game.renderOverlay();
        tapPvpChrome(input, game, PvpChromeUi.ID_CONFIRM_LEAVE);
        assertEquals(PrismatrixGame.PlayMode.MENU, game.playMode());
        assertEquals(MenuPhase.HUB, game.menuPhase());

        game.dispose();
    }

    @Test
    void setupAndroidBackOpensConfirmThenLeaveReturnsToHub() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);
        FakeInput input = services.input();

        game.goToMenuPhase(MenuPhase.MATCH_SETTINGS);
        game.enterPvpForTest(false);
        game.update(0.016f);
        game.renderOverlay();

        pressKey(input, game, Key.BACK);
        assertEquals(PrismatrixGame.PlayMode.PVP, game.playMode());
        assertTrue(game.pvpPresentationForTest().leaveConfirmOpen());

        game.renderOverlay();
        tapPvpChrome(input, game, PvpChromeUi.ID_CONFIRM_LEAVE);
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
        assertEquals(PrismatrixGame.PlayMode.PVP, game.playMode());
        assertTrue(game.pvpPresentationForTest().leaveConfirmOpen());
        game.renderOverlay();
        tapPvpChrome(services.input(), game, PvpChromeUi.ID_CONFIRM_LEAVE);

        assertEquals(PrismatrixGame.PlayMode.MENU, game.playMode());
        assertEquals(MenuPhase.HUB, game.menuPhase());

        game.dispose();
    }

    @Test
    void sceneLoopPvpLeavePressDoesNotPickTheBoard() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);
        services.graphics().setSize(360, 640);
        services.viewport().onWindowResize(360, 640);
        game.syncViewportFromGraphics();

        game.goToMenuPhase(MenuPhase.MATCH_SETTINGS);
        game.enterPvpForTest(false);
        assertEquals(PrismatrixGame.PlayMode.PVP, game.playMode());

        game.renderOverlay();
        game.update(0.016f);
        UiBounds leave = game.pvpChromeButtonBounds(PvpChromeUi.ID_LEAVE);
        FakeD3 d3 = services.d3();
        int picksBefore = countD3Kind(d3.commands(), FakeD3.Command.Kind.CAMERA_PICK_RAY);
        services.input().tap((int) leave.centerX(), (int) leave.centerY());
        game.update(0.016f);
        int picksAfter = countD3Kind(d3.commands(), FakeD3.Command.Kind.CAMERA_PICK_RAY);

        assertEquals(
                picksBefore,
                picksAfter,
                "chrome press stays on chrome and does not pick the board");

        game.dispose();
    }

    @Test
    void pvpChromeIsRetainedAcrossLaterSceneFrames() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);

        game.goToMenuPhase(MenuPhase.MATCH_SETTINGS);
        game.enterPvpForTest(false);
        assertEquals(PrismatrixGame.PlayMode.PVP, game.playMode());

        FakeUiKit kit = services.uiKit();
        kit.clearCommands();
        game.update(0.016f);
        game.render();
        game.renderOverlay();

        assertFalse(
                containsCommand(kit.commands(), FakeUiKit.Command.Kind.CREATE, PvpChromeUi.ID_LEAVE),
                "later PvP frames keep the existing chrome tree");

        game.dispose();
    }

    @Test
    void sceneLoopPvpLeaveActivatesWhenHudChangesBetweenPressAndRelease() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);
        FakeInput input = services.input();

        game.goToMenuPhase(MenuPhase.MATCH_SETTINGS);
        game.enterPvpForTest(false);
        game.renderOverlay();
        game.update(0.016f);
        UiBounds leave = game.pvpChromeButtonBounds(PvpChromeUi.ID_LEAVE);
        input.tap((int) leave.centerX(), (int) leave.centerY());
        game.update(0.016f);
        assertEquals(PrismatrixGame.PlayMode.PVP, game.playMode());
        input.beginFrame();

        assertEquals(
                io.github.worldsmiths.prismatrix.puzzle.PlaceResult.OK,
                game.pvpPresentationForTest().secretBoard().place(0, 0, PieceType.ORB_1));

        input.beginFrame();
        input.release();
        game.update(0.016f);
        game.renderOverlay();

        assertEquals(PrismatrixGame.PlayMode.PVP, game.playMode());
        assertTrue(game.pvpPresentationForTest().leaveConfirmOpen());
        tapPvpChrome(input, game, PvpChromeUi.ID_CONFIRM_LEAVE);

        assertEquals(PrismatrixGame.PlayMode.MENU, game.playMode());
        assertEquals(MenuPhase.HUB, game.menuPhase());

        game.dispose();
    }

    @Test
    void incompletePlacementKeepsReadyDisabledAndShowsRemainingCounts() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);

        game.goToMenuPhase(MenuPhase.MATCH_SETTINGS);
        game.enterPvpForTest(false);
        game.update(0.016f);
        game.renderOverlay();

        PvpPresentation presentation = game.pvpPresentationForTest();
        assertFalse(presentation.chromeModel().canReady, "Ready stays disabled before Classic 3+4");
        String remaining = presentation.chromeModel().remainingLine();
        assertTrue(remaining.contains("Orbs 3 left"), remaining);
        assertTrue(remaining.contains("Mirrors 4 left"), remaining);

        tapPvpChrome(services.input(), game, PvpChromeUi.ID_READY);

        assertEquals(MatchPhase.SETUP, game.pvpPresentationForTest().kernelPhase());
        assertFalse(game.pvpPresentationForTest().humanReady());

        game.dispose();
    }

    @Test
    void placingAnOrbUpdatesRemainingInventoryCounts() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);

        game.goToMenuPhase(MenuPhase.MATCH_SETTINGS);
        game.enterPvpForTest(false);
        assertEquals(
                io.github.worldsmiths.prismatrix.puzzle.PlaceResult.OK,
                game.pvpPresentationForTest().secretBoard().place(0, 0, PieceType.ORB_1));
        game.update(0.016f);
        game.renderOverlay();

        String remaining = game.pvpPresentationForTest().chromeModel().remainingLine();
        assertTrue(remaining.contains("Orbs 2 left"), remaining);
        assertTrue(remaining.contains("Mirrors 4 left"), remaining);
        assertFalse(game.pvpPresentationForTest().chromeModel().canReady);

        game.dispose();
    }

    @Test
    void sceneLoopPvpTrayOrbActivatesDuringSetup() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);

        game.goToMenuPhase(MenuPhase.MATCH_SETTINGS);
        game.enterPvpForTest(false);
        game.update(0.016f);
        game.renderOverlay();

        tapPvpChrome(services.input(), game, PvpChromeUi.ID_TRAY_ORB_1);

        assertEquals(PrismatrixGame.PlayMode.PVP, game.playMode());
        assertEquals(MatchPhase.SETUP, game.pvpPresentationForTest().kernelPhase());
        game.renderOverlay();
        assertTrue(
                game.pvpChromeButtonBounds(PvpChromeUi.ID_TRAY_ORB_1).width > 0f,
                "setup tray stays on screen after a tray tap");

        game.dispose();
    }

    @Test
    void practicePreviewShowsLocalPracticeCopy() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);

        game.goToMenuPhase(MenuPhase.MATCH_SETTINGS);
        game.enterPvpForTest(false);
        PvpPresentation presentation = game.pvpPresentationForTest();
        presentation.practicePort(Port.of(Port.Side.T, 0, 8));
        game.update(0.016f);
        game.renderOverlay();

        assertEquals(PvpChromeUi.PRACTICE_LABEL, presentation.chromeModel().practiceLabel());
        fillClassic(presentation.secretBoard());
        game.update(0.016f);
        game.renderOverlay();
        tapPvpChrome(services.input(), game, PvpChromeUi.ID_READY);
        reachOwnTurn(game, services.input());
        game.pvpPresentationForTest().practicePort(Port.of(Port.Side.T, 0, 8));
        game.update(0.016f);
        game.renderOverlay();
        assertEquals(
                PvpChromeUi.PRACTICE_LABEL,
                game.pvpPresentationForTest().chromeModel().practiceLabel());
        assertFalse(
                game.pvpPresentationForTest().chromeModel().practiceLabel().contains("Fire"),
                "own-turn Practice copy must not read as a scored Fire");
        assertFalse(
                presentation.chromeModel().practiceLabel().contains("Fire"),
                "Practice copy must not read as a scored Fire");

        game.dispose();
    }

    @Test
    void sceneLoopPvpIdsStillActivateAfterRestyle() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);
        FakeInput input = services.input();

        game.goToMenuPhase(MenuPhase.MATCH_SETTINGS);
        game.renderOverlay();
        assertTrue(
                game.menuUi().buttonBounds(MatchSettings.ID_START) != null,
                "Match settings Start id stays after restyle");
        game.enterPvpForTest(false);
        fillClassic(game.pvpPresentationForTest().secretBoard());
        game.update(0.016f);
        game.renderOverlay();

        tapPvpChrome(input, game, PvpChromeUi.ID_READY);
        assertEquals(MatchPhase.PLAYING, game.pvpPresentationForTest().kernelPhase());

        reachOwnTurn(game, input);
        game.pvpPresentationForTest().practicePort(Port.of(Port.Side.T, 0, 8));
        game.update(0.016f);
        game.renderOverlay();
        tapPvpChrome(input, game, PvpChromeUi.ID_FIRE);
        assertEquals(
                PvpPresentation.UiPhase.FIRE_RESULT, game.pvpPresentationForTest().uiPhase());

        game.renderOverlay();
        tapPvpChrome(input, game, PvpChromeUi.ID_LEAVE);
        assertTrue(game.pvpPresentationForTest().leaveConfirmOpen());
        game.renderOverlay();
        tapPvpChrome(input, game, PvpChromeUi.ID_STAY);
        assertFalse(game.pvpPresentationForTest().leaveConfirmOpen());

        game.dispose();
    }

    @Test
    void sceneLoopPvpReadyActivatesAcrossTwoFrames() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);

        game.goToMenuPhase(MenuPhase.MATCH_SETTINGS);
        game.enterPvpForTest(false);
        fillClassic(game.pvpPresentationForTest().secretBoard());
        game.update(0.016f);
        game.renderOverlay();

        tapPvpChrome(services.input(), game, PvpChromeUi.ID_READY);

        assertEquals(MatchPhase.PLAYING, game.pvpPresentationForTest().kernelPhase());

        game.dispose();
    }

    @Test
    void sceneLoopPvpFireActivatesAcrossTwoFrames() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);
        FakeInput input = services.input();

        game.goToMenuPhase(MenuPhase.MATCH_SETTINGS);
        game.enterPvpForTest(false);
        fillClassic(game.pvpPresentationForTest().secretBoard());
        game.update(0.016f);
        game.renderOverlay();
        tapPvpChrome(input, game, PvpChromeUi.ID_READY);
        reachOwnTurn(game, input);

        game.pvpPresentationForTest().practicePort(Port.of(Port.Side.T, 0, 8));
        game.update(0.016f);
        game.renderOverlay();
        tapPvpChrome(input, game, PvpChromeUi.ID_FIRE);

        assertEquals(
                PvpPresentation.UiPhase.FIRE_RESULT, game.pvpPresentationForTest().uiPhase());

        game.dispose();
    }

    @Test
    void sceneLoopPvpGuessActivatesAcrossTwoFrames() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);
        FakeInput input = services.input();

        game.goToMenuPhase(MenuPhase.MATCH_SETTINGS);
        game.enterPvpForTest(false);
        fillClassic(game.pvpPresentationForTest().secretBoard());
        game.update(0.016f);
        game.renderOverlay();
        tapPvpChrome(input, game, PvpChromeUi.ID_READY);
        reachOwnTurn(game, input);

        fillClassic(game.pvpPresentationForTest().deductionBoard());
        game.update(0.016f);
        game.renderOverlay();
        tapPvpChrome(input, game, PvpChromeUi.ID_GUESS);

        assertTrue(
                game.pvpPresentationForTest().uiPhase() != PvpPresentation.UiPhase.OWN_TURN,
                "Guess ends the human turn or the match");

        game.dispose();
    }

    @Test
    void fullNoviceMatchStaysPlayableWithMissAndFullHistory() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);
        FakeInput input = services.input();

        game.goToMenuPhase(MenuPhase.MATCH_SETTINGS);
        tapMenuButton(input, game, MatchSettings.ID_START);
        fillClassic(game.pvpPresentationForTest().secretBoard());
        game.update(0.016f);
        game.renderOverlay();
        tapPvpChrome(input, game, PvpChromeUi.ID_READY);
        reachOwnTurn(game, input);

        assertTrue(
                "You start".equals(game.pvpPresentationForTest().chromeModel().starterLine())
                        || "Opponent starts"
                                .equals(game.pvpPresentationForTest().chromeModel().starterLine()));
        assertEquals(HistoryMode.FULL, game.pvpPresentationForTest().historyMode());

        game.pvpPresentationForTest().practicePort(Port.of(Port.Side.T, 0, 8));
        game.update(0.016f);
        game.renderOverlay();
        tapPvpChrome(input, game, PvpChromeUi.ID_FIRE);
        assertEquals(PvpPresentation.UiPhase.FIRE_RESULT, game.pvpPresentationForTest().uiPhase());
        game.renderOverlay();
        tapPvpChrome(input, game, PvpChromeUi.ID_CONTINUE);
        reachOwnTurn(game, input);

        fillWrongGuess(game.pvpPresentationForTest().deductionBoard());
        game.update(0.016f);
        game.renderOverlay();
        tapPvpChrome(input, game, PvpChromeUi.ID_GUESS);
        assertTrue(
                game.pvpPresentationForTest()
                        .chromeModel()
                        .missBanner()
                        .contains("Guess incorrect — turn lost"));
        reachOwnTurn(game, input);
        assertFalse(game.pvpPresentationForTest().chromeModel().historyLines().isEmpty());
        assertEquals(MatchPhase.PLAYING, game.pvpPresentationForTest().kernelPhase());

        tapPvpChrome(input, game, PvpChromeUi.ID_LEAVE);
        assertTrue(game.pvpPresentationForTest().leaveConfirmOpen());
        game.renderOverlay();
        tapPvpChrome(input, game, PvpChromeUi.ID_CONFIRM_LEAVE);
        assertEquals(PrismatrixGame.PlayMode.MENU, game.playMode());
        assertEquals(MenuPhase.HUB, game.menuPhase());

        game.dispose();
    }

    @Test
    void leaveDuringAiTurnOpensConfirmOnTheSceneLoop() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);
        FakeInput input = services.input();

        game.goToMenuPhase(MenuPhase.MATCH_SETTINGS);
        game.enterPvpForTest(false);
        fillClassic(game.pvpPresentationForTest().secretBoard());
        game.update(0.016f);
        game.renderOverlay();
        tapPvpChrome(input, game, PvpChromeUi.ID_READY);
        reachOwnTurn(game, input);
        game.pvpPresentationForTest().practicePort(Port.of(Port.Side.T, 0, 8));
        game.update(0.016f);
        game.renderOverlay();
        tapPvpChrome(input, game, PvpChromeUi.ID_FIRE);
        game.renderOverlay();
        tapPvpChrome(input, game, PvpChromeUi.ID_CONTINUE);
        assertEquals(PvpPresentation.UiPhase.AI_TURN, game.pvpPresentationForTest().uiPhase());

        tapPvpChrome(input, game, PvpChromeUi.ID_LEAVE);
        assertEquals(
                PvpPresentation.UiPhase.AI_TURN,
                game.pvpPresentationForTest().uiPhase(),
                "Leave during AI turn must confirm before the opponent acts");
        assertTrue(game.pvpPresentationForTest().leaveConfirmOpen());
        game.renderOverlay();
        tapPvpChrome(input, game, PvpChromeUi.ID_STAY);
        assertEquals(PrismatrixGame.PlayMode.PVP, game.playMode());
        assertEquals(MatchPhase.PLAYING, game.pvpPresentationForTest().kernelPhase());

        game.dispose();
    }

    @Test
    void leaveTapAfterMoreThanTwoAiTurnFramesStillOpensConfirm() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);
        FakeInput input = services.input();

        game.goToMenuPhase(MenuPhase.MATCH_SETTINGS);
        game.enterPvpForTest(false);
        fillClassic(game.pvpPresentationForTest().secretBoard());
        game.update(0.016f);
        game.renderOverlay();
        tapPvpChrome(input, game, PvpChromeUi.ID_READY);
        reachOwnTurn(game, input);
        game.pvpPresentationForTest().practicePort(Port.of(Port.Side.T, 0, 8));
        game.update(0.016f);
        game.renderOverlay();
        tapPvpChrome(input, game, PvpChromeUi.ID_FIRE);
        game.renderOverlay();
        tapPvpChrome(input, game, PvpChromeUi.ID_CONTINUE);
        assertEquals(PvpPresentation.UiPhase.AI_TURN, game.pvpPresentationForTest().uiPhase());
        assertEquals(
                PvpChromeUi.LABEL_PHASE_AI, game.pvpPresentationForTest().chromeModel().phaseLine());

        for (int i = 0; i < 5; i++) {
            game.update(0.016f);
            game.renderOverlay();
            input.beginFrame();
        }

        assertEquals(
                PvpPresentation.UiPhase.AI_TURN,
                game.pvpPresentationForTest().uiPhase(),
                "AI must not act before the player can see Opponent playing and tap Leave");
        tapPvpChrome(input, game, PvpChromeUi.ID_LEAVE);
        assertTrue(
                game.pvpPresentationForTest().leaveConfirmOpen(),
                "Leave after more than two AI_TURN frames must still open Confirm");
        assertEquals(
                PvpPresentation.UiPhase.AI_TURN,
                game.pvpPresentationForTest().uiPhase(),
                "Leave must confirm before the opponent acts");

        for (int i = 0; i < 80; i++) {
            game.update(0.016f);
            game.renderOverlay();
            input.beginFrame();
        }
        assertEquals(
                PvpPresentation.UiPhase.AI_TURN,
                game.pvpPresentationForTest().uiPhase(),
                "Leave confirm must pause the AI");

        game.renderOverlay();
        tapPvpChrome(input, game, PvpChromeUi.ID_STAY);
        assertEquals(PrismatrixGame.PlayMode.PVP, game.playMode());
        assertFalse(game.pvpPresentationForTest().leaveConfirmOpen());
        assertEquals(MatchPhase.PLAYING, game.pvpPresentationForTest().kernelPhase());

        reachOwnTurn(game, input);
        assertEquals(PvpPresentation.UiPhase.OWN_TURN, game.pvpPresentationForTest().uiPhase());

        game.dispose();
    }

    @Test
    void timedMatchShowsAClockWhileUntimedClassicDoesNot() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);
        FakeInput input = services.input();

        game.goToMenuPhase(MenuPhase.MATCH_SETTINGS);
        activateMenuId(input, game, MatchSettings.ID_MATCH_3_MIN);
        activateMenuId(input, game, MatchSettings.ID_START);
        fillClassic(game.pvpPresentationForTest().secretBoard());
        game.update(0.016f);
        game.renderOverlay();
        tapPvpChrome(input, game, PvpChromeUi.ID_READY);
        reachOwnTurn(game, input);
        assertFalse(
                game.pvpPresentationForTest().chromeModel().clockLine().isEmpty(),
                "timed match must show a clock");

        game.dispose();
    }

    @Test
    void bSidePortsStayAboveBottomDockOnPhoneWithFullHistory() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);
        services.graphics().setSize(360, 640);
        services.viewport().onWindowResize(360, 640);
        game.syncViewportFromGraphics();
        FakeInput input = services.input();

        game.goToMenuPhase(MenuPhase.MATCH_SETTINGS);
        game.enterPvpForTest(false);
        fillClassic(game.pvpPresentationForTest().secretBoard());
        game.update(0.016f);
        game.render();
        game.renderOverlay();
        tapPvpChrome(input, game, PvpChromeUi.ID_READY);
        reachOwnTurn(game, input);
        game.pvpPresentationForTest().practicePort(Port.of(Port.Side.T, 0, 8));
        game.update(0.016f);
        game.renderOverlay();
        tapPvpChrome(input, game, PvpChromeUi.ID_FIRE);
        pressKey(input, game, Key.ENTER);
        reachOwnTurn(game, input);
        game.render();
        game.renderOverlay();

        PvpPresentation presentation = game.pvpPresentationForTest();
        Port bPort = Port.of(Port.Side.B, 3, 8);
        float portY = presentation.boardViewForTest().screenYOfPort(bPort);
        UiBounds tray = game.pvpChromeButtonBounds(PvpChromeUi.ID_TRAY_ORB_1);
        UiBounds fire = game.pvpChromeButtonBounds(PvpChromeUi.ID_FIRE);
        assertTrue(
                portY < tray.y,
                "B-side port must sit above the tray (portY=" + portY + ", trayY=" + tray.y + ")");
        assertTrue(
                portY < fire.y,
                "B-side port must sit above Fire (portY=" + portY + ", fireY=" + fire.y + ")");
        assertFalse(
                tray.contains(tray.centerX(), portY),
                "bottom tray must not cover the B-side port");

        services.d3()
                .seedPickRay(
                        new io.github.worldsmiths.core.d3.Ray(
                                new io.github.worldsmiths.core.d3.Vec3(
                                        io.github.worldsmiths.prismatrix.puzzle.BoardPlane.cellCenterX(3),
                                        10f,
                                        io.github.worldsmiths.prismatrix.puzzle.BoardPlane.boardExtent(8)
                                                + 0.4f),
                                new io.github.worldsmiths.core.d3.Vec3(0f, -1f, 0f)));
        input.tap((int) tray.centerX(), (int) portY);
        game.update(0.016f);
        input.beginFrame();
        input.release();
        game.update(0.016f);
        assertEquals(bPort, game.pvpPresentationForTest().selectedPort());

        game.dispose();
    }

    @Test
    void liveLeaveOpensConfirmAndStayKeepsTheMatch() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);
        FakeInput input = services.input();

        game.goToMenuPhase(MenuPhase.MATCH_SETTINGS);
        game.enterPvpForTest(false);
        fillClassic(game.pvpPresentationForTest().secretBoard());
        game.update(0.016f);
        game.renderOverlay();
        tapPvpChrome(input, game, PvpChromeUi.ID_READY);
        reachOwnTurn(game, input);

        tapPvpChrome(input, game, PvpChromeUi.ID_LEAVE);
        assertEquals(PrismatrixGame.PlayMode.PVP, game.playMode());
        assertTrue(game.pvpPresentationForTest().leaveConfirmOpen());
        game.renderOverlay();
        tapPvpChrome(input, game, PvpChromeUi.ID_STAY);

        assertEquals(PrismatrixGame.PlayMode.PVP, game.playMode());
        assertFalse(game.pvpPresentationForTest().leaveConfirmOpen());
        assertEquals(MatchPhase.PLAYING, game.pvpPresentationForTest().kernelPhase());

        game.dispose();
    }

    @Test
    void liveEscapeAndAndroidBackConfirmBeforeDiscardingTheMatch() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);
        FakeInput input = services.input();

        game.goToMenuPhase(MenuPhase.MATCH_SETTINGS);
        game.enterPvpForTest(false);
        fillClassic(game.pvpPresentationForTest().secretBoard());
        game.update(0.016f);
        game.renderOverlay();
        tapPvpChrome(input, game, PvpChromeUi.ID_READY);
        reachOwnTurn(game, input);

        pressEscape(input, game);
        assertTrue(game.pvpPresentationForTest().leaveConfirmOpen());
        pressEscape(input, game);
        assertFalse(game.pvpPresentationForTest().leaveConfirmOpen());
        assertEquals(PrismatrixGame.PlayMode.PVP, game.playMode());

        pressKey(input, game, Key.BACK);
        assertTrue(game.pvpPresentationForTest().leaveConfirmOpen());
        game.renderOverlay();
        tapPvpChrome(input, game, PvpChromeUi.ID_CONFIRM_LEAVE);
        assertEquals(PrismatrixGame.PlayMode.MENU, game.playMode());
        assertEquals(MenuPhase.HUB, game.menuPhase());

        game.dispose();
    }

    @Test
    void sceneLoopClassicMatchLeaveReturnsToHub() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);
        FakeInput input = services.input();

        game.goToMenuPhase(MenuPhase.MATCH_SETTINGS);
        game.enterPvpForTest(false);
        fillClassic(game.pvpPresentationForTest().secretBoard());
        game.update(0.016f);
        game.renderOverlay();
        tapPvpChrome(input, game, PvpChromeUi.ID_READY);
        reachOwnTurn(game, input);
        game.pvpPresentationForTest().practicePort(Port.of(Port.Side.T, 0, 8));
        game.update(0.016f);
        game.renderOverlay();
        tapPvpChrome(input, game, PvpChromeUi.ID_FIRE);
        pressKey(input, game, Key.ENTER);
        reachOwnTurn(game, input);

        tapPvpChrome(input, game, PvpChromeUi.ID_LEAVE);
        assertTrue(game.pvpPresentationForTest().leaveConfirmOpen());
        game.renderOverlay();
        tapPvpChrome(input, game, PvpChromeUi.ID_CONFIRM_LEAVE);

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
        PrismatrixTheme.seedFakeTextures(services.textures());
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
        uiKit.seedMeasureAdvance(MatchSettings.LABEL_RYB, 32f);
        uiKit.seedMeasureAdvance(MatchSettings.LABEL_RGB, 80f);
        uiKit.seedMeasureAdvance(MatchSettings.LABEL_GRID_8, 32f);
        uiKit.seedMeasureAdvance(MatchSettings.LABEL_GRID_6, 32f);
        uiKit.seedMeasureAdvance(MatchSettings.LABEL_ORBS_ONLY, 72f);
        uiKit.seedMeasureAdvance(MatchSettings.LABEL_ORBS_AND_MIRRORS, 112f);
        uiKit.seedMeasureAdvance(MatchSettings.LABEL_UNLIMITED, 72f);
        uiKit.seedMeasureAdvance(MatchSettings.LABEL_GUESSES_5, 16f);
        uiKit.seedMeasureAdvance(MatchSettings.LABEL_OFF, 24f);
        uiKit.seedMeasureAdvance(MatchSettings.LABEL_SETUP_30, 32f);
        uiKit.seedMeasureAdvance(MatchSettings.LABEL_MATCH_3_MIN, 40f);
        uiKit.seedMeasureAdvance(MatchSettings.LABEL_FULL, 32f);
        uiKit.seedMeasureAdvance(MatchSettings.LABEL_LAST_3, 48f);
        uiKit.seedMeasureAdvance(MatchSettings.LABEL_BLIND, 40f);
        uiKit.seedMeasureAdvance(MatchSettings.CAP_OPPONENT, 64f);
        uiKit.seedMeasureAdvance(MatchSettings.CAP_PALETTE, 56f);
        uiKit.seedMeasureAdvance(MatchSettings.CAP_BOARD, 40f);
        uiKit.seedMeasureAdvance(MatchSettings.CAP_WIN, 24f);
        uiKit.seedMeasureAdvance(MatchSettings.CAP_GUESSES, 56f);
        uiKit.seedMeasureAdvance(MatchSettings.CAP_SETUP, 80f);
        uiKit.seedMeasureAdvance(MatchSettings.CAP_MATCH, 80f);
        uiKit.seedMeasureAdvance(MatchSettings.CAP_HISTORY, 56f);
        uiKit.seedMeasureAdvance(PvpChromeUi.HUD_STATUS_PLACEHOLDER, 120f);
        uiKit.seedMeasureAdvance(PvpChromeUi.LABEL_READY, 48f);
        uiKit.seedMeasureAdvance(PvpChromeUi.LABEL_FIRE, 32f);
        uiKit.seedMeasureAdvance(PvpChromeUi.LABEL_GUESS, 40f);
        uiKit.seedMeasureAdvance(PvpChromeUi.LABEL_CONTINUE, 64f);
        uiKit.seedMeasureAdvance(PvpChromeUi.LABEL_LEAVE, 40f);
        uiKit.seedMeasureAdvance(PvpChromeUi.LABEL_ORB_1, 16f);
        uiKit.seedMeasureAdvance(PvpChromeUi.LABEL_ORB_2, 16f);
        uiKit.seedMeasureAdvance(PvpChromeUi.LABEL_ORB_2_RGB, 16f);
        uiKit.seedMeasureAdvance(PvpChromeUi.LABEL_ORB_3, 16f);
        // Shared tray glyphs "/" and "\" (puzzle + PvP).
        uiKit.seedMeasureAdvance(PvpChromeUi.LABEL_FORWARD, 16f);
        uiKit.seedMeasureAdvance(PvpChromeUi.LABEL_BACK, 16f);
        uiKit.seedMeasureAdvance(PuzzleChrome.LABEL_VERIFY, 48f);
    }

    private static void activateMenuId(FakeInput input, PrismatrixGame game, String leafId) {
        game.renderOverlay();
        game.menuUi().focusOn(leafId);
        pressKey(input, game, Key.ENTER);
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

    private static void reachOwnTurn(PrismatrixGame game, FakeInput input) {
        for (int i = 0; i < 120; i++) {
            PvpPresentation presentation = game.pvpPresentationForTest();
            if (presentation.uiPhase() == PvpPresentation.UiPhase.OWN_TURN) {
                return;
            }
            if (presentation.uiPhase() == PvpPresentation.UiPhase.FIRE_RESULT
                    || presentation.uiPhase() == PvpPresentation.UiPhase.INCOMING_FIRE
                    || presentation.uiPhase() == PvpPresentation.UiPhase.AI_GUESS_LINGER) {
                pressKey(input, game, Key.ENTER);
            } else {
                game.update(0.016f);
                game.render();
                game.renderOverlay();
                input.beginFrame();
            }
        }
        assertEquals(PvpPresentation.UiPhase.OWN_TURN, game.pvpPresentationForTest().uiPhase());
    }

    private static void fillClassic(PlacementBoard board) {
        board.place(0, 0, PieceType.ORB_1);
        board.place(1, 0, PieceType.ORB_2);
        board.place(2, 0, PieceType.ORB_3);
        board.place(3, 0, PieceType.FORWARD);
        board.place(4, 0, PieceType.FORWARD);
        board.place(5, 0, PieceType.BACK);
        board.place(6, 0, PieceType.BACK);
    }

    private static void fillClassic6(PlacementBoard board) {
        board.place(0, 0, PieceType.ORB_1);
        board.place(1, 0, PieceType.ORB_2);
        board.place(2, 0, PieceType.ORB_3);
        board.place(3, 0, PieceType.FORWARD);
        board.place(4, 0, PieceType.FORWARD);
        board.place(5, 0, PieceType.BACK);
        board.place(0, 1, PieceType.BACK);
    }

    private static void fillWrongGuess(PlacementBoard board) {
        board.place(0, 1, PieceType.ORB_1);
        board.place(1, 1, PieceType.ORB_2);
        board.place(2, 1, PieceType.ORB_3);
        board.place(3, 1, PieceType.FORWARD);
        board.place(4, 1, PieceType.FORWARD);
        board.place(5, 1, PieceType.BACK);
        board.place(6, 1, PieceType.BACK);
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

    private static boolean containsD3Kind(
            List<FakeD3.Command> commands, FakeD3.Command.Kind kind) {
        return countD3Kind(commands, kind) > 0;
    }

    private static int countD3Kind(List<FakeD3.Command> commands, FakeD3.Command.Kind kind) {
        int n = 0;
        for (FakeD3.Command command : commands) {
            if (command.kind == kind) {
                n++;
            }
        }
        return n;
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
