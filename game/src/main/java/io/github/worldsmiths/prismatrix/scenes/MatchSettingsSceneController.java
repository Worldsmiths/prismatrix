package io.github.worldsmiths.prismatrix.scenes;

import io.github.worldsmiths.prismatrix.menu.MatchSettings;
import io.github.worldsmiths.prismatrix.menu.MenuPhase;
import io.github.worldsmiths.prismatrix.menu.MenuUiController;
import io.github.worldsmiths.prismatrix.optics.OrbColorPalette;

public final class MatchSettingsSceneController extends MenuSceneController {

    private static final MatchSettingsSceneController INSTANCE = new MatchSettingsSceneController();

    private MatchSettingsSceneController() {}

    public static MatchSettingsSceneController instance() {
        return INSTANCE;
    }

    @Override
    public String name() {
        return SceneNames.MATCH_SETTINGS;
    }

    @Override
    public void onEnter(SceneRuntime runtime) {
        runtime.setMatchDraftTactician(false);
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
                MenuPhase.MATCH_SETTINGS,
                runtime.menuOrbColors(),
                runtime.matchDraftTactician(),
                null,
                null);
    }

    @Override
    protected void dispatchMenuId(SceneRuntime runtime, String id) {
        MenuUiController ui = menuUi(runtime);
        if (MatchSettings.ID_BACK.equals(id)) {
            runtime.hopTo(HubSceneController.instance());
        } else if (MatchSettings.ID_NOVICE.equals(id)) {
            runtime.setMatchDraftTactician(false);
            ui.applyMatchDraftTactician(false);
        } else if (MatchSettings.ID_TACTICIAN.equals(id)) {
            runtime.setMatchDraftTactician(true);
            ui.applyMatchDraftTactician(true);
        } else if (MatchSettings.ID_COLORS.equals(id)) {
            toggleOrbColors(runtime, ui);
        } else if (MatchSettings.ID_START.equals(id)) {
            runtime.hopTo(PvpSceneController.instance());
        }
    }

    private static void toggleOrbColors(SceneRuntime runtime, MenuUiController ui) {
        OrbColorPalette.Id next =
                runtime.menuOrbColors() == OrbColorPalette.Id.RED_YELLOW_BLUE
                        ? OrbColorPalette.Id.RED_GREEN_BLUE
                        : OrbColorPalette.Id.RED_YELLOW_BLUE;
        runtime.setMenuOrbColors(next);
        rebuildMatch(runtime, ui);
        ui.focusOn(MatchSettings.ID_COLORS);
    }

    private static void rebuildMatch(SceneRuntime runtime, MenuUiController ui) {
        int[] size = runtime.overlaySize();
        ui.setViewport(size[0], size[1], runtime.overlayInsets());
        ui.rebuild(
                MenuPhase.MATCH_SETTINGS,
                runtime.menuOrbColors(),
                runtime.matchDraftTactician(),
                null,
                null);
    }
}