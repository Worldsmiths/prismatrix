package io.github.worldsmiths.prismatrix.scenes;

import io.github.worldsmiths.prismatrix.menu.MenuHub;
import io.github.worldsmiths.prismatrix.menu.MenuPhase;
import io.github.worldsmiths.prismatrix.menu.MenuUiController;

public final class HubSceneController extends MenuSceneController {

    private static final HubSceneController INSTANCE = new HubSceneController();

    private HubSceneController() {}

    public static HubSceneController instance() {
        return INSTANCE;
    }

    @Override
    public String name() {
        return SceneNames.HUB;
    }

    @Override
    public void onEnter(SceneRuntime runtime) {
        rebuildMenu(runtime, menuUi(runtime));
    }

    @Override
    public void onExit(SceneRuntime runtime) {
        // Kit cleared by game hop.
    }

    @Override
    public void update(SceneRuntime runtime, float delta) {
        pollMenuInput(runtime, menuUi(runtime));
    }

    @Override
    protected void rebuildMenu(SceneRuntime runtime, MenuUiController ui) {
        int[] size = runtime.overlaySize();
        ui.setViewport(size[0], size[1], runtime.overlayInsets());
        ui.rebuild(
                MenuPhase.HUB,
                runtime.menuOrbColors(),
                runtime.matchDraftTactician(),
                null,
                null);
    }

    @Override
    protected void dispatchMenuId(SceneRuntime runtime, String id) {
        if (MenuHub.ID_PUZZLE.equals(id)) {
            runtime.hopTo(WorldSelectSceneController.instance());
        } else if (MenuHub.ID_PVP.equals(id)) {
            runtime.hopTo(MatchSettingsSceneController.instance());
        } else if (MenuHub.ID_SETTINGS.equals(id)) {
            runtime.hopTo(AppSettingsSceneController.instance());
        }
    }
}