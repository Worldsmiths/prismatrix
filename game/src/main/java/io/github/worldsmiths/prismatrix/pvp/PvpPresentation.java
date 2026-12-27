package io.github.worldsmiths.prismatrix.pvp;

import io.github.worldsmiths.core.Draw2D;
import io.github.worldsmiths.core.Font;
import io.github.worldsmiths.core.Input;
import io.github.worldsmiths.core.Key;
import io.github.worldsmiths.core.d3.D3;
import io.github.worldsmiths.core.ui.UiHit;
import io.github.worldsmiths.core.viewport.Viewport;
import io.github.worldsmiths.prismatrix.optics.BoardState;
import io.github.worldsmiths.prismatrix.optics.Cell;
import io.github.worldsmiths.prismatrix.optics.OrbColorPalette;
import io.github.worldsmiths.prismatrix.optics.PieceType;
import io.github.worldsmiths.prismatrix.optics.Port;
import io.github.worldsmiths.prismatrix.optics.TraceCore;
import io.github.worldsmiths.prismatrix.optics.TraceResult;
import io.github.worldsmiths.prismatrix.puzzle.BoardView;
import io.github.worldsmiths.prismatrix.puzzle.PlaceResult;
import io.github.worldsmiths.prismatrix.puzzle.PlacementBoard;
import io.github.worldsmiths.prismatrix.pvp.ObservedShot;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Pitched PvP vs AI facade: one {@link BoardView} phase-switched between deduction (own turn) and
 * own secret + owner beam (IncomingFire). Firer HUD is exit+color only — never feeds opponent
 * {@code visitedCells} into BoardView on real Fire. Setup and own-turn port taps practice-Trace
 * the board currently being edited (secret / guess); same-port tap clears the practice beam. AI
 * seat locks human place/Fire/Guess.
 */
public final class PvpPresentation {

    public enum UiPhase {
        SETUP,
        OWN_TURN,
        /** Local-only linger after human Fire (exit+color HUD); does not block a remote HvH peer. */
        FIRE_RESULT,
        INCOMING_FIRE,
        AI_TURN,
        /** Local linger after an AI Guess hit, before ENDED. */
        AI_GUESS_LINGER,
        ENDED
    }

    private final MatchKernel kernel;
    private final SeatId humanSeat;
    private final SeatId aiSeat;
    private final AiPolicy ai;
    private final Random random;
    private final BoardView boardView;
    private final HistoryMode historyMode;

    private final PlacementBoard secretBoard;
    private final PlacementBoard deductionBoard;
    private final OrbColorPalette colorPalette;

    private UiPhase uiPhase = UiPhase.SETUP;
    private PieceType selected;
    private Port selectedPort;
    private TraceResult practiceTrace;
    private FireObservation lastFirerHud;
    private FireObservation pendingOwnerBeam;
    private boolean aiActedThisTurn;
    /** After human Fire: hold FIRE_RESULT until dismiss so HUD is readable before AI acts. */
    private boolean holdFireResult;
    private boolean readyKeyWasDown;
    private boolean guessKeyWasDown;
    private boolean continueKeyWasDown;
    private PvpChromeController chrome;
    private Integer practiceColorMask;
    private Runnable onLeavePlay;
    private Runnable onRematch;
    private boolean leaveConfirmOpen;
    private boolean escapeKeyWasDown;
    private boolean backKeyWasDown;
    private boolean guessMissBanner;
    /** Player-visible Opponent playing beat so Leave is tappable before the AI acts. */
    private static final float AI_TURN_HOLD_SECONDS = 1f;

    private float aiTurnHoldSeconds;
    private boolean holdAiGuessLinger;
    private int boardTopReserve;
    private int boardBottomReserve;
    private int lastLogicalWidth = 360;
    private int lastLogicalHeight = 640;

    public PvpPresentation(
            MatchKernel kernel,
            SeatId humanSeat,
            SeatId aiSeat,
            AiPolicy ai,
            D3 d3,
            Random random) {
        this(kernel, humanSeat, aiSeat, ai, d3, random, HistoryMode.FULL);
    }

    public PvpPresentation(
            MatchKernel kernel,
            SeatId humanSeat,
            SeatId aiSeat,
            AiPolicy ai,
            D3 d3,
            Random random,
            HistoryMode historyMode) {
        if (kernel == null) {
            throw new IllegalArgumentException("kernel must not be null");
        }
        if (humanSeat == null || aiSeat == null) {
            throw new IllegalArgumentException("seats must not be null");
        }
        if (ai == null) {
            throw new IllegalArgumentException("ai must not be null");
        }
        if (d3 == null) {
            throw new IllegalArgumentException("d3 must not be null");
        }
        if (random == null) {
            throw new IllegalArgumentException("random must not be null");
        }
        this.kernel = kernel;
        this.humanSeat = humanSeat;
        this.aiSeat = aiSeat;
        this.ai = ai;
        this.random = random;
        this.historyMode = historyMode == null ? HistoryMode.FULL : historyMode;
        int n = kernel.rules().gridSize();
        this.secretBoard = PlacementBoard.classic(n);
        this.deductionBoard = PlacementBoard.classic(n);
        this.colorPalette = kernel.rules().orbColorPalette();
        this.boardView = new BoardView(d3, n);
        this.boardView.setColorPalette(colorPalette);
        if (kernel.rules().timedSetup()) {
            readyAiIfNeeded();
        }
        syncPhaseFromKernel();
    }

    /** Advance setup/match clocks from the live match. */
    public void updateTimers(float deltaSeconds) {
        kernel.update(deltaSeconds);
        syncPhaseFromKernel();
    }

    public EndReason endReason() {
        return kernel.endReason();
    }

    public SeatId winner() {
        return kernel.winner();
    }

    public SeatId forfeiter() {
        return kernel.forfeiter();
    }

    public ForfeitClock forfeitClock() {
        return kernel.forfeitClock();
    }

    public SeatId firstSeat() {
        return kernel.firstSeat();
    }

    public SeatId humanSeat() {
        return humanSeat;
    }

    public boolean humanReady() {
        return kernel.seat(humanSeat).ready();
    }

    public boolean aiReady() {
        return kernel.seat(aiSeat).ready();
    }

    public MatchRules rules() {
        return kernel.rules();
    }

    public HistoryMode historyMode() {
        return historyMode;
    }

    public Integer guessesLeft() {
        return kernel.viewFor(humanSeat).guessesLeft();
    }

    public Float setupRemainingSeconds() {
        return kernel.setupRemainingSeconds();
    }

    public Float matchRemainingSeconds() {
        return kernel.matchRemainingSeconds();
    }

    public void attachChrome(PvpChromeController controller) {
        this.chrome = controller;
    }

    /** Phone leave control — same destination as Esc (Hub). */
    public void setOnLeavePlay(Runnable onLeavePlay) {
        this.onLeavePlay = onLeavePlay;
    }

    public void setOnRematch(Runnable onRematch) {
        this.onRematch = onRematch;
    }

    public MatchPhase kernelPhase() {
        return kernel.phase();
    }

    public List<ObservedShot> fireLog() {
        return kernel.phase() == MatchPhase.SETUP
                ? Collections.<ObservedShot>emptyList()
                : kernel.viewFor(humanSeat).fireLog();
    }

    public Integer practiceColorMask() {
        return practiceColorMask;
    }

    public OrbColorPalette colorPalette() {
        return colorPalette;
    }

    public UiPhase uiPhase() {
        return uiPhase;
    }

    /**
     * True while the human cannot place/Fire/Guess. Result overlays still accept dismiss
     * (tap / Enter / Space).
     */
    public boolean inputLocked() {
        return uiPhase == UiPhase.AI_TURN
                || uiPhase == UiPhase.INCOMING_FIRE
                || uiPhase == UiPhase.FIRE_RESULT
                || uiPhase == UiPhase.AI_GUESS_LINGER;
    }

    public FireObservation lastFirerHud() {
        return lastFirerHud;
    }

    public PlacementBoard deductionBoard() {
        return deductionBoard;
    }

    public PlacementBoard secretBoard() {
        return secretBoard;
    }

    public Port selectedPort() {
        return selectedPort;
    }

    /** Tray piece currently chosen for placement, or {@code null} when none. */
    public PieceType selectedPiece() {
        return selected;
    }

    public boolean leaveConfirmOpen() {
        return leaveConfirmOpen;
    }

    public boolean guessMissBanner() {
        return guessMissBanner;
    }

    /** Setup Leave / Esc / Android Back: confirm before discarding. Stay keeps the match. */
    public void requestLeaveConfirm() {
        if (uiPhase == UiPhase.ENDED) {
            return;
        }
        leaveConfirmOpen = true;
    }

    public boolean resultOpen() {
        return uiPhase == UiPhase.ENDED;
    }

    public void stayInMatch() {
        leaveConfirmOpen = false;
    }

    private void leaveNow() {
        leaveConfirmOpen = false;
        if (onLeavePlay != null) {
            onLeavePlay.run();
        }
    }

    /**
     * Practice Trace on the board currently being edited (secret in Setup, guess on OwnTurn). Not
     * a match Fire. Tapping the same port again clears the practice beam.
     */
    public void practicePort(Port port) {
        if (port == null || (uiPhase != UiPhase.OWN_TURN && uiPhase != UiPhase.SETUP)) {
            return;
        }
        if (port.equals(selectedPort) && practiceTrace != null) {
            clearPractice();
            return;
        }
        selectedPort = port;
        PlacementBoard board = uiPhase == UiPhase.SETUP ? secretBoard : deductionBoard;
        practiceTrace = TraceCore.trace(board.toBoardState(), port);
        practiceColorMask = Integer.valueOf(practiceTrace.colorMask());
    }

    /** Clears practice port highlight and beam (Setup / OwnTurn local preview only). */
    public void clearPractice() {
        selectedPort = null;
        practiceTrace = null;
        practiceColorMask = null;
        boardView.clearBeam();
    }

    /** Chrome model for {@link PvpChromeController#sync}. */
    public PvpChromeUi.Model chromeModel() {
        PlacementBoard tray =
                uiPhase == UiPhase.SETUP
                        ? secretBoard
                        : (uiPhase == UiPhase.OWN_TURN ? deductionBoard : null);
        boolean canReady =
                uiPhase == UiPhase.SETUP
                        && secretBoard.isCompleteClassic()
                        && !kernel.seat(humanSeat).ready();
        boolean canFire = uiPhase == UiPhase.OWN_TURN && selectedPort != null;
        Integer guessesLeft = kernel.viewFor(humanSeat).guessesLeft();
        boolean canGuess =
                uiPhase == UiPhase.OWN_TURN
                        && deductionBoard.isCompleteClassic()
                        && (guessesLeft == null || guessesLeft.intValue() > 0);
        return PvpChromeUi.Model.forPresentation(
                this, canReady, canFire, canGuess, tray);
    }

    /**
     * Pointer path after overlay / AI gates: UiKit verbs first, then board pick. Call from scene
     * after {@link #tick(Input, int, int)}.
     */
    public void pollChromeAndBoard(Input input, Viewport viewport) {
        if (input == null) {
            return;
        }
        boolean chromePress = false;
        if (chrome != null) {
            if (input.justTouched() && chrome.hitsControl(input.getX(), input.getY())) {
                chromePress = true;
            }
            UiHit hit = chrome.poll(input);
            if (hit != null && hit.activated() && hit.id() != null) {
                onChromeActivated(hit.id());
                return;
            }
        }
        if (leaveConfirmOpen || resultOpen()) {
            return;
        }
        if (!chromePress && input.justTouched()) {
            onBoardTap(input.getX(), input.getY(), viewport);
        }
    }

    /** Frame prep: sizing, kernel sync, AI seat, overlay keys — no board/chrome pointer. */
    /** Reframe the board into the band left after TOP/BOTTOM docks. */
    public void frameBoard(int logicalWidth, int logicalHeight, int topReserve, int bottomReserve) {
        lastLogicalWidth = logicalWidth > 0 ? logicalWidth : 360;
        lastLogicalHeight = logicalHeight > 0 ? logicalHeight : 640;
        boardTopReserve = Math.max(0, topReserve);
        boardBottomReserve = Math.max(0, bottomReserve);
        boardView.ensureSized(
                lastLogicalWidth, lastLogicalHeight, boardTopReserve, boardBottomReserve);
    }

    public BoardView boardViewForTest() {
        return boardView;
    }

    public void tick(Input input, int screenWidth, int screenHeight) {
        lastLogicalWidth = screenWidth > 0 ? screenWidth : lastLogicalWidth;
        lastLogicalHeight = screenHeight > 0 ? screenHeight : lastLogicalHeight;
        boardView.ensureSized(
                lastLogicalWidth, lastLogicalHeight, boardTopReserve, boardBottomReserve);
        syncPhaseFromKernel();
        if (uiPhase != UiPhase.AI_TURN) {
            aiTurnHoldSeconds = 0f;
        }
        if (input == null) {
            return;
        }
        handleLeaveKeys(input);
        if (leaveConfirmOpen || resultOpen()) {
            return;
        }
        if (uiPhase == UiPhase.FIRE_RESULT
                || uiPhase == UiPhase.INCOMING_FIRE
                || uiPhase == UiPhase.AI_GUESS_LINGER) {
            handleContinueKeys(input);
            return;
        }
        if (uiPhase == UiPhase.AI_TURN) {
            return;
        }
        handleKeys(input);
    }

    /** Continue from FIRE_RESULT / INCOMING_FIRE / AI Guess linger. */
    public void continueLinger() {
        dismissResultOverlay();
    }

    /** Human Fire verb — HUD only; never pushes opponent path into BoardView. */
    public MatchActionResult fireAsHuman(Port port) {
        if (kernel.phase() != MatchPhase.PLAYING || kernel.activeSeat() != humanSeat) {
            return MatchActionResult.refused("OUT_OF_TURN");
        }
        if (holdFireResult || uiPhase == UiPhase.FIRE_RESULT || uiPhase == UiPhase.INCOMING_FIRE) {
            return MatchActionResult.refused("RESULT_PENDING");
        }
        if (uiPhase != UiPhase.OWN_TURN) {
            return MatchActionResult.refused("OUT_OF_TURN");
        }
        MatchActionResult result = kernel.fire(humanSeat, port);
        if (result.accepted()) {
            guessMissBanner = false;
            lastFirerHud = kernel.lastFirerFire();
            boardView.clearBeam();
            practiceTrace = null;
            selectedPort = port;
            pendingOwnerBeam = null;
            aiActedThisTurn = false;
            holdFireResult = true;
            uiPhase = UiPhase.FIRE_RESULT;
        }
        return result;
    }

    public void update(
            Input input, int logicalWidth, int logicalHeight, Viewport viewport) {
        tick(input, logicalWidth, logicalHeight);
        pollChromeAndBoard(input, viewport);
        actAiIfDue(1f / 60f);
    }

    /**
     * Run the AI seat after chrome poll so a two-frame Leave on {@link UiPhase#AI_TURN} lands
     * before the opponent acts. AI_TURN stays up for {@link #AI_TURN_HOLD_SECONDS} of accumulated
     * time so the player can see Opponent playing and tap Leave. Leave confirm pauses the hold.
     */
    public void actAiIfDue() {
        actAiIfDue(1f / 60f);
    }

    public void actAiIfDue(float deltaSeconds) {
        syncPhaseFromKernel();
        if (uiPhase != UiPhase.AI_TURN || holdFireResult || leaveConfirmOpen) {
            if (uiPhase != UiPhase.AI_TURN) {
                aiTurnHoldSeconds = 0f;
            }
            return;
        }
        if (deltaSeconds > 0f) {
            aiTurnHoldSeconds += deltaSeconds;
        }
        if (aiTurnHoldSeconds < AI_TURN_HOLD_SECONDS) {
            return;
        }
        runAiTurn();
        syncPhaseFromKernel();
        if (uiPhase != UiPhase.AI_TURN) {
            aiTurnHoldSeconds = 0f;
        }
    }

    public void render(Draw2D draw2d, Font font, int screenWidth, int screenHeight) {
        boardView.ensureSized(
                screenWidth, screenHeight, boardTopReserve, boardBottomReserve);
        BoardState bound = boundBoard();
        Port highlight = null;
        boardView.clearFireResultPorts();
        if (uiPhase == UiPhase.INCOMING_FIRE && pendingOwnerBeam != null) {
            boardView.clearBeam();
            boardView.setBeamPath(
                    pendingOwnerBeam.entryPort(),
                    pendingOwnerBeam.visitedCells(),
                    pendingOwnerBeam.exitPort());
            highlight = pendingOwnerBeam.entryPort();
        } else if (uiPhase == UiPhase.FIRE_RESULT && lastFirerHud != null) {
            // Firer result: ports only (entry white, exit result color) — no opponent path.
            boardView.clearBeam();
            boardView.setFireResultPorts(
                    lastFirerHud.entryPort(),
                    lastFirerHud.exitPort(),
                    lastFirerHud.colorMask());
            highlight = lastFirerHud.entryPort();
        } else if ((uiPhase == UiPhase.OWN_TURN || uiPhase == UiPhase.SETUP)
                && practiceTrace != null
                && selectedPort != null) {
            boardView.clearBeam();
            boardView.setBeamPath(
                    selectedPort, practiceTrace.visitedCells(), practiceTrace.exitPort());
            highlight = selectedPort;
        } else {
            boardView.clearBeam();
        }
        boardView.renderBoard(bound, highlight);
    }

    public void dispose() {
        boardView.dispose();
    }

    private BoardState boundBoard() {
        if (uiPhase == UiPhase.SETUP) {
            return secretBoard.toBoardState();
        }
        if (uiPhase == UiPhase.INCOMING_FIRE
                || uiPhase == UiPhase.AI_TURN
                || uiPhase == UiPhase.AI_GUESS_LINGER) {
            BoardState secret = kernel.seat(humanSeat).secret();
            if (secret != null) {
                return secret;
            }
            return secretBoard.toBoardState();
        }
        return deductionBoard.toBoardState();
    }

    private void syncPhaseFromKernel() {
        MatchPhase phase = kernel.phase();
        if (holdAiGuessLinger) {
            uiPhase = UiPhase.AI_GUESS_LINGER;
            return;
        }
        if (phase == MatchPhase.ENDED) {
            uiPhase = UiPhase.ENDED;
            leaveConfirmOpen = false;
            boardView.clearBeam();
            pendingOwnerBeam = null;
            holdFireResult = false;
            return;
        }
        if (phase == MatchPhase.SETUP) {
            uiPhase = UiPhase.SETUP;
            return;
        }
        // Local Fire-result linger wins over kernel active-seat (HvH: peer is not blocked).
        if (holdFireResult) {
            uiPhase = UiPhase.FIRE_RESULT;
            return;
        }
        // PLAYING
        SeatId active = kernel.activeSeat();
        if (active == aiSeat) {
            uiPhase = UiPhase.AI_TURN;
            return;
        }
        if (active == humanSeat) {
            if (pendingOwnerBeam != null) {
                uiPhase = UiPhase.INCOMING_FIRE;
            } else {
                uiPhase = UiPhase.OWN_TURN;
            }
        }
    }

    private void dismissResultOverlay() {
        if (uiPhase == UiPhase.FIRE_RESULT) {
            holdFireResult = false;
            boardView.clearFireResultPorts();
            lastFirerHud = null;
            syncPhaseFromKernel();
            return;
        }
        if (uiPhase == UiPhase.INCOMING_FIRE) {
            pendingOwnerBeam = null;
            boardView.clearBeam();
            uiPhase = UiPhase.OWN_TURN;
            return;
        }
        if (uiPhase == UiPhase.AI_GUESS_LINGER) {
            holdAiGuessLinger = false;
            syncPhaseFromKernel();
        }
    }

    private void runAiTurn() {
        if (aiActedThisTurn || kernel.activeSeat() != aiSeat || holdFireResult) {
            return;
        }
        if (!kernel.seat(aiSeat).ready()) {
            readyAiIfNeeded();
            syncPhaseFromKernel();
            return;
        }
        MatchView view = kernel.viewFor(aiSeat);
        AiAction action = ai.decide(view, random);
        if (action.kind() == AiAction.Kind.FIRE) {
            MatchActionResult fired = kernel.fire(aiSeat, action.port());
            if (fired.accepted()) {
                // Owner beam for human — full path via seat-gated MatchView. Never firer path HUD.
                pendingOwnerBeam = kernel.viewFor(humanSeat).lastOwnerFire();
                lastFirerHud = null;
                aiActedThisTurn = true;
            }
        } else {
            MatchActionResult guessed = kernel.guess(aiSeat, action.hypothesis());
            if (guessed.accepted()) {
                pendingOwnerBeam = null;
                boardView.clearBeam();
                aiActedThisTurn = true;
                if (kernel.phase() == MatchPhase.ENDED) {
                    holdAiGuessLinger = true;
                }
            }
        }
    }

    private void handleContinueKeys(Input input) {
        boolean cont =
                input.isKeyDown(Key.ENTER)
                        || input.isKeyDown(Key.SPACE)
                        || input.isKeyDown(Key.R);
        if (cont && !continueKeyWasDown) {
            dismissResultOverlay();
        }
        continueKeyWasDown = cont;
    }

    private void handleLeaveKeys(Input input) {
        boolean esc = input.isKeyDown(Key.ESCAPE);
        boolean back = input.isKeyDown(Key.BACK);
        if ((esc && !escapeKeyWasDown) || (back && !backKeyWasDown)) {
            if (resultOpen()) {
                // Result stays until Rematch or Hub.
            } else if (leaveConfirmOpen) {
                stayInMatch();
            } else {
                requestLeaveConfirm();
            }
        }
        escapeKeyWasDown = esc;
        backKeyWasDown = back;
    }

    private void handleKeys(Input input) {
        boolean readyDown = input.isKeyDown(Key.ENTER) || input.isKeyDown(Key.R);
        if (readyDown && !readyKeyWasDown && uiPhase == UiPhase.SETUP) {
            tryReady();
        }
        readyKeyWasDown = readyDown;

        boolean guessDown = input.isKeyDown(Key.G);
        if (guessDown && !guessKeyWasDown && uiPhase == UiPhase.OWN_TURN) {
            tryGuess();
        }
        guessKeyWasDown = guessDown;
    }

    void onChromeActivated(String id) {
        if (id == null) {
            return;
        }
        if (PvpChromeUi.ID_LEAVE.equals(id)) {
            requestLeaveConfirm();
            return;
        }
        if (PvpChromeUi.ID_STAY.equals(id)) {
            stayInMatch();
            return;
        }
        if (PvpChromeUi.ID_CONFIRM_LEAVE.equals(id)) {
            leaveNow();
            return;
        }
        if (PvpChromeUi.ID_RESULT_HUB.equals(id)) {
            if (resultOpen()) {
                leaveNow();
            }
            return;
        }
        if (PvpChromeUi.ID_REMATCH.equals(id)) {
            if (resultOpen() && onRematch != null) {
                onRematch.run();
            }
            return;
        }
        if (PvpChromeUi.ID_TRAY_ORB_1.equals(id)) {
            selected = PieceType.ORB_1;
            return;
        }
        if (PvpChromeUi.ID_TRAY_ORB_2.equals(id)) {
            selected = PieceType.ORB_2;
            return;
        }
        if (PvpChromeUi.ID_TRAY_ORB_3.equals(id)) {
            selected = PieceType.ORB_3;
            return;
        }
        if (PvpChromeUi.ID_TRAY_FORWARD.equals(id)) {
            selected = PieceType.FORWARD;
            return;
        }
        if (PvpChromeUi.ID_TRAY_BACK.equals(id)) {
            selected = PieceType.BACK;
            return;
        }
        if (PvpChromeUi.ID_READY.equals(id)) {
            tryReady();
            return;
        }
        if (PvpChromeUi.ID_FIRE.equals(id)) {
            if (selectedPort != null) {
                fireAsHuman(selectedPort);
            }
            return;
        }
        if (PvpChromeUi.ID_GUESS.equals(id)) {
            tryGuess();
            return;
        }
        if (PvpChromeUi.ID_CONTINUE.equals(id)) {
            continueLinger();
        }
    }

    private void onBoardTap(float windowX, float windowY, Viewport viewport) {
        if (uiPhase == UiPhase.SETUP) {
            BoardView.Pick hit = boardView.pickFromWindow(viewport, windowX, windowY);
            if (hit.port() != null) {
                practicePort(hit.port());
                return;
            }
            if (hit.cell() != null) {
                placeOrRemove(secretBoard, hit.cell());
                if (selectedPort != null) {
                    refreshPractice();
                }
            }
            return;
        }
        if (uiPhase != UiPhase.OWN_TURN) {
            return;
        }
        BoardView.Pick hit = boardView.pickFromWindow(viewport, windowX, windowY);
        if (hit.port() != null) {
            practicePort(hit.port());
            return;
        }
        if (hit.cell() != null) {
            placeOrRemove(deductionBoard, hit.cell());
            if (selectedPort != null) {
                refreshPractice();
            }
        }
    }

    /** Re-trace the selected practice port after placement edits (does not toggle clear). */
    private void refreshPractice() {
        if (selectedPort == null
                || (uiPhase != UiPhase.OWN_TURN && uiPhase != UiPhase.SETUP)) {
            return;
        }
        PlacementBoard board = uiPhase == UiPhase.SETUP ? secretBoard : deductionBoard;
        practiceTrace = TraceCore.trace(board.toBoardState(), selectedPort);
        practiceColorMask = Integer.valueOf(practiceTrace.colorMask());
    }

    private void placeOrRemove(PlacementBoard board, Cell cell) {
        if (board.pieceAt(cell.x(), cell.y()) != null) {
            board.remove(cell.x(), cell.y());
            return;
        }
        if (selected != null) {
            PlaceResult result = board.place(cell.x(), cell.y(), selected);
            if (result != PlaceResult.OK) {
                // ignore illegal
            }
        }
    }

    private void readyAiIfNeeded() {
        if (kernel.phase() != MatchPhase.SETUP || kernel.seat(aiSeat).ready()) {
            return;
        }
        BoardState setup = ai.proposeSetup(kernel.rules(), random);
        kernel.ready(aiSeat, setup);
    }

    private void tryReady() {
        if (!secretBoard.isCompleteClassic() || kernel.seat(humanSeat).ready()) {
            return;
        }
        MatchActionResult result = kernel.ready(humanSeat, secretBoard.toBoardState());
        if (result.accepted()) {
            readyAiIfNeeded();
        }
        clearPractice();
        aiActedThisTurn = false;
        syncPhaseFromKernel();
    }

    private void tryGuess() {
        if (!deductionBoard.isCompleteClassic()) {
            return;
        }
        MatchActionResult result = kernel.guess(humanSeat, deductionBoard.toBoardState());
        if (result.accepted()) {
            pendingOwnerBeam = null;
            boardView.clearBeam();
            aiActedThisTurn = false;
            guessMissBanner = kernel.phase() != MatchPhase.ENDED;
            syncPhaseFromKernel();
        }
    }
}
