package io.github.worldsmiths.prismatrix.puzzle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.worldsmiths.core.Font;
import io.github.worldsmiths.core.ui.FakeUiKit;
import io.github.worldsmiths.core.ui.UiHit;
import io.github.worldsmiths.core.ui.UiBounds;
import io.github.worldsmiths.prismatrix.optics.PieceType;
import io.github.worldsmiths.prismatrix.optics.Port;
import java.util.Collections;
import org.junit.jupiter.api.Test;

class PuzzleChromeTest {

    private static final float MIN_HIT = 48f;

    @Test
    void verifyButtonMeetsMinHitAtPhoneLogicalSize() {
        FakeUiKit kit = new FakeUiKit();
        Font font = hudFont();
        PuzzleMode puzzle = openBudget1();
        PuzzleUiController chrome = new PuzzleUiController(kit, font);

        chrome.rebuild(puzzle, null, null, null, 360, 640);

        UiBounds verify = chrome.buttonBounds(PuzzleChrome.ID_VERIFY);
        assertTrue(verify.width >= MIN_HIT - 0.01f, "verify width");
        assertTrue(verify.height >= MIN_HIT - 0.01f, "verify height");
    }

    @Test
    void trayForwardButtonMeetsMinHit() {
        FakeUiKit kit = new FakeUiKit();
        Font font = hudFont();
        PuzzleMode puzzle = openBudget1();
        PuzzleUiController chrome = new PuzzleUiController(kit, font);

        chrome.rebuild(puzzle, null, null, null, 800, 600);

        UiBounds forward = chrome.buttonBounds(PuzzleChrome.ID_TRAY_FORWARD);
        assertTrue(forward.width >= MIN_HIT - 0.01f);
        assertTrue(forward.height >= MIN_HIT - 0.01f);
    }

    @Test
    void fakeUiKitRecordsCreateHitActivateForVerifyTap() {
        FakeUiKit kit = new FakeUiKit();
        Font font = hudFont();
        PuzzleMode puzzle = openBudget1();
        assertEquals(PlaceResult.OK, puzzle.place(2, 2, PieceType.FORWARD));
        PuzzleUiController chrome = new PuzzleUiController(kit, font);
        chrome.rebuild(puzzle, PieceType.FORWARD, null, null, 360, 640);
        kit.clearCommands();

        UiBounds verify = chrome.buttonBounds(PuzzleChrome.ID_VERIFY);
        UiHit hit = kit.hit(verify.centerX(), verify.centerY());
        assertTrue(hit.activated());
        assertEquals(PuzzleChrome.ID_VERIFY, hit.id());
        assertTrue(
                kit.commands().stream()
                        .anyMatch(
                                c ->
                                        c.kind == FakeUiKit.Command.Kind.HIT
                                                && PuzzleChrome.ID_VERIFY.equals(c.id)));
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

    private static Font hudFont() {
        io.github.worldsmiths.core.FakeUi ui = new io.github.worldsmiths.core.FakeUi();
        ui.putFont("fonts/hud.fnt");
        return ui.createFont("fonts/hud.fnt");
    }

}