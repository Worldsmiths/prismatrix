package io.github.worldsmiths.prismatrix;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.worldsmiths.core.FakeEngineServices;
import io.github.worldsmiths.core.FakeInput;
import io.github.worldsmiths.core.Font;
import io.github.worldsmiths.core.d3.FakeD3;
import io.github.worldsmiths.core.d3.Ray;
import io.github.worldsmiths.core.d3.Vec3;
import io.github.worldsmiths.core.ui.UiBounds;
import io.github.worldsmiths.core.viewport.PresentRect;
import io.github.worldsmiths.core.viewport.ScaleMode;
import io.github.worldsmiths.prismatrix.optics.PieceType;
import io.github.worldsmiths.prismatrix.optics.Port;
import io.github.worldsmiths.prismatrix.puzzle.BoardPlane;
import io.github.worldsmiths.prismatrix.puzzle.BoardView;
import io.github.worldsmiths.prismatrix.puzzle.GoalDefinition;
import io.github.worldsmiths.prismatrix.puzzle.LevelDefinition;
import io.github.worldsmiths.prismatrix.puzzle.PlaceResult;
import io.github.worldsmiths.prismatrix.puzzle.Presentation;
import io.github.worldsmiths.prismatrix.puzzle.PuzzleChrome;
import io.github.worldsmiths.prismatrix.puzzle.PuzzleMode;
import io.github.worldsmiths.prismatrix.puzzle.PuzzleUiController;
import io.github.worldsmiths.prismatrix.scenes.PuzzleSceneController;
import java.util.Collections;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/** FIT viewport, gutter misses, and phone window matrix for play chrome + board picks. */
class PlayViewportTest {

    @ParameterizedTest(name = "window {0}x{1}")
    @MethodSource("phoneWindows")
    void verifyTapActivatesAtPhoneMatrix(int windowW, int windowH) {
        FakeEngineServices services = bootFit(windowW, windowH);
        PuzzleMode puzzle = openBudget1();
        assertEquals(PlaceResult.OK, puzzle.place(2, 2, PieceType.FORWARD));
        Presentation presentation = pitched(services, puzzle);
        UiBounds verify = presentation.chromeUi().buttonBounds(PuzzleChrome.ID_VERIFY);
        assertTrue(verify.width >= PlayMetrics.MIN_HIT - 0.01f);
        assertTrue(verify.height >= PlayMetrics.MIN_HIT - 0.01f);

        FakeInput input = services.input();
        tapChrome(input, presentation, services, PuzzleChrome.ID_VERIFY);
        assertNotNull(presentation.lastVerifyResult());
        assertTrue(presentation.lastVerifyResult().isOk());
    }

    @ParameterizedTest(name = "window {0}x{1}")
    @MethodSource("letterboxGutterWindows")
    void letterboxGutterTapDoesNotPlace(int windowW, int windowH) {
        FakeEngineServices services = bootFit(windowW, windowH);
        PuzzleMode puzzle = openBudget1();
        Presentation presentation = pitched(services, puzzle);
        FakeInput input = services.input();
        FakeD3 d3 = services.d3();

        tapChrome(input, presentation, services, PuzzleChrome.ID_TRAY_FORWARD);
        int[] gutter = gutterTapPoint(services, windowW, windowH);
        assertNotNull(
                gutter,
                "FIT 360x640 logical must letterbox at " + windowW + "x" + windowH);
        d3.seedPickRay(downwardOnto(BoardPlane.cellCenterX(0), BoardPlane.cellCenterZ(0)));
        tap(input, presentation, services, gutter[0], gutter[1]);

        assertNull(puzzle.pieceAt(0, 0));
    }

    @Test
    void overlayViewportUsesGraphicsNotFitLogical() {
        FakeEngineServices services = bootFit(1280, 720);
        PrismatrixGame game = new PrismatrixGame();
        services.files().putInternal(PrismatrixGame.FIRST_LEVEL_PATH, minimalLevel());
        PrismatrixGameTest.seedPackagedStrings(services);
        PrismatrixGameTest.seedHubMeasures(services.uiKit());
        game.create(services);
        game.enterPuzzleForTest();
        game.renderOverlay();

        int[] overlay = game.overlaySize();
        assertEquals(1280, overlay[0]);
        assertEquals(720, overlay[1]);
        int[] logical = game.screenSize();
        assertEquals(PlayMetrics.LOGICAL_WIDTH, logical[0]);
        assertEquals(PlayMetrics.LOGICAL_HEIGHT, logical[1]);
        assertNotEquals(logical[0], overlay[0]);
        assertEquals(overlay[0], PuzzleSceneController.instance().overlayViewportWidthForTest());
        assertEquals(overlay[1], PuzzleSceneController.instance().overlayViewportHeightForTest());
    }

    static Stream<Arguments> phoneWindows() {
        return Stream.of(Arguments.of(360, 640), Arguments.of(1280, 720));
    }

    /** Windows that letterbox against FIT logical 360×640 (not the design-sized window). */
    static Stream<Arguments> letterboxGutterWindows() {
        return Stream.of(
                Arguments.of(400, 640),
                Arguments.of(360, 800),
                Arguments.of(1280, 720));
    }

    /**
     * Midpoint of a horizontal or vertical letterbox gutter in window coords, or {@code null} if
     * the window equals the unscaled logical rect (no gutter).
     */
    private static int[] gutterTapPoint(FakeEngineServices services, int windowW, int windowH) {
        if (services.viewport().scaleMode() != ScaleMode.FIT) {
            return null;
        }
        PresentRect present = services.viewport().presentRect();
        if (present.x > 0) {
            return new int[] {(int) (present.x * 0.5f), windowH / 2};
        }
        if (present.x + present.width < windowW) {
            float mid =
                    present.x
                            + present.width
                            + (windowW - present.x - present.width) * 0.5f;
            return new int[] {(int) mid, windowH / 2};
        }
        if (present.y > 0) {
            return new int[] {windowW / 2, (int) (present.y * 0.5f)};
        }
        if (present.y + present.height < windowH) {
            float mid =
                    present.y
                            + present.height
                            + (windowH - present.y - present.height) * 0.5f;
            return new int[] {windowW / 2, (int) mid};
        }
        return null;
    }

    private static FakeEngineServices bootFit(int windowW, int windowH) {
        FakeEngineServices services = new FakeEngineServices();
        services.graphics().setSize(windowW, windowH);
        PlayMetrics.configurePhoneViewport(services.viewport());
        services.viewport().onWindowResize(windowW, windowH);
        services.ui().putFont("fonts/hud.fnt");
        return services;
    }

    private static Presentation pitched(FakeEngineServices services, PuzzleMode puzzle) {
        Font font = services.ui().createFont("fonts/hud.fnt");
        PuzzleUiController chrome = new PuzzleUiController(services.uiKit(), font);
        Presentation presentation = new Presentation(puzzle, services.d3(), chrome);
        int[] overlay = new int[] {
            services.graphics().getWidth(), services.graphics().getHeight()
        };
        presentation.syncChrome(overlay[0], overlay[1]);
        return presentation;
    }

    private static PuzzleMode openBudget1() {
        LevelDefinition level =
                new LevelDefinition(
                        "t",
                        6,
                        1,
                        Collections.singletonList(
                                new GoalDefinition(
                                        Port.of(Port.Side.T, 2, 6),
                                        Port.of(Port.Side.L, 2, 6),
                                        0)));
        return PuzzleMode.open(level);
    }

    private static String minimalLevel() {
        return "{"
                + "\"id\":\"w1-01\","
                + "\"gridSize\":6,"
                + "\"mirrorBudget\":1,"
                + "\"goals\":[{\"entryPort\":\"T2\",\"exitPort\":\"L2\",\"colorMask\":0}]"
                + "}";
    }

    private static Ray downwardOnto(float hitX, float hitZ) {
        return new Ray(new Vec3(hitX, 10f, hitZ), new Vec3(0f, -1f, 0f));
    }

    private static void tapChrome(
            FakeInput input, Presentation presentation, FakeEngineServices services, String id) {
        UiBounds bounds = presentation.chromeUi().buttonBounds(id);
        tap(input, presentation, services, (int) bounds.centerX(), (int) bounds.centerY());
    }

    private static void tap(
            FakeInput input,
            Presentation presentation,
            FakeEngineServices services,
            int x,
            int y) {
        int lw = services.viewport().logicalWidth();
        int lh = services.viewport().logicalHeight();
        int ow = services.graphics().getWidth();
        int oh = services.graphics().getHeight();
        input.setPointer(x, y);
        input.setJustTouched(true);
        presentation.update(input, lw, lh, ow, oh, services.viewport());
        input.setJustTouched(false);
    }
}