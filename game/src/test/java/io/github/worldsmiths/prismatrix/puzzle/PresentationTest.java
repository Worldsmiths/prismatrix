package io.github.worldsmiths.prismatrix.puzzle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.worldsmiths.core.FakeEngineServices;
import io.github.worldsmiths.core.FakeInput;
import io.github.worldsmiths.core.Font;
import io.github.worldsmiths.core.Key;
import io.github.worldsmiths.core.d3.FakeD3;
import io.github.worldsmiths.core.d3.Ray;
import io.github.worldsmiths.core.d3.Vec3;
import io.github.worldsmiths.core.ui.UiBounds;
import io.github.worldsmiths.prismatrix.optics.OrbColorPalette;
import io.github.worldsmiths.prismatrix.optics.PieceType;
import io.github.worldsmiths.prismatrix.optics.Port;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

class PresentationTest {

    private static final int W = 800;
    private static final int H = 600;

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

    private static PuzzleMode openWithFixedForwardAt20() {
        LevelDefinition level =
                new LevelDefinition(
                        "fixed",
                        6,
                        1,
                        0,
                        0,
                        0,
                        null,
                        Collections.singletonList(
                                new GoalDefinition(
                                        Port.of(Port.Side.T, 2, 6),
                                        Port.of(Port.Side.B, 2, 6),
                                        0)),
                        Collections.singletonList(
                                new FixedPieceDefinition(2, 0, PieceType.FORWARD)));
        return PuzzleMode.open(level);
    }

    private static PuzzleMode openWithOrb() {
        LevelDefinition level =
                new LevelDefinition(
                        "orb",
                        6,
                        0,
                        1,
                        0,
                        0,
                        OrbColorPalette.Id.RED_YELLOW_BLUE,
                        Collections.singletonList(
                                new GoalDefinition(
                                        Port.of(Port.Side.T, 0, 6),
                                        Port.of(Port.Side.B, 0, 6),
                                        PieceType.COLOR_1)),
                        Collections.<FixedPieceDefinition>emptyList());
        return PuzzleMode.open(level);
    }

    private static Presentation pitched(PuzzleMode puzzle, FakeEngineServices services) {
        services.ui().putFont("fonts/hud.fnt");
        Font font = services.ui().createFont("fonts/hud.fnt");
        PuzzleUiController chrome = new PuzzleUiController(services.uiKit(), font);
        Presentation presentation = new Presentation(puzzle, services.d3(), chrome);
        presentation.syncChrome(W, H);
        return presentation;
    }

    @Test
    void trayThenPickPlacesOnPlayerBoard() {
        PuzzleMode puzzle = openBudget1();
        FakeEngineServices services = new FakeEngineServices();
        Presentation presentation = pitched(puzzle, services);
        FakeInput input = services.input();
        FakeD3 d3 = services.d3();

        tapChrome(input, presentation, PuzzleChrome.ID_TRAY_FORWARD);

        d3.seedPickRay(downwardOnto(BoardPlane.cellCenterX(0), BoardPlane.cellCenterZ(0)));
        tap(input, presentation, 100, 100);

        assertEquals(PieceType.FORWARD, puzzle.pieceAt(0, 0));
        assertEquals(0, puzzle.remaining());
    }

    @Test
    void tapOccupiedCellRemovesPiece() {
        PuzzleMode puzzle = openBudget1();
        assertEquals(PlaceResult.OK, puzzle.place(1, 1, PieceType.BACK));
        FakeEngineServices services = new FakeEngineServices();
        Presentation presentation = pitched(puzzle, services);
        FakeInput input = services.input();
        FakeD3 d3 = services.d3();

        d3.seedPickRay(downwardOnto(BoardPlane.cellCenterX(1), BoardPlane.cellCenterZ(1)));
        tap(input, presentation, 120, 120);

        assertNull(puzzle.pieceAt(1, 1));
        assertEquals(1, puzzle.remaining());
    }

    @Test
    void enterVerifiesWhenBudgetSpent() {
        PuzzleMode puzzle = openBudget1();
        assertEquals(PlaceResult.OK, puzzle.place(2, 2, PieceType.FORWARD));
        FakeEngineServices services = new FakeEngineServices();
        Presentation presentation = pitched(puzzle, services);
        FakeInput input = services.input();

        input.setKeyDown(Key.ENTER, true);
        presentation.update(input, W, H);

        VerifyResult result = presentation.lastVerifyResult();
        assertFalse(result.isRefused());
        assertTrue(result.isOk());
    }

    @Test
    void enterDoesNothingWhileBudgetRemains() {
        PuzzleMode puzzle = openBudget1();
        FakeEngineServices services = new FakeEngineServices();
        Presentation presentation = pitched(puzzle, services);
        FakeInput input = services.input();

        input.setKeyDown(Key.ENTER, true);
        presentation.update(input, W, H);

        assertNull(presentation.lastVerifyResult());
    }

    @Test
    void testFirePortStripRecordsEmissiveBoxAndTrs() {
        PuzzleMode puzzle = openBudget1();
        FakeEngineServices services = new FakeEngineServices();
        Presentation presentation = pitched(puzzle, services);
        FakeInput input = services.input();
        FakeD3 d3 = services.d3();

        presentation.update(input, W, H);
        presentation.render(W, H);
        assertTrue(
                containsKind(d3.commands(), FakeD3.Command.Kind.CREATE_BOX_EMISSIVE),
                "beam model should be createBoxEmissive");
        d3.clear();

        float margin = BoardPlane.portStripMargin(6);
        d3.seedPickRay(downwardOnto(BoardPlane.cellCenterX(2), -margin * 0.5f));
        tap(input, presentation, 200, 200);
        presentation.render(W, H);

        List<FakeD3.Command> commands = d3.commands();
        assertTrue(containsKind(commands, FakeD3.Command.Kind.CREATE_INSTANCE));
        assertTrue(containsKind(commands, FakeD3.Command.Kind.INSTANCE_TRS));
        float entryMidZ = (0f + BoardPlane.cellCenterZ(0)) * 0.5f;
        FakeD3.Command entrySeg =
                findTrsNear(commands, BoardPlane.cellCenterX(2), entryMidZ);
        assertNotNull(entrySeg, "expected rim→first-cell beam segment");
        assertEquals(0f, entrySeg.eulerY, 1e-4f);
        assertEquals(0.5f, entrySeg.scaleZ, 1e-4f);
    }

    @Test
    void stickyTestFireRetracesAfterPlace() {
        PuzzleMode puzzle = openBudget1();
        FakeEngineServices services = new FakeEngineServices();
        Presentation presentation = pitched(puzzle, services);
        FakeInput input = services.input();
        FakeD3 d3 = services.d3();

        presentation.update(input, W, H);
        presentation.render(W, H);

        float margin = BoardPlane.portStripMargin(6);
        d3.seedPickRay(downwardOnto(BoardPlane.cellCenterX(2), -margin * 0.5f));
        tap(input, presentation, 200, 200);

        d3.clear();
        tapChrome(input, presentation, PuzzleChrome.ID_TRAY_FORWARD);
        d3.seedPickRay(downwardOnto(BoardPlane.cellCenterX(2), BoardPlane.cellCenterZ(0)));
        tap(input, presentation, 100, 100);
        presentation.render(W, H);

        assertEquals(PieceType.FORWARD, puzzle.pieceAt(2, 0));
        assertTrue(containsKind(d3.commands(), FakeD3.Command.Kind.INSTANCE_TRS));
        assertNotNull(
                findTrsNear(
                        d3.commands(),
                        BoardPlane.cellCenterX(2),
                        (0f + BoardPlane.cellCenterZ(0)) * 0.5f));
    }

    @Test
    void testFireTracesMergedBoardIncludingFixed() {
        PuzzleMode puzzle = openWithFixedForwardAt20();
        assertEquals(PieceType.FORWARD, puzzle.pieceAt(2, 0));
        assertTrue(puzzle.isFixed(2, 0));
        FakeEngineServices services = new FakeEngineServices();
        Presentation presentation = pitched(puzzle, services);
        FakeInput input = services.input();
        FakeD3 d3 = services.d3();

        presentation.update(input, W, H);
        presentation.render(W, H);
        d3.clear();

        float margin = BoardPlane.portStripMargin(6);
        d3.seedPickRay(downwardOnto(BoardPlane.cellCenterX(2), -margin * 0.5f));
        tap(input, presentation, 200, 200);
        presentation.render(W, H);

        float leftExitMidX = (0f + BoardPlane.cellCenterX(0)) * 0.5f;
        assertNotNull(
                findTrsNear(d3.commands(), leftExitMidX, BoardPlane.cellCenterZ(0)),
                "merged Test Fire should deflect off fixed FORWARD");
    }

    @Test
    void tapFixedCellDoesNotRemove() {
        PuzzleMode puzzle = openWithFixedForwardAt20();
        FakeEngineServices services = new FakeEngineServices();
        Presentation presentation = pitched(puzzle, services);
        FakeInput input = services.input();
        FakeD3 d3 = services.d3();

        d3.seedPickRay(downwardOnto(BoardPlane.cellCenterX(2), BoardPlane.cellCenterZ(0)));
        tap(input, presentation, 100, 100);

        assertEquals(PieceType.FORWARD, puzzle.pieceAt(2, 0));
        assertEquals(1, puzzle.remaining());
    }

    @Test
    void orbTraySlotSelectsAndPlacesOrb() {
        PuzzleMode puzzle = openWithOrb();
        FakeEngineServices services = new FakeEngineServices();
        Presentation presentation = pitched(puzzle, services);
        FakeInput input = services.input();
        FakeD3 d3 = services.d3();

        tapChrome(input, presentation, PuzzleChrome.ID_TRAY_ORB_1);

        d3.seedPickRay(downwardOnto(BoardPlane.cellCenterX(0), BoardPlane.cellCenterZ(0)));
        tap(input, presentation, 100, 100);

        assertEquals(PieceType.ORB_1, puzzle.pieceAt(0, 0));
        assertEquals(0, puzzle.remainingOrb(PieceType.ORB_1));
    }

    @Test
    void levelWithOrbColorsSetsBoardPalette() {
        PuzzleMode puzzle = openWithOrb();
        FakeEngineServices services = new FakeEngineServices();
        Presentation presentation = pitched(puzzle, services);

        assertEquals(OrbColorPalette.Id.RED_YELLOW_BLUE, presentation.colorPalette().id());
    }

    @Test
    void chromeLayoutTracksScreenSize() {
        PuzzleMode puzzle = openBudget1();
        FakeEngineServices services = new FakeEngineServices();
        services.ui().putFont("fonts/hud.fnt");
        Font font = services.ui().createFont("fonts/hud.fnt");
        PuzzleUiController chrome = new PuzzleUiController(services.uiKit(), font);

        chrome.rebuild(puzzle, null, null, null, 800, 900);
        UiBounds tallForward = chrome.buttonBounds(PuzzleChrome.ID_TRAY_FORWARD);
        chrome.rebuild(puzzle, null, null, null, 1280, 600);
        UiBounds wideForward = chrome.buttonBounds(PuzzleChrome.ID_TRAY_FORWARD);

        assertTrue(tallForward.y > wideForward.y, "taller screen anchors tray lower");
        assertTrue(wideForward.x >= tallForward.x - 1f);
    }

    @Test
    void vKeyVerifiesWhenReady() {
        PuzzleMode puzzle = openBudget1();
        assertEquals(PlaceResult.OK, puzzle.place(2, 2, PieceType.FORWARD));
        FakeEngineServices services = new FakeEngineServices();
        Presentation presentation = pitched(puzzle, services);
        FakeInput input = services.input();

        input.setKeyDown(Key.V, true);
        presentation.update(input, W, H);

        assertTrue(presentation.lastVerifyResult().isOk());
    }

    @Test
    void tapVerifyRunsWhenBudgetSpent() {
        PuzzleMode puzzle = openBudget1();
        assertEquals(PlaceResult.OK, puzzle.place(2, 2, PieceType.FORWARD));
        FakeEngineServices services = new FakeEngineServices();
        Presentation presentation = pitched(puzzle, services);
        FakeInput input = services.input();

        tapChrome(input, presentation, PuzzleChrome.ID_VERIFY);

        assertTrue(presentation.lastVerifyResult().isOk());
    }

    private static Ray downwardOnto(float hitX, float hitZ) {
        return new Ray(new Vec3(hitX, 10f, hitZ), new Vec3(0f, -1f, 0f));
    }

    private static void tapChrome(FakeInput input, Presentation presentation, String buttonId) {
        UiBounds bounds = presentation.chromeUi().buttonBounds(buttonId);
        tap(input, presentation, (int) bounds.centerX(), (int) bounds.centerY());
    }

    private static void tap(FakeInput input, Presentation presentation, int x, int y) {
        input.setPointer(x, y);
        input.setJustTouched(true);
        presentation.update(input, W, H);
        input.setJustTouched(false);
    }

    private static boolean containsKind(
            List<FakeD3.Command> commands, FakeD3.Command.Kind kind) {
        for (FakeD3.Command command : commands) {
            if (command.kind == kind) {
                return true;
            }
        }
        return false;
    }

    private static FakeD3.Command findTrsNear(
            List<FakeD3.Command> commands, float x, float z) {
        for (FakeD3.Command command : commands) {
            if (command.kind == FakeD3.Command.Kind.INSTANCE_TRS
                    && Math.abs(command.x - x) < 1e-3f
                    && Math.abs(command.z - z) < 1e-3f) {
                return command;
            }
        }
        return null;
    }
}