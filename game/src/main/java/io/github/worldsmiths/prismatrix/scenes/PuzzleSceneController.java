package io.github.worldsmiths.prismatrix.scenes;

import io.github.worldsmiths.core.Draw2D;
import io.github.worldsmiths.core.EngineException;
import io.github.worldsmiths.core.Font;
import io.github.worldsmiths.prismatrix.puzzle.LevelLoadException;
import io.github.worldsmiths.core.ui.UiBounds;
import io.github.worldsmiths.prismatrix.puzzle.Presentation;
import io.github.worldsmiths.prismatrix.puzzle.PuzzleMode;
import io.github.worldsmiths.prismatrix.puzzle.PuzzleUiController;

public final class PuzzleSceneController implements SceneController {

    private static final PuzzleSceneController INSTANCE = new PuzzleSceneController();

    private PuzzleMode puzzle;
    private Presentation presentation;

    private PuzzleSceneController() {}

    public static PuzzleSceneController instance() {
        return INSTANCE;
    }

    public UiBounds chromeButtonBounds(String leafId) {
        if (presentation == null) {
            throw new IllegalStateException("puzzle not active");
        }
        return presentation.chromeUi().buttonBounds(leafId);
    }

    @Override
    public String name() {
        return SceneNames.PUZZLE;
    }

    @Override
    public boolean pollsMenuUi() {
        return false;
    }

    @Override
    public void onEnter(SceneRuntime runtime) {
        disposePlay();
        String path = runtime.game().selectedLevelPath();
        try {
            puzzle = PuzzleMode.load(runtime.services().files(), path);
        } catch (LevelLoadException e) {
            throw new EngineException("Failed to load " + path, e);
        }
        PuzzleUiController chrome =
                new PuzzleUiController(runtime.services().uiKit(), runtime.font());
        presentation = new Presentation(puzzle, runtime.services().d3(), chrome);
        presentation.setOnLeavePlay(
                new Runnable() {
                    @Override
                    public void run() {
                        runtime.hopTo(HubSceneController.instance());
                    }
                });
        int[] overlay = runtime.overlaySize();
        presentation.setOverlayInsets(runtime.overlayInsets());
        presentation.syncChrome(overlay[0], overlay[1]);
    }

    @Override
    public void onExit(SceneRuntime runtime) {
        disposePlay();
    }

    @Override
    public void update(SceneRuntime runtime, float delta) {
        if (presentation == null) {
            return;
        }
        int[] logical = runtime.screenSize();
        int[] overlay = runtime.overlaySize();
        presentation.setOverlayInsets(runtime.overlayInsets());
        presentation.update(
                runtime.services().input(),
                logical[0],
                logical[1],
                overlay[0],
                overlay[1],
                runtime.services().viewport());
    }

    @Override
    public void render(SceneRuntime runtime) {
        if (presentation == null) {
            return;
        }
        int[] logical = runtime.screenSize();
        presentation.render(logical[0], logical[1]);
    }

    @Override
    public void renderOverlay(SceneRuntime runtime) {
        if (presentation == null || runtime.font() == null) {
            return;
        }
        Draw2D draw2d = runtime.services().draw2d();
        Font font = runtime.font();
        presentation.setOverlayInsets(runtime.overlayInsets());
        presentation.chromeUi().draw(draw2d, font);
    }

    public int overlayViewportWidthForTest() {
        if (presentation == null) {
            return -1;
        }
        return presentation.chromeUi().overlayViewportWidthForTest();
    }

    public int overlayViewportHeightForTest() {
        if (presentation == null) {
            return -1;
        }
        return presentation.chromeUi().overlayViewportHeightForTest();
    }

    private void disposePlay() {
        if (presentation != null) {
            presentation.dispose();
            presentation = null;
        }
        puzzle = null;
    }
}