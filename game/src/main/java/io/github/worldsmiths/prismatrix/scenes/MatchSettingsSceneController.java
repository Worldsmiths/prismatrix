package io.github.worldsmiths.prismatrix.scenes;

import io.github.worldsmiths.prismatrix.menu.MatchSettings;
import io.github.worldsmiths.prismatrix.menu.MenuPhase;
import io.github.worldsmiths.prismatrix.menu.MenuUiController;
import io.github.worldsmiths.prismatrix.optics.OrbColorPalette;
import io.github.worldsmiths.prismatrix.pvp.HistoryMode;
import io.github.worldsmiths.prismatrix.pvp.MatchDraft;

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
        runtime.resetMatchDraft();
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
        ui.rebuild(MenuPhase.MATCH_SETTINGS, runtime.matchDraft(), null, null);
    }

    @Override
    protected void dispatchMenuId(SceneRuntime runtime, String id) {
        MenuUiController ui = menuUi(runtime);
        MatchDraft draft = runtime.matchDraft();
        if (MatchSettings.ID_BACK.equals(id)) {
            runtime.hopTo(HubSceneController.instance());
        } else if (MatchSettings.ID_START.equals(id)) {
            runtime.setLastPvpDraft(draft);
            runtime.hopTo(PvpSceneController.instance());
        } else if (applyKnob(draft, id)) {
            if (MatchSettings.ID_RYB.equals(id) || MatchSettings.ID_RGB.equals(id)) {
                runtime.setMenuOrbColors(draft.palette());
            }
            ui.applyMatchDraft(draft);
        }
    }

    static boolean applyKnob(MatchDraft draft, String id) {
        if (MatchSettings.ID_NOVICE.equals(id)) {
            draft.setTactician(false);
        } else if (MatchSettings.ID_TACTICIAN.equals(id)) {
            draft.setTactician(true);
        } else if (MatchSettings.ID_RYB.equals(id)) {
            draft.setPalette(OrbColorPalette.Id.RED_YELLOW_BLUE);
        } else if (MatchSettings.ID_RGB.equals(id)) {
            draft.setPalette(OrbColorPalette.Id.RED_GREEN_BLUE);
        } else if (MatchSettings.ID_GRID_8.equals(id)) {
            draft.setGridSize(8);
        } else if (MatchSettings.ID_GRID_6.equals(id)) {
            draft.setGridSize(6);
        } else if (MatchSettings.ID_ORBS_ONLY.equals(id)) {
            draft.setGuessMirrors(false);
        } else if (MatchSettings.ID_ORBS_AND_MIRRORS.equals(id)) {
            draft.setGuessMirrors(true);
        } else if (MatchSettings.ID_GUESSES_UNLIMITED.equals(id)) {
            draft.setMaxGuesses(null);
        } else if (MatchSettings.ID_GUESSES_3.equals(id)) {
            draft.setMaxGuesses(Integer.valueOf(3));
        } else if (MatchSettings.ID_GUESSES_5.equals(id)) {
            draft.setMaxGuesses(Integer.valueOf(5));
        } else if (MatchSettings.ID_SETUP_OFF.equals(id)) {
            draft.setSetupSeconds(null);
        } else if (MatchSettings.ID_SETUP_30.equals(id)) {
            draft.setSetupSeconds(Integer.valueOf(MatchDraft.SETUP_SECONDS_ON));
        } else if (MatchSettings.ID_MATCH_OFF.equals(id)) {
            draft.setMatchSeconds(null);
        } else if (MatchSettings.ID_MATCH_3_MIN.equals(id)) {
            draft.setMatchSeconds(Integer.valueOf(MatchDraft.MATCH_SECONDS_ON));
        } else if (MatchSettings.ID_HISTORY_FULL.equals(id)) {
            draft.setHistory(HistoryMode.FULL);
        } else if (MatchSettings.ID_HISTORY_LAST_3.equals(id)) {
            draft.setHistory(HistoryMode.LAST_3);
        } else if (MatchSettings.ID_HISTORY_BLIND.equals(id)) {
            draft.setHistory(HistoryMode.BLIND);
        } else {
            return false;
        }
        return true;
    }
}
