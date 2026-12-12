package io.github.worldsmiths.prismatrix.scenes;

import io.github.worldsmiths.core.EngineException;
import io.github.worldsmiths.prismatrix.PrismatrixGame;
import io.github.worldsmiths.prismatrix.puzzle.LevelLoadException;
import io.github.worldsmiths.prismatrix.puzzle.Presentation;
import io.github.worldsmiths.prismatrix.puzzle.PuzzleMode;

public final class PuzzleSceneController implements SceneController {

    private static final PuzzleSceneController INSTANCE = new PuzzleSceneController();

    private PuzzleMode puzzle;
    private Presentation presentation;

    private PuzzleSceneController() {}

    public static PuzzleSceneController instance() {
        return INSTANCE;
    }

    Presentation presentation() {
        return presentation;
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
        try {
            puzzle =
                    PuzzleMode.load(
                            runtime.services().files(), PrismatrixGame.FIRST_LEVEL_PATH);
        } catch (LevelLoadException e) {
            throw new EngineException(
                    "Failed to load " + PrismatrixGame.FIRST_LEVEL_PATH, e);
        }
        presentation = new Presentation(puzzle, runtime.services().d3());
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
        int[] size = runtime.screenSize();
        presentation.update(runtime.services().input(), size[0], size[1]);
    }

    @Override
    public void render(SceneRuntime runtime) {
        if (presentation == null || runtime.font() == null) {
            return;
        }
        int[] size = runtime.screenSize();
        presentation.render(
                runtime.services().draw2d(), runtime.font(), size[0], size[1]);
    }

    private void disposePlay() {
        if (presentation != null) {
            presentation.dispose();
            presentation = null;
        }
        puzzle = null;
    }
}