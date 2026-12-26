package io.github.worldsmiths.prismatrix;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.worldsmiths.core.FakeEngineServices;
import io.github.worldsmiths.core.FakeInput;
import io.github.worldsmiths.core.FakeScenes;
import io.github.worldsmiths.core.Key;
import io.github.worldsmiths.core.ui.FakeUiKit;
import io.github.worldsmiths.core.ui.UiBounds;
import io.github.worldsmiths.prismatrix.menu.MenuHub;
import io.github.worldsmiths.prismatrix.menu.MatchSettings;
import io.github.worldsmiths.prismatrix.menu.WorldSelect;
import io.github.worldsmiths.prismatrix.pvp.PvpChromeUi;
import io.github.worldsmiths.prismatrix.scenes.SceneNames;
import java.util.List;
import org.junit.jupiter.api.Test;

/** FakeScenes oracles for hub ↔ menus ↔ play hops and UiKit clear on play entry. */
class FakeScenesHopTest {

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
    void createLoadsHubScene() {
        FakeEngineServices services = bootServices(false);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);

        assertEquals(SceneNames.HUB, services.scenes().current().name);
        assertTrue(containsSwitch(services.scenes().commands(), SceneNames.HUB));
        assertTrue(game.menuModeForTest());

        game.dispose();
    }

    @Test
    void hubWorldMatchSettingsPlayAndEscapeHopsRecordSwitchAndNames() {
        FakeEngineServices services = bootServices(true);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);
        FakeInput input = services.input();
        FakeScenes scenes = services.scenes();

        tapMenu(game, input, MenuHub.ID_SETTINGS);
        assertEquals(SceneNames.APP_SETTINGS, scenes.current().name);
        assertTrue(
                containsSwitch(scenes.commands(), SceneNames.APP_SETTINGS),
                "expected SWITCH app-settings");
        pressEscape(input, game);
        assertEquals(SceneNames.HUB, scenes.current().name);

        tapMenu(game, input, MenuHub.ID_PUZZLE);
        assertEquals(SceneNames.WORLD_SELECT, scenes.current().name);

        tapMenu(game, input, WorldSelect.levelId(1));
        assertEquals(SceneNames.PUZZLE, scenes.current().name);
        assertFalse(game.menuModeForTest());
        assertTrue(
                countSwitch(scenes.commands(), SceneNames.PUZZLE) >= 1,
                "puzzle hop must SWITCH");

        pressEscape(input, game);
        assertEquals(SceneNames.HUB, scenes.current().name);
        assertTrue(game.menuModeForTest());

        tapMenu(game, input, MenuHub.ID_PVP);
        assertEquals(SceneNames.MATCH_SETTINGS, scenes.current().name);

        tapMenu(game, input, MatchSettings.ID_START);
        assertEquals(SceneNames.PVP, scenes.current().name);
        assertFalse(game.menuModeForTest());

        pressEscape(input, game);
        assertEquals(SceneNames.PVP, scenes.current().name);
        tapPvpConfirmLeave(game, input);
        assertEquals(SceneNames.HUB, scenes.current().name);

        assertTrue(
                containsSwitch(scenes.commands(), SceneNames.WORLD_SELECT),
                "expected SWITCH world-select");
        assertTrue(
                containsSwitch(scenes.commands(), SceneNames.MATCH_SETTINGS),
                "expected SWITCH match-settings");

        game.dispose();
    }

    @Test
    void playHopClearsUiKitAndOverlayDrawsMenu() {
        FakeEngineServices services = bootServices(true);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);
        FakeUiKit kit = services.uiKit();
        assertTrue(kit.commands().stream().anyMatch(c -> c.kind == FakeUiKit.Command.Kind.CREATE));

        kit.clearCommands();
        game.goToMenuPhase(io.github.worldsmiths.prismatrix.menu.MenuPhase.WORLD_SELECT);
        tapMenu(game, services.input(), WorldSelect.levelId(1));

        assertTrue(
                countUiKitKind(kit.commands(), FakeUiKit.Command.Kind.DISPOSE) >= 1,
                "play entry must clear UiKit");

        game.goToMenuPhase(io.github.worldsmiths.prismatrix.menu.MenuPhase.HUB);
        kit.clearCommands();
        game.renderOverlay();
        assertTrue(
                countUiKitKind(kit.commands(), FakeUiKit.Command.Kind.LAYOUT) >= 1,
                "menu overlay path must layout UiKit");
        assertTrue(
                countUiKitKind(kit.commands(), FakeUiKit.Command.Kind.DRAW_BUTTON) >= 1,
                "menu overlay path must draw UiKit");
        assertNotNull(game.menuButtonBounds(MenuHub.ID_PUZZLE));

        game.dispose();
    }

    private static void tapMenu(PrismatrixGame game, FakeInput input, String leafId) {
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

    private static void tapPvpConfirmLeave(PrismatrixGame game, FakeInput input) {
        game.renderOverlay();
        UiBounds bounds = game.pvpChromeButtonBounds(PvpChromeUi.ID_CONFIRM_LEAVE);
        input.tap((int) bounds.centerX(), (int) bounds.centerY());
        game.update(0.016f);
        input.beginFrame();
        input.release();
        game.update(0.016f);
    }

    private static void pressEscape(FakeInput input, PrismatrixGame game) {
        input.setKeyDown(Key.ESCAPE, true);
        game.update(0.016f);
        input.setKeyDown(Key.ESCAPE, false);
        game.update(0.016f);
    }

    private static FakeEngineServices bootServices(boolean withLevel) {
        FakeEngineServices services = new FakeEngineServices();
        if (withLevel) {
            services.files().putInternal(PrismatrixGame.FIRST_LEVEL_PATH, MINIMAL_LEVEL);
        }
        services.ui().putFont(PrismatrixGame.HUD_FONT);
        PrismatrixTheme.seedFakeTextures(services.textures());
        services.graphics().setSize(800, 600);
        PrismatrixGameTest.seedPackagedStrings(services);
        PrismatrixGameTest.seedHubMeasures(services.uiKit());
        return services;
    }

    private static boolean containsSwitch(List<FakeScenes.Command> commands, String name) {
        return countSwitch(commands, name) >= 1;
    }

    private static int countSwitch(List<FakeScenes.Command> commands, String name) {
        int count = 0;
        for (FakeScenes.Command cmd : commands) {
            if (cmd.kind == FakeScenes.Command.Kind.SWITCH
                    && cmd.scene != null
                    && name.equals(cmd.scene.name)) {
                count += 1;
            }
        }
        return count;
    }

    private static int countUiKitKind(List<FakeUiKit.Command> commands, FakeUiKit.Command.Kind kind) {
        int count = 0;
        for (FakeUiKit.Command command : commands) {
            if (command.kind == kind) {
                count += 1;
            }
        }
        return count;
    }
}