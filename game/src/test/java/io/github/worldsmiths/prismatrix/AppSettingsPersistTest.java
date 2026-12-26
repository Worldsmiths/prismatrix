package io.github.worldsmiths.prismatrix;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.worldsmiths.core.FakeEngineServices;
import io.github.worldsmiths.core.FakeSave;
import io.github.worldsmiths.core.Key;
import io.github.worldsmiths.core.ui.FakeUiKit;
import io.github.worldsmiths.prismatrix.menu.AppSettings;
import io.github.worldsmiths.prismatrix.menu.MenuPhase;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** AC8: App Settings locale/prefs persist across pause + fresh services bag. */
class AppSettingsPersistTest {

    @Test
    void emptyStoreUsesDefaultLocaleAndPrefs() {
        Map<String, Object> durable = new HashMap<String, Object>();
        FakeEngineServices services = seededServices(durable);
        PrismatrixGame game = new PrismatrixGame();
        game.create(services);

        assertEquals("en", services.localization().locale());
        assertEquals(1f, services.save().getFloat(AppSettings.KEY_MUSIC, 1f), 0.0001f);
        assertEquals(0.5f, services.save().getFloat(AppSettings.KEY_VOLUME, 0.5f), 0.0001f);

        game.dispose();
    }

    @Test
    void pauseFlushesLocaleAndPrefsOnFreshBag() {
        Map<String, Object> durable = new HashMap<String, Object>();

        FakeEngineServices bagA = seededServices(durable);
        PrismatrixGame sessionA = new PrismatrixGame();
        sessionA.create(bagA);
        openAppSettingsAndFlipMusicOff(bagA, sessionA);
        stepVolumeRight(bagA, sessionA);
        toggleLocaleViaSettings(bagA, sessionA);
        sessionA.pause();

        assertTrue(
                containsFlush(bagA.save().commands()),
                "pause must flush Save before next session");

        FakeEngineServices bagB = seededServices(durable);
        PrismatrixGame sessionB = new PrismatrixGame();
        sessionB.create(bagB);

        assertEquals("es", bagB.localization().locale());
        assertEquals(0f, bagB.save().getFloat(AppSettings.KEY_MUSIC, 1f), 0.0001f);
        assertTrue(
                bagB.save().getFloat(AppSettings.KEY_VOLUME, 0f) > 0.5f + 0.0001f,
                "volume should restore stepped value after pause");

        sessionB.dispose();
    }

    @Test
    void unflushedPutsAreNotRestoredOnFreshBag() {
        Map<String, Object> durable = new HashMap<String, Object>();

        FakeEngineServices bagA = seededServices(durable);
        PrismatrixGame sessionA = new PrismatrixGame();
        sessionA.create(bagA);
        openAppSettingsAndFlipMusicOff(bagA, sessionA);
        // Intentionally no pause() flush.

        FakeEngineServices bagB = seededServices(durable);
        PrismatrixGame sessionB = new PrismatrixGame();
        sessionB.create(bagB);

        assertEquals("en", bagB.localization().locale());
        assertEquals(1f, bagB.save().getFloat(AppSettings.KEY_MUSIC, 1f), 0.0001f);

        sessionB.dispose();
    }

    private static void openAppSettingsAndFlipMusicOff(
            FakeEngineServices services, PrismatrixGame game) {
        game.goToMenuPhase(MenuPhase.APP_SETTINGS);
        game.renderOverlay();
        FakeUiKit kit = services.uiKit();
        assertEquals(AppSettings.ID_MUSIC_TOGGLE, kit.focusScope().focusedId());
        pressAccept(services, game);
        assertEquals(
                0f,
                services.save().getFloat(AppSettings.KEY_MUSIC, 1f),
                0.0001f,
                "music toggle accept should persist off");
    }

    private static void stepVolumeRight(FakeEngineServices services, PrismatrixGame game) {
        services.input().setKeyDown(Key.TAB, true);
        game.update(0.016f);
        services.input().setKeyDown(Key.TAB, false);
        game.update(0.016f);
        assertEquals(AppSettings.ID_VOLUME_SLIDER, services.uiKit().focusScope().focusedId());

        services.input().setKeyDown(Key.RIGHT, true);
        game.update(0.016f);
        services.input().setKeyDown(Key.RIGHT, false);
        game.update(0.016f);
    }

    private static void toggleLocaleViaSettings(FakeEngineServices services, PrismatrixGame game) {
        game.menuUi().focusOn(AppSettings.ID_LOCALE_TOGGLE);
        pressAccept(services, game);
        assertEquals("es", services.localization().locale());
    }

    private static void pressAccept(FakeEngineServices services, PrismatrixGame game) {
        services.input().setKeyDown(Key.ENTER, true);
        game.update(0.016f);
        services.input().setKeyDown(Key.ENTER, false);
        game.update(0.016f);
    }

    private static FakeEngineServices seededServices(Map<String, Object> durable) {
        FakeEngineServices services = new FakeEngineServices(durable);
        services.graphics().setSize(800, 600);
        services.ui().putFont(PrismatrixGame.HUD_FONT);
        PrismatrixTheme.seedFakeTextures(services.textures());
        PrismatrixGameTest.seedPackagedStrings(services);

        FakeUiKit uiKit = services.uiKit();
        PrismatrixGameTest.seedHubMeasures(uiKit);
        return services;
    }

    private static boolean containsFlush(List<FakeSave.Command> commands) {
        for (FakeSave.Command command : commands) {
            if (command.kind == FakeSave.Command.Kind.FLUSH) {
                return true;
            }
        }
        return false;
    }

}