package io.github.worldsmiths.prismatrix.scenes;

import io.github.worldsmiths.prismatrix.menu.MenuPhase;
import io.github.worldsmiths.prismatrix.menu.MenuUiController;
import io.github.worldsmiths.prismatrix.menu.WorldSelect;

public final class WorldSelectSceneController extends MenuSceneController {

    private static final WorldSelectSceneController INSTANCE = new WorldSelectSceneController();

    private WorldSelectSceneController() {}

    public static WorldSelectSceneController instance() {
        return INSTANCE;
    }

    @Override
    public String name() {
        return SceneNames.WORLD_SELECT;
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
        ui.setViewport(size[0], size[1], runtime.overlayInsets());
        ui.rebuild(
                MenuPhase.WORLD_SELECT,
                runtime.menuOrbColors(),
                runtime.matchDraftTactician(),
                null,
                null);
    }

    @Override
    protected void dispatchMenuId(SceneRuntime runtime, String id) {
        if (WorldSelect.ID_BACK.equals(id)) {
            runtime.hopTo(HubSceneController.instance());
            return;
        }
        String path = WorldSelect.levelPathForMenuId(id);
        if (path != null) {
            runtime.game().setSelectedLevelPath(path);
            runtime.hopTo(PuzzleSceneController.instance());
        }
    }
}