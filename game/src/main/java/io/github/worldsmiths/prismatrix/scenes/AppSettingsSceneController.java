package io.github.worldsmiths.prismatrix.scenes;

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
        pollMenuInput(runtime, menuUi(runtime));
    }

    @Override
    protected void rebuildMenu(SceneRuntime runtime, MenuUiController ui) {
        int[] size = runtime.overlaySize();
        ui.setViewport(size[0], size[1]);
        ui.rebuild(
                MenuPhase.APP_SETTINGS,
                runtime.menuOrbColors(),
                runtime.matchDraftTactician());
    }

    @Override
    protected void dispatchMenuId(SceneRuntime runtime, String id) {
        if (AppSettings.ID_BACK.equals(id)) {
            runtime.hopTo(HubSceneController.instance());
        }
    }
}