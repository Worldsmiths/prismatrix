package io.github.worldsmiths.prismatrix.scenes;

import io.github.worldsmiths.core.Localization;
import io.github.worldsmiths.core.Save;
import io.github.worldsmiths.prismatrix.menu.AppSettings;
import io.github.worldsmiths.prismatrix.menu.MenuPhase;
import io.github.worldsmiths.prismatrix.menu.MenuUiController;

public final class AppSettingsSceneController extends MenuSceneController {

    private static final AppSettingsSceneController INSTANCE = new AppSettingsSceneController();

    private AppSettingsSceneController() {}

    public static AppSettingsSceneController instance() {
        return INSTANCE;
    }

    @Override
    public String name() {
        return SceneNames.APP_SETTINGS;
    }

    @Override
    public void onEnter(SceneRuntime runtime) {
        rebuildMenu(runtime, menuUi(runtime));
    }

    @Override
    public void onExit(SceneRuntime runtime) {}

    @Override
    public void update(SceneRuntime runtime, float delta) {
        MenuUiController ui = menuUi(runtime);
        pollMenuInput(runtime, ui);
        ui.persistAppSettings(runtime.services().save());
    }

    @Override
    protected void rebuildMenu(SceneRuntime runtime, MenuUiController ui) {
        int[] size = runtime.overlaySize();
        ui.setViewport(size[0], size[1], runtime.overlayInsets());
        ui.rebuild(
                MenuPhase.APP_SETTINGS,
                runtime.menuOrbColors(),
                runtime.matchDraftTactician(),
                runtime.services().localization(),
                runtime.services().save());
    }

    @Override
    protected void dispatchMenuId(SceneRuntime runtime, String id) {
        if (AppSettings.ID_BACK.equals(id)) {
            runtime.hopTo(HubSceneController.instance());
        } else if (AppSettings.ID_LOCALE_TOGGLE.equals(id)) {
            toggleLocale(runtime);
        }
    }

    private void toggleLocale(SceneRuntime runtime) {
        Localization loc = runtime.services().localization();
        String next = "en".equals(loc.locale()) ? "es" : "en";
        loc.setLocale(next);
        Save save = runtime.services().save();
        save.putString(AppSettings.KEY_LOCALE, next);
        rebuildMenu(runtime, menuUi(runtime));
    }
}