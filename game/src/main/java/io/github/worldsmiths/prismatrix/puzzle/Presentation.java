package io.github.worldsmiths.prismatrix.puzzle;

import io.github.worldsmiths.core.Input;
import io.github.worldsmiths.core.Key;
import io.github.worldsmiths.core.d3.D3;
import io.github.worldsmiths.core.ui.Insets;
import io.github.worldsmiths.core.ui.UiHit;
import io.github.worldsmiths.core.viewport.Viewport;
import io.github.worldsmiths.prismatrix.optics.Cell;
import io.github.worldsmiths.prismatrix.optics.OrbColorPalette;
import io.github.worldsmiths.prismatrix.optics.PieceType;
import io.github.worldsmiths.prismatrix.optics.Port;
import io.github.worldsmiths.prismatrix.optics.TraceCore;
import io.github.worldsmiths.prismatrix.optics.TraceResult;

/**
 * Pitched presentation facade: {@link BoardView} (D3 world pass) + {@link PuzzleChrome} (UiKit
 * overlay). Direct placement on the live merged board, sticky Test Fire, Enter/V/tap Verify.
 */
public final class Presentation {

    private final PuzzleMode puzzle;
    private final BoardView boardView;
    private final PuzzleUiController chrome;

    private PieceType selected;
    private VerifyResult lastVerify;
    /** Last Test Fire entry port; re-traced after board edits until cleared. */
    private Port activeTestFirePort;
    private boolean verifyKeyWasDown;
    private Runnable onLeavePlay;
    private Insets overlayInsets = Insets.ZERO;

    public Presentation(PuzzleMode puzzle, D3 d3, PuzzleUiController chrome) {
        if (puzzle == null) {
            throw new IllegalArgumentException("puzzle must not be null");
        }
        if (d3 == null) {
            throw new IllegalArgumentException("d3 must not be null");
        }
        if (chrome == null) {
            throw new IllegalArgumentException("chrome must not be null");
        }
        this.puzzle = puzzle;
        this.boardView = new BoardView(d3, puzzle.gridSize());
        this.chrome = chrome;
        OrbColorPalette.Id paletteId = puzzle.level().orbColors();
        if (paletteId != null) {
            boardView.setColorPalette(OrbColorPalette.of(paletteId));
        }
    }

    public PuzzleUiController chromeUi() {
        return chrome;
    }

    /** Phone leave control — same destination as Esc (Hub). */
    public void setOnLeavePlay(Runnable onLeavePlay) {
        this.onLeavePlay = onLeavePlay;
    }

    public void setOverlayInsets(Insets hostInsets) {
        overlayInsets = hostInsets == null ? Insets.ZERO : hostInsets;
        chrome.setHostInsets(overlayInsets);
    }

    public void syncChrome(int screenWidth, int screenHeight) {
        chrome.rebuild(
                puzzle,
                selected,
                lastVerify,
                boardView.colorPalette(),
                screenWidth,
                screenHeight,
                overlayInsets);
    }

    public void update(
            Input input,
            int logicalWidth,
            int logicalHeight,
            int overlayWidth,
            int overlayHeight,
            Viewport viewport) {
        boardView.ensureSized(logicalWidth, logicalHeight);
        if (input == null) {
            return;
        }
        if (input.justTouched()) {
            onTap(input.getX(), input.getY(), viewport, overlayWidth, overlayHeight);
        }
        handleKeys(input, overlayWidth, overlayHeight);
    }

    public void render(int logicalWidth, int logicalHeight) {
        boardView.ensureSized(logicalWidth, logicalHeight);
        boardView.render(puzzle, activeTestFirePort);
    }

    public void dispose() {
        boardView.dispose();
        chrome.clear();
    }

    /** Active orb / beam palette (from level {@code orbColors}, or BoardView default). */
    public OrbColorPalette colorPalette() {
        return boardView.colorPalette();
    }

    /** Last Verify outcome from keyboard or tap, or {@code null} if Verify has not run. */
    public VerifyResult lastVerifyResult() {
        return lastVerify;
    }

    private void handleKeys(Input input, int screenWidth, int screenHeight) {
        boolean verifyDown = input.isKeyDown(Key.ENTER) || input.isKeyDown(Key.V);
        if (verifyDown && !verifyKeyWasDown && puzzle.canVerify()) {
            runVerify(screenWidth, screenHeight);
        }
        verifyKeyWasDown = verifyDown;
    }

    private void runVerify(int screenWidth, int screenHeight) {
        lastVerify = puzzle.verify();
        syncChrome(screenWidth, screenHeight);
    }

    private void onTap(
            float windowX,
            float windowY,
            Viewport viewport,
            int overlayWidth,
            int overlayHeight) {
        UiHit hit = chrome.hit(windowX, windowY);
        if (hit != null && hit.activated() && hit.id() != null) {
            if (dispatchChrome(hit.id(), overlayWidth, overlayHeight)) {
                return;
            }
        }

        BoardView.Pick pick = boardView.pickFromWindow(viewport, windowX, windowY);
        if (pick.port() != null) {
            testFire(pick.port(), overlayWidth, overlayHeight);
            return;
        }
        Cell cell = pick.cell();
        if (cell == null) {
            return;
        }
        placeOrRemove(cell.x(), cell.y(), overlayWidth, overlayHeight);
    }

    private boolean dispatchChrome(String id, int screenWidth, int screenHeight) {
        switch (PuzzleChrome.actionForId(id)) {
            case SELECT_FORWARD:
                selected = PieceType.FORWARD;
                syncChrome(screenWidth, screenHeight);
                return true;
            case SELECT_BACK:
                selected = PieceType.BACK;
                syncChrome(screenWidth, screenHeight);
                return true;
            case SELECT_ORB_1:
                selected = PieceType.ORB_1;
                syncChrome(screenWidth, screenHeight);
                return true;
            case SELECT_ORB_2:
                selected = PieceType.ORB_2;
                syncChrome(screenWidth, screenHeight);
                return true;
            case SELECT_ORB_3:
                selected = PieceType.ORB_3;
                syncChrome(screenWidth, screenHeight);
                return true;
            case VERIFY:
                if (puzzle.canVerify()) {
                    runVerify(screenWidth, screenHeight);
                }
                return true;
            case LEAVE:
                if (onLeavePlay != null) {
                    onLeavePlay.run();
                }
                return true;
            case NONE:
            default:
                return false;
        }
    }

    private void placeOrRemove(int x, int y, int screenWidth, int screenHeight) {
        if (puzzle.isFixed(x, y)) {
            return;
        }
        PieceType existing = puzzle.pieceAt(x, y);
        if (existing != null) {
            if (puzzle.remove(x, y)) {
                lastVerify = null;
                refreshActiveTestFire();
                syncChrome(screenWidth, screenHeight);
            }
            return;
        }
        if (selected != null) {
            PlaceResult result = puzzle.place(x, y, selected);
            if (result == PlaceResult.OK) {
                lastVerify = null;
                refreshActiveTestFire();
                syncChrome(screenWidth, screenHeight);
            }
        }
    }

    private void testFire(Port port, int screenWidth, int screenHeight) {
        activeTestFirePort = port;
        refreshActiveTestFire();
        syncChrome(screenWidth, screenHeight);
    }

    /** Re-traces the sticky Test Fire port on the merged board. */
    private void refreshActiveTestFire() {
        if (activeTestFirePort == null) {
            boardView.clearBeam();
            return;
        }
        TraceResult traced = TraceCore.trace(puzzle.mergedBoard(), activeTestFirePort);
        boardView.setBeamPath(activeTestFirePort, traced.visitedCells(), traced.exitPort());
    }
}