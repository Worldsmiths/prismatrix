package io.github.worldsmiths.prismatrix.pvp;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.worldsmiths.core.FakeEngineServices;
import io.github.worldsmiths.core.FakeInput;
import io.github.worldsmiths.core.d3.FakeD3;
import io.github.worldsmiths.prismatrix.PrismatrixTheme;
import io.github.worldsmiths.prismatrix.optics.BoardState;
import io.github.worldsmiths.prismatrix.optics.Cell;
import io.github.worldsmiths.prismatrix.optics.PieceType;
import io.github.worldsmiths.prismatrix.optics.Port;
import io.github.worldsmiths.prismatrix.optics.TraceCore;
import io.github.worldsmiths.prismatrix.optics.TraceResult;
import io.github.worldsmiths.prismatrix.puzzle.BoardPlane;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

/**
 * PvP pitched UX: phase-switch BoardView + firer sanitize.
 *
 * <p>Founder smoke (V7 manual checklist):
 *
 * <ol>
 *   <li>Mode entry — start game, choose Puzzle or PvP vs AI (Novice / Tactician).
 *   <li>Classic place — on PvP setup, place 3 orbs + 4 mirrors from the orb/mirror tray; Ready.
 *   <li>AI incoming beam — when AI Fires, own secret board shows path beam (visited cells).
 *   <li>Human Fire HUD — when human Fires, HUD shows exit+color only; no opponent path on BoardView.
 * </ol>
 */
class PvpPresentationTest {

    @Test
    void afterBothReadyTheHudAnnouncesWhoStarts() {
        FakeEngineServices services = fakeServices();
        MatchKernel kernel = playingKernelHumanFirst(classicBoard(), classicBoard());
        PvpPresentation presentation =
                new PvpPresentation(
                        kernel, SeatId.A, SeatId.B, idleAi(), services.d3(), new Random(1));

        presentation.update(services.input(), 800, 600, services.viewport());

        String starter = presentation.chromeModel().starterLine();
        assertTrue(
                "You start".equals(starter) || "Opponent starts".equals(starter),
                "starter announce missing: " + starter);
        assertTrue("You start".equals(starter), "human-first match must say You start");
    }

    @Test
    void afterBothReadyAnAiFirstMatchAnnouncesOpponentStarts() {
        FakeEngineServices services = fakeServices();
        MatchKernel kernel = playingKernelAiFirst(classicBoard(), classicBoard());
        PvpPresentation presentation =
                new PvpPresentation(
                        kernel, SeatId.A, SeatId.B, idleAi(), services.d3(), new Random(1));

        presentation.update(services.input(), 800, 600, services.viewport());

        assertTrue(
                "Opponent starts".equals(presentation.chromeModel().starterLine()),
                "AI-first match must say Opponent starts");
    }

    @Test
    void ownerIncomingFireShowsBeamTrsFromPath() {
        FakeEngineServices services = fakeServices();
        FakeD3 d3 = services.d3();
        Port entry = Port.of(Port.Side.T, 0, 8);
        BoardState humanSecret = classicBoard();
        TraceResult expected = TraceCore.trace(humanSecret, entry);

        MatchKernel kernel = playingKernelAiFirst(humanSecret, classicBoard());
        AiPolicy scripted =
                new AiPolicy() {
                    @Override
                    public BoardState proposeSetup(MatchRules rules, Random random) {
                        return classicBoard();
                    }

                    @Override
                    public AiAction decide(MatchView view, Random random) {
                        return AiAction.fire(entry);
                    }
                };
        PvpPresentation presentation =
                new PvpPresentation(
                        kernel, SeatId.A, SeatId.B, scripted, d3, new Random(1));

        advanceAiTurn(presentation, services);
        presentation.render(services.draw2d(), null, 800, 600);
        assertTrue(
                containsKind(d3.commands(), FakeD3.Command.Kind.CREATE_BOX_EMISSIVE),
                "beam model should be createBoxEmissive");
        d3.clear();

        presentation.render(services.draw2d(), null, 800, 600);

        assertTrue(presentation.uiPhase() == PvpPresentation.UiPhase.INCOMING_FIRE);
        List<FakeD3.Command> commands = d3.commands();
        assertTrue(containsKind(commands, FakeD3.Command.Kind.INSTANCE_TRS));
        Cell first = expected.visitedCells().get(0);
        // Leave-based tint: first drawable is full rim→cell center.
        float rimZ = BoardPlane.portEdgeZ(entry, 8);
        float cellZ = BoardPlane.cellCenterZ(first.y());
        float firstSegZ = (rimZ + cellZ) * 0.5f;
        assertNotNull(
                findTrsNear(commands, BoardPlane.cellCenterX(first.x()), firstSegZ),
                "expected rim→cell owner beam segment into first cell");
    }

    @Test
    void firerTurnDoesNotPushOpponentPathBeam() {
        FakeEngineServices services = fakeServices();
        FakeD3 d3 = services.d3();
        Port entry = Port.of(Port.Side.T, 0, 8);

        MatchKernel kernel = playingKernelHumanFirst(classicBoard(), classicBoard());
        AiPolicy idle =
                new AiPolicy() {
                    @Override
                    public BoardState proposeSetup(MatchRules rules, Random random) {
                        return classicBoard();
                    }

                    @Override
                    public AiAction decide(MatchView view, Random random) {
                        return AiAction.fire(Port.of(Port.Side.B, 0, 8));
                    }
                };
        PvpPresentation presentation =
                new PvpPresentation(kernel, SeatId.A, SeatId.B, idle, d3, new Random(1));

        presentation.update(services.input(), 800, 600, services.viewport());
        presentation.render(services.draw2d(), null, 800, 600);
        d3.clear();

        // Human Fire via public API — render without update so AI does not add an owner beam.
        assertTrue(presentation.fireAsHuman(entry).accepted());
        presentation.render(services.draw2d(), null, 800, 600);

        FireObservation firerHud = presentation.lastFirerHud();
        assertNotNull(firerHud);
        assertNull(firerHud.visitedCells());

        TraceResult opponentPath = TraceCore.trace(kernel.seat(SeatId.B).secret(), entry);
        Cell first = opponentPath.visitedCells().get(0);
        float entryMidZ = (0f + BoardPlane.cellCenterZ(first.y())) * 0.5f;
        // Opponent path must not appear as rim→cell beam TRS on firer turn.
        assertNull(
                findTrsNear(d3.commands(), BoardPlane.cellCenterX(first.x()), entryMidZ),
                "firer must not push opponent visitedCells into BoardView");
    }

    @Test
    void selectedPortReadsActiveWithGoldEmissiveOnThe38DegreeBoard() {
        FakeEngineServices services = fakeServices();
        FakeD3 d3 = services.d3();
        Port entry = Port.of(Port.Side.T, 0, 8);
        MatchKernel kernel = playingKernelHumanFirst(classicBoard(), classicBoard());
        PvpPresentation presentation =
                new PvpPresentation(
                        kernel, SeatId.A, SeatId.B, idleAi(), d3, new Random(1));

        presentation.update(services.input(), 800, 600, services.viewport());
        presentation.practicePort(entry);
        assertTrue(entry.equals(presentation.selectedPort()));

        d3.clear();
        presentation.render(services.draw2d(), null, 800, 600);

        FakeD3.Command selectedPad = findSelectedTopPortPad(d3.commands(), entry);
        assertNotNull(selectedPad, "selected port pad must keep the scale highlight");
        assertTrue(
                Math.abs(selectedPad.scaleY - 1.8f) < 1e-4f,
                "selected port scaleY must stay 1.8, got " + selectedPad.scaleY);
        assertTrue(
                Math.abs(selectedPad.scaleX - 1.1f) < 1e-4f
                        && Math.abs(selectedPad.scaleZ - 1.1f) < 1e-4f,
                "selected port scaleXZ must stay 1.1, got "
                        + selectedPad.scaleX
                        + ","
                        + selectedPad.scaleZ);

        FakeD3.Command emissive = findSetEmissive(d3.commands(), selectedPad.i0);
        assertNotNull(emissive, "selected port must read active via setEmissive");
        assertTrue(
                isReadableGold(emissive.r, emissive.g, emissive.b, emissive.alpha),
                "selected port emissive must be readable gold, got "
                        + emissive.r
                        + ","
                        + emissive.g
                        + ","
                        + emissive.b
                        + ","
                        + emissive.alpha);

        assertTrue(
                boardPitchDegrees(d3.commands()) > 37.5f
                        && boardPitchDegrees(d3.commands()) < 38.5f,
                "board pitch must stay 38 degrees, got "
                        + boardPitchDegrees(d3.commands()));
    }

    @Test
    void fullHistoryListsEveryOwnShotWithColorAndHidesOpponentLog() {
        FakeEngineServices services = fakeServices();
        MatchKernel kernel = playingKernelHumanFirst(classicBoard(), classicBoard());
        PvpPresentation presentation =
                new PvpPresentation(
                        kernel,
                        SeatId.A,
                        SeatId.B,
                        idleAi(),
                        services.d3(),
                        new Random(1),
                        HistoryMode.FULL);
        presentation.update(services.input(), 800, 600, services.viewport());
        playHumanFireAndReturn(presentation, services, Port.of(Port.Side.T, 0, 8));
        playHumanFireAndReturn(presentation, services, Port.of(Port.Side.T, 1, 8));

        PvpChromeController chrome = attachHistoryChrome(presentation, services);
        chrome.sync(presentation.chromeModel());
        assertTrue(
                presentation.chromeModel().lingerLine().isEmpty(),
                "Full history after Continue must not keep a leftover linger line: "
                        + presentation.chromeModel().lingerLine());
        assertTrue(chrome.historyRow(0).box.visible(), "Full history must list the first own shot");
        assertTrue(chrome.historyRow(1).box.visible(), "Full history must list every own shot");
        assertFalse(chrome.historyRow(2).box.visible(), "Full history must list own shots only");
        assertTrue(
                chrome.historyRow(0).path.text().contains("T0"),
                chrome.historyRow(0).path.text());
        assertTrue(
                chrome.historyRow(1).path.text().contains("T1"),
                chrome.historyRow(1).path.text());
        ObservedShot shot0 = kernel.seat(SeatId.A).fireLog().get(0);
        String color0 = presentation.colorPalette().label(shot0.colorMask());
        String letter0 = color0.substring(0, 1).toUpperCase();
        assertTrue(
                letter0.equals(chrome.historyRow(0).letter.text()),
                "own shot missing letter for " + color0 + ": " + chrome.historyRow(0).letter.text());
        assertTrue(
                chrome.historyRow(0).mark.visible(),
                "own shot missing color mark");
        assertTrue(
                kernel.seat(SeatId.B).fireLog().size() >= 1,
                "opponent should have Fired so the HUD filter is meaningful");
        assertTrue(
                visibleHistoryRows(chrome) == kernel.seat(SeatId.A).fireLog().size(),
                "history must match own log size, not the opponent log");
        String opponentPath =
                kernel.seat(SeatId.B).fireLog().get(0).entryPort()
                        + " → "
                        + (kernel.seat(SeatId.B).fireLog().get(0).exitPort() == null
                                ? "ABSORB"
                                : kernel.seat(SeatId.B).fireLog().get(0).exitPort().toString());
        assertFalse(
                opponentPath.equals(chrome.historyRow(0).path.text())
                        || opponentPath.equals(chrome.historyRow(1).path.text()),
                "opponent log must stay hidden");
    }

    @Test
    void last3HistoryKeepsOnlyTheLastThreeOwnShots() {
        FakeEngineServices services = fakeServices();
        MatchKernel kernel = playingKernelHumanFirst(classicBoard(), classicBoard());
        PvpPresentation presentation =
                new PvpPresentation(
                        kernel,
                        SeatId.A,
                        SeatId.B,
                        idleAi(),
                        services.d3(),
                        new Random(1),
                        HistoryMode.LAST_3);
        presentation.update(services.input(), 800, 600, services.viewport());
        playHumanFireAndReturn(presentation, services, Port.of(Port.Side.T, 0, 8));
        playHumanFireAndReturn(presentation, services, Port.of(Port.Side.T, 1, 8));
        playHumanFireAndReturn(presentation, services, Port.of(Port.Side.T, 2, 8));
        playHumanFireAndReturn(presentation, services, Port.of(Port.Side.T, 3, 8));

        PvpChromeController chrome = attachHistoryChrome(presentation, services);
        chrome.sync(presentation.chromeModel());
        assertTrue(
                presentation.chromeModel().lingerLine().isEmpty(),
                "Last 3 after Continue must not keep a leftover linger line: "
                        + presentation.chromeModel().lingerLine());
        assertTrue(
                visibleHistoryRows(chrome) == 3,
                "Last 3 must keep three own shot rows, got " + visibleHistoryRows(chrome));
        assertTrue(
                chrome.historyRow(0).path.text().contains("T1"),
                chrome.historyRow(0).path.text());
        assertTrue(
                chrome.historyRow(2).path.text().contains("T3"),
                chrome.historyRow(2).path.text());
        assertFalse(chrome.historyRow(3).box.visible(), "Last 3 must keep only three rows");
        assertTrue(kernel.seat(SeatId.A).fireLog().size() == 4, "kernel log stays complete");
    }

    @Test
    void blindHistoryHidesTheLogWhileLingerStillShowsTheShot() {
        FakeEngineServices services = fakeServices();
        MatchKernel kernel = playingKernelHumanFirst(classicBoard(), classicBoard());
        PvpPresentation presentation =
                new PvpPresentation(
                        kernel,
                        SeatId.A,
                        SeatId.B,
                        idleAi(),
                        services.d3(),
                        new Random(1),
                        HistoryMode.BLIND);
        presentation.update(services.input(), 800, 600, services.viewport());
        Port entry = Port.of(Port.Side.T, 0, 8);
        assertTrue(presentation.fireAsHuman(entry).accepted());

        assertTrue(
                presentation.chromeModel().historyLines().isEmpty(),
                "Blind must hide the persistent log");
        assertTrue(
                presentation.chromeModel().statusLine().indexOf("Last ") < 0,
                "Blind must hide the Last line: " + presentation.chromeModel().statusLine());
        String linger = presentation.chromeModel().lingerLine();
        assertTrue(linger.contains(entry.toString()), "Blind linger missing entry: " + linger);
        FireObservation hud = presentation.lastFirerHud();
        String exitLabel = hud.exitPort() == null ? "ABSORB" : hud.exitPort().toString();
        assertTrue(linger.contains(exitLabel), "Blind linger missing exit: " + linger);
        assertTrue(
                linger.contains(presentation.colorPalette().label(hud.colorMask())),
                "Blind linger missing color: " + linger);
    }

    @Test
    void blindHistoryAfterContinueHidesLingerAndLog() {
        FakeEngineServices services = fakeServices();
        MatchKernel kernel = playingKernelHumanFirst(classicBoard(), classicBoard());
        PvpPresentation presentation =
                new PvpPresentation(
                        kernel,
                        SeatId.A,
                        SeatId.B,
                        idleAi(),
                        services.d3(),
                        new Random(1),
                        HistoryMode.BLIND);
        presentation.update(services.input(), 800, 600, services.viewport());
        Port entry = Port.of(Port.Side.T, 0, 8);
        assertTrue(presentation.fireAsHuman(entry).accepted());

        String linger = presentation.chromeModel().lingerLine();
        FireObservation hud = presentation.lastFirerHud();
        assertTrue(linger.contains(entry.toString()), "Blind linger missing entry: " + linger);
        String exitLabel = hud.exitPort() == null ? "ABSORB" : hud.exitPort().toString();
        assertTrue(linger.contains(exitLabel), "Blind linger missing exit: " + linger);
        assertTrue(
                linger.contains(presentation.colorPalette().label(hud.colorMask())),
                "Blind linger missing color: " + linger);

        presentation.continueLinger();

        assertTrue(
                presentation.uiPhase() != PvpPresentation.UiPhase.FIRE_RESULT,
                "Continue must dismiss Fire linger");
        String after = presentation.chromeModel().lingerLine();
        assertTrue(
                after.isEmpty(),
                "Blind must not keep last-shot linger after Continue: " + after);
        assertTrue(
                presentation.chromeModel().historyLines().isEmpty(),
                "Blind must keep the history log hidden after Continue");
        assertTrue(
                presentation.chromeModel().statusLine().indexOf("Last ") < 0,
                "Blind must hide the Last line after Continue: "
                        + presentation.chromeModel().statusLine());
        assertTrue(
                presentation.chromeModel().statusLine().indexOf("  Fire ") < 0,
                "Blind must hide last-shot status after Continue: "
                        + presentation.chromeModel().statusLine());
    }

    @Test
    void incorrectGuessShowsMissBannerAndEndsTheTurn() {
        FakeEngineServices services = fakeServices();
        MatchKernel kernel = playingKernelHumanFirst(classicBoard(), classicBoard());
        PvpPresentation presentation =
                new PvpPresentation(
                        kernel, SeatId.A, SeatId.B, idleAi(), services.d3(), new Random(1));
        presentation.update(services.input(), 800, 600, services.viewport());
        fillWrongGuess(presentation.deductionBoard());

        FakeInput input = services.input();
        input.setKeyDown(io.github.worldsmiths.core.Key.G, true);
        presentation.update(input, 800, 600, services.viewport());

        assertTrue(
                "Guess incorrect — turn lost".equals(presentation.chromeModel().missBanner()),
                "miss banner missing: " + presentation.chromeModel().missBanner());
        assertTrue(kernel.activeSeat() == SeatId.B, "miss must end the human turn");
        assertTrue(kernel.viewFor(SeatId.A).fireLog().isEmpty(), "miss must not grant a bonus Fire");
    }

    @Test
    void ownTurnPortTapPracticesGuessBoardWithoutFiring() {
        FakeEngineServices services = fakeServices();
        Port entry = Port.of(Port.Side.T, 0, 8);
        MatchKernel kernel = playingKernelHumanFirst(classicBoard(), classicBoard());
        final int[] decideCount = {0};
        AiPolicy counting =
                new AiPolicy() {
                    @Override
                    public BoardState proposeSetup(MatchRules rules, Random random) {
                        return classicBoard();
                    }

                    @Override
                    public AiAction decide(MatchView view, Random random) {
                        decideCount[0]++;
                        return AiAction.fire(Port.of(Port.Side.B, 0, 8));
                    }
                };
        PvpPresentation presentation =
                new PvpPresentation(
                        kernel, SeatId.A, SeatId.B, counting, services.d3(), new Random(1));
        presentation.update(services.input(), 800, 600, services.viewport());
        assertTrue(presentation.uiPhase() == PvpPresentation.UiPhase.OWN_TURN);

        presentation.practicePort(entry);
        assertTrue(entry.equals(presentation.selectedPort()));
        assertTrue(kernel.activeSeat() == SeatId.A);
        assertTrue(decideCount[0] == 0);
        assertTrue(kernel.viewFor(SeatId.A).fireLog().isEmpty());
    }

    @Test
    void humanFireLingerShowsEntryExitOrAbsorbAndColor() {
        FakeEngineServices services = fakeServices();
        Port entry = Port.of(Port.Side.T, 0, 8);
        MatchKernel kernel = playingKernelHumanFirst(classicBoard(), classicBoard());
        PvpPresentation presentation =
                new PvpPresentation(
                        kernel, SeatId.A, SeatId.B, idleAi(), services.d3(), new Random(1));
        presentation.update(services.input(), 800, 600, services.viewport());
        assertTrue(presentation.fireAsHuman(entry).accepted());

        String linger = presentation.chromeModel().lingerLine();
        FireObservation hud = presentation.lastFirerHud();
        assertNotNull(hud);
        assertTrue(linger.contains(entry.toString()), "linger missing entry: " + linger);
        String exitLabel = hud.exitPort() == null ? "ABSORB" : hud.exitPort().toString();
        assertTrue(linger.contains(exitLabel), "linger missing exit/ABSORB: " + linger);
        assertTrue(
                linger.contains(presentation.colorPalette().label(hud.colorMask())),
                "linger missing color: " + linger);
        assertTrue(
                presentation.uiPhase() == PvpPresentation.UiPhase.FIRE_RESULT,
                "Fire must linger until Continue");
    }

    @Test
    void fireResultBoardTapDoesNotDismissLinger() {
        FakeEngineServices services = fakeServices();
        Port entry = Port.of(Port.Side.T, 0, 8);
        MatchKernel kernel = playingKernelHumanFirst(classicBoard(), classicBoard());
        final int[] decideCount = {0};
        AiPolicy counting =
                new AiPolicy() {
                    @Override
                    public BoardState proposeSetup(MatchRules rules, Random random) {
                        return classicBoard();
                    }

                    @Override
                    public AiAction decide(MatchView view, Random random) {
                        decideCount[0]++;
                        return AiAction.fire(Port.of(Port.Side.B, 0, 8));
                    }
                };
        PvpPresentation presentation =
                new PvpPresentation(
                        kernel, SeatId.A, SeatId.B, counting, services.d3(), new Random(1));
        presentation.update(services.input(), 800, 600, services.viewport());
        assertTrue(presentation.fireAsHuman(entry).accepted());

        FakeInput input = services.input();
        input.setJustTouched(true);
        input.setPointer(400, 300);
        presentation.update(input, 800, 600, services.viewport());

        assertTrue(
                presentation.uiPhase() == PvpPresentation.UiPhase.FIRE_RESULT,
                "board tap must not dismiss Fire linger; Continue is required");
        assertTrue(decideCount[0] == 0, "AI must not act while Fire result is showing");
    }

    @Test
    void continueDismissesFireResultSoTheNextSeatCanAct() {
        FakeEngineServices services = fakeServices();
        Port entry = Port.of(Port.Side.T, 0, 8);
        MatchKernel kernel = playingKernelHumanFirst(classicBoard(), classicBoard());
        final int[] decideCount = {0};
        AiPolicy counting =
                new AiPolicy() {
                    @Override
                    public BoardState proposeSetup(MatchRules rules, Random random) {
                        return classicBoard();
                    }

                    @Override
                    public AiAction decide(MatchView view, Random random) {
                        decideCount[0]++;
                        return AiAction.fire(Port.of(Port.Side.B, 0, 8));
                    }
                };
        PvpPresentation presentation =
                new PvpPresentation(
                        kernel, SeatId.A, SeatId.B, counting, services.d3(), new Random(1));
        presentation.update(services.input(), 800, 600, services.viewport());
        assertTrue(presentation.fireAsHuman(entry).accepted());

        presentation.continueLinger();

        assertTrue(
                presentation.uiPhase() != PvpPresentation.UiPhase.FIRE_RESULT,
                "Continue must dismiss Fire linger");
        advanceAiTurn(presentation, services);
        assertTrue(decideCount[0] >= 1, "next seat may act only after Continue");
    }

    @Test
    void fireResultLightsEntryAndExitPortsWithoutOpponentPath() {
        FakeEngineServices services = fakeServices();
        FakeD3 d3 = services.d3();
        Port entry = Port.of(Port.Side.T, 0, 8);
        MatchKernel kernel = playingKernelHumanFirst(classicBoard(), classicBoard());
        AiPolicy idle =
                new AiPolicy() {
                    @Override
                    public BoardState proposeSetup(MatchRules rules, Random random) {
                        return classicBoard();
                    }

                    @Override
                    public AiAction decide(MatchView view, Random random) {
                        return AiAction.fire(Port.of(Port.Side.B, 0, 8));
                    }
                };
        PvpPresentation presentation =
                new PvpPresentation(kernel, SeatId.A, SeatId.B, idle, d3, new Random(1));
        presentation.update(services.input(), 800, 600, services.viewport());
        assertTrue(presentation.fireAsHuman(entry).accepted());
        d3.clear();
        presentation.render(services.draw2d(), null, 800, 600);
        assertTrue(presentation.uiPhase() == PvpPresentation.UiPhase.FIRE_RESULT);
        FireObservation hud = presentation.lastFirerHud();
        assertNotNull(hud);
        assertNull(hud.visitedCells());
        TraceResult opponentPath = TraceCore.trace(kernel.seat(SeatId.B).secret(), entry);
        if (!opponentPath.visitedCells().isEmpty()) {
            Cell mid = opponentPath.visitedCells().get(opponentPath.visitedCells().size() / 2);
            assertNull(
                    findTrsNear(
                            d3.commands(),
                            BoardPlane.cellCenterX(mid.x()),
                            BoardPlane.cellCenterZ(mid.y())),
                    "Fire result must not draw opponent path cells");
        }
    }

    @Test
    void incomingFireBoardTapDoesNotDismissUntilContinue() {
        FakeEngineServices services = fakeServices();
        Port entry = Port.of(Port.Side.T, 0, 8);
        MatchKernel kernel = playingKernelAiFirst(classicBoard(), classicBoard());
        AiPolicy scripted =
                new AiPolicy() {
                    @Override
                    public BoardState proposeSetup(MatchRules rules, Random random) {
                        return classicBoard();
                    }

                    @Override
                    public AiAction decide(MatchView view, Random random) {
                        return AiAction.fire(entry);
                    }
                };
        PvpPresentation presentation =
                new PvpPresentation(
                        kernel, SeatId.A, SeatId.B, scripted, services.d3(), new Random(1));
        advanceAiTurn(presentation, services);
        assertTrue(presentation.uiPhase() == PvpPresentation.UiPhase.INCOMING_FIRE);

        FakeInput input = services.input();
        input.setJustTouched(true);
        input.setPointer(400, 300);
        presentation.update(input, 800, 600, services.viewport());

        assertTrue(
                presentation.uiPhase() == PvpPresentation.UiPhase.INCOMING_FIRE,
                "board tap must not dismiss Incoming Fire; Continue is required");
        presentation.continueLinger();
        assertTrue(presentation.uiPhase() == PvpPresentation.UiPhase.OWN_TURN);
        assertFalse(presentation.inputLocked());
    }

    @Test
    void incomingFireContinueDismissesBeamSoGameIsNotStuck() {
        FakeEngineServices services = fakeServices();
        Port entry = Port.of(Port.Side.T, 0, 8);
        MatchKernel kernel = playingKernelAiFirst(classicBoard(), classicBoard());
        AiPolicy scripted =
                new AiPolicy() {
                    @Override
                    public BoardState proposeSetup(MatchRules rules, Random random) {
                        return classicBoard();
                    }

                    @Override
                    public AiAction decide(MatchView view, Random random) {
                        return AiAction.fire(entry);
                    }
                };
        PvpPresentation presentation =
                new PvpPresentation(
                        kernel, SeatId.A, SeatId.B, scripted, services.d3(), new Random(1));

        advanceAiTurn(presentation, services);
        assertTrue(presentation.uiPhase() == PvpPresentation.UiPhase.INCOMING_FIRE);

        presentation.continueLinger();

        assertTrue(
                presentation.uiPhase() == PvpPresentation.UiPhase.OWN_TURN,
                "Continue must dismiss incoming beam; game was stuck with input locked");
        assertFalse(presentation.inputLocked());
    }

    @Test
    void humanFireShowsResultBeforeOpponentTurn() {
        FakeEngineServices services = fakeServices();
        FakeD3 d3 = services.d3();
        Port entry = Port.of(Port.Side.T, 0, 8);
        MatchKernel kernel = playingKernelHumanFirst(classicBoard(), classicBoard());
        final int[] decideCount = {0};
        AiPolicy counting =
                new AiPolicy() {
                    @Override
                    public BoardState proposeSetup(MatchRules rules, Random random) {
                        return classicBoard();
                    }

                    @Override
                    public AiAction decide(MatchView view, Random random) {
                        decideCount[0]++;
                        return AiAction.fire(Port.of(Port.Side.B, 0, 8));
                    }
                };
        PvpPresentation presentation =
                new PvpPresentation(kernel, SeatId.A, SeatId.B, counting, d3, new Random(1));

        presentation.update(services.input(), 800, 600, services.viewport());
        assertTrue(presentation.fireAsHuman(entry).accepted());
        presentation.update(services.input(), 800, 600, services.viewport());

        assertTrue(
                presentation.uiPhase() == PvpPresentation.UiPhase.FIRE_RESULT,
                "didnt even see results — human Fire must linger before AI");
        assertNotNull(presentation.lastFirerHud());
        assertTrue(decideCount[0] == 0, "AI must not act while Fire result is showing");

        FakeInput input = services.input();
        input.setKeyDown(io.github.worldsmiths.core.Key.ENTER, true);
        presentation.update(input, 800, 600, services.viewport());
        input.setKeyDown(io.github.worldsmiths.core.Key.ENTER, false);
        presentation.update(input, 800, 600, services.viewport());

        assertTrue(decideCount[0] >= 1 || presentation.uiPhase() != PvpPresentation.UiPhase.FIRE_RESULT);
    }

    @Test
    void endedBackStillExitsAfterAWinningHumanGuess() {
        FakeEngineServices services = fakeServices();
        MatchKernel kernel = playingKernelHumanFirst(classicBoard(), classicBoard());
        PvpPresentation presentation =
                new PvpPresentation(
                        kernel, SeatId.A, SeatId.B, idleAi(), services.d3(), new Random(1));
        final boolean[] left = {false};
        presentation.setOnLeavePlay(
                new Runnable() {
                    @Override
                    public void run() {
                        left[0] = true;
                    }
                });
        presentation.update(services.input(), 800, 600, services.viewport());
        fillClassicDeduction(presentation);
        FakeInput input = services.input();
        input.setKeyDown(io.github.worldsmiths.core.Key.G, true);
        presentation.update(input, 800, 600, services.viewport());

        assertTrue(presentation.uiPhase() == PvpPresentation.UiPhase.ENDED);
        presentation.requestLeaveConfirm();
        assertFalse(left[0], "ENDED Back/Leave must not hop away; Rematch or Hub is required");
        assertFalse(presentation.leaveConfirmOpen());
        assertTrue(presentation.chromeModel().resultOpen());
    }

    @Test
    void aiGuessHitLingersUntilContinueBeforeEnded() {
        FakeEngineServices services = fakeServices();
        MatchKernel kernel = playingKernelAiFirst(classicBoard(), classicBoard());
        AiPolicy guesser =
                new AiPolicy() {
                    @Override
                    public BoardState proposeSetup(MatchRules rules, Random random) {
                        return classicBoard();
                    }

                    @Override
                    public AiAction decide(MatchView view, Random random) {
                        return AiAction.guess(classicBoard());
                    }
                };
        PvpPresentation presentation =
                new PvpPresentation(
                        kernel, SeatId.A, SeatId.B, guesser, services.d3(), new Random(1));
        advanceAiTurn(presentation, services);

        assertTrue(
                presentation.uiPhase() != PvpPresentation.UiPhase.ENDED,
                "AI Guess hit must linger before ENDED, was " + presentation.uiPhase());
        assertTrue(
                "Opponent Guess".equals(presentation.chromeModel().phaseLine())
                        || presentation.chromeModel().statusLine().contains("Opponent Guess"),
                "AI Guess linger copy missing: " + presentation.chromeModel().statusLine());
        presentation.continueLinger();
        assertTrue(presentation.uiPhase() == PvpPresentation.UiPhase.ENDED);
        assertTrue(kernel.phase() == MatchPhase.ENDED);
    }

    @Test
    void leaveDuringAiTurnOpensConfirmAndStayKeepsTheMatch() {
        FakeEngineServices services = fakeServices();
        MatchKernel kernel = playingKernelHumanFirst(classicBoard(), classicBoard());
        PvpPresentation presentation =
                new PvpPresentation(
                        kernel, SeatId.A, SeatId.B, idleAi(), services.d3(), new Random(1));
        final boolean[] left = {false};
        presentation.setOnLeavePlay(
                new Runnable() {
                    @Override
                    public void run() {
                        left[0] = true;
                    }
                });
        presentation.update(services.input(), 800, 600, services.viewport());
        assertTrue(presentation.fireAsHuman(Port.of(Port.Side.T, 0, 8)).accepted());
        presentation.continueLinger();
        presentation.update(services.input(), 800, 600, services.viewport());
        presentation.update(services.input(), 800, 600, services.viewport());

        assertTrue(
                presentation.uiPhase() == PvpPresentation.UiPhase.AI_TURN,
                "AI turn must stay visible long enough to Leave, was " + presentation.uiPhase());
        presentation.onChromeActivated(PvpChromeUi.ID_LEAVE);
        assertTrue(presentation.leaveConfirmOpen(), "Leave during AI turn must confirm abandon");
        presentation.onChromeActivated(PvpChromeUi.ID_STAY);
        assertFalse(presentation.leaveConfirmOpen());
        assertFalse(left[0], "Stay keeps the match");
        assertTrue(kernel.phase() == MatchPhase.PLAYING);
    }

    @Test
    void aiSeatLocksHumanInput() {
        FakeEngineServices services = fakeServices();
        MatchKernel kernel = playingKernelAiFirst(classicBoard(), classicBoard());
        AiPolicy neverDecide =
                new AiPolicy() {
                    @Override
                    public BoardState proposeSetup(MatchRules rules, Random random) {
                        return classicBoard();
                    }

                    @Override
                    public AiAction decide(MatchView view, Random random) {
                        // Delayed: first decide is skipped by presentation only calling once;
                        // return fire so match progresses, but inputLocked is checked before.
                        return AiAction.fire(Port.of(Port.Side.T, 1, 8));
                    }
                };
        PvpPresentation presentation =
                new PvpPresentation(
                        kernel,
                        SeatId.A,
                        SeatId.B,
                        neverDecide,
                        services.d3(),
                        new Random(1));

        // Before AI runs this frame, active seat is AI → locked.
        assertTrue(presentation.inputLocked());
        FakeInput input = services.input();
        input.setJustTouched(true);
        input.setPointer(100, 100);
        int before = presentation.deductionBoard().remainingMirrors();
        presentation.update(input, 800, 600, services.viewport());
        // Placement during AI/incoming must not mutate deduction board.
        assertTrue(presentation.deductionBoard().remainingMirrors() == before
                || presentation.inputLocked()
                || presentation.uiPhase() == PvpPresentation.UiPhase.INCOMING_FIRE);
        assertFalse(
                presentation.uiPhase() == PvpPresentation.UiPhase.OWN_TURN
                        && !presentation.inputLocked()
                        && presentation.deductionBoard().remainingMirrors() < before);
    }

    private static void advanceAiTurn(
            PvpPresentation presentation, FakeEngineServices services) {
        for (int i = 0; i < 80; i++) {
            if (presentation.uiPhase() != PvpPresentation.UiPhase.AI_TURN) {
                return;
            }
            presentation.update(services.input(), 800, 600, services.viewport());
        }
    }

    private static void playHumanFireAndReturn(
            PvpPresentation presentation, FakeEngineServices services, Port entry) {
        assertTrue(presentation.fireAsHuman(entry).accepted());
        presentation.continueLinger();
        for (int i = 0; i < 80; i++) {
            if (presentation.uiPhase() == PvpPresentation.UiPhase.OWN_TURN) {
                return;
            }
            if (presentation.uiPhase() == PvpPresentation.UiPhase.INCOMING_FIRE
                    || presentation.uiPhase() == PvpPresentation.UiPhase.FIRE_RESULT) {
                presentation.continueLinger();
            }
            presentation.update(services.input(), 800, 600, services.viewport());
        }
        assertTrue(
                presentation.uiPhase() == PvpPresentation.UiPhase.OWN_TURN,
                "expected own turn after Fire cycle, was " + presentation.uiPhase());
    }

    private static AiPolicy idleAi() {
        return new AiPolicy() {
            @Override
            public BoardState proposeSetup(MatchRules rules, Random random) {
                return classicBoard();
            }

            @Override
            public AiAction decide(MatchView view, Random random) {
                return AiAction.fire(Port.of(Port.Side.B, 0, 8));
            }
        };
    }

    private static MatchKernel playingKernelAiFirst(BoardState human, BoardState ai) {
        Random coin =
                new Random() {
                    @Override
                    public boolean nextBoolean() {
                        return false; // Seat B (AI) first
                    }
                };
        MatchKernel kernel = new MatchKernel(MatchRules.classic(), coin);
        assertTrue(kernel.ready(SeatId.A, human).accepted());
        assertTrue(kernel.ready(SeatId.B, ai).accepted());
        return kernel;
    }

    private static MatchKernel playingKernelHumanFirst(BoardState human, BoardState ai) {
        Random coin =
                new Random() {
                    @Override
                    public boolean nextBoolean() {
                        return true; // Seat A (human) first
                    }
                };
        MatchKernel kernel = new MatchKernel(MatchRules.classic(), coin);
        assertTrue(kernel.ready(SeatId.A, human).accepted());
        assertTrue(kernel.ready(SeatId.B, ai).accepted());
        return kernel;
    }

    private static void fillClassicDeduction(PvpPresentation presentation) {
        io.github.worldsmiths.prismatrix.puzzle.PlacementBoard board = presentation.deductionBoard();
        board.place(0, 0, PieceType.ORB_1);
        board.place(1, 0, PieceType.ORB_2);
        board.place(2, 0, PieceType.ORB_3);
        board.place(3, 0, PieceType.FORWARD);
        board.place(4, 0, PieceType.FORWARD);
        board.place(5, 0, PieceType.BACK);
        board.place(6, 0, PieceType.BACK);
    }

    private static void fillWrongGuess(
            io.github.worldsmiths.prismatrix.puzzle.PlacementBoard board) {
        board.place(0, 1, PieceType.ORB_1);
        board.place(1, 1, PieceType.ORB_2);
        board.place(2, 1, PieceType.ORB_3);
        board.place(3, 1, PieceType.FORWARD);
        board.place(4, 1, PieceType.FORWARD);
        board.place(5, 1, PieceType.BACK);
        board.place(6, 1, PieceType.BACK);
    }

    private static BoardState classicBoard() {
        return BoardState.builder(8)
                .place(0, 0, PieceType.ORB_1)
                .place(1, 0, PieceType.ORB_2)
                .place(2, 0, PieceType.ORB_3)
                .place(3, 0, PieceType.FORWARD)
                .place(4, 0, PieceType.FORWARD)
                .place(5, 0, PieceType.BACK)
                .place(6, 0, PieceType.BACK)
                .build();
    }

    private static FakeEngineServices fakeServices() {
        FakeEngineServices services = new FakeEngineServices();
        PrismatrixTheme.seedFakeTextures(services.textures());
        return services;
    }

    private static PvpChromeController attachHistoryChrome(
            PvpPresentation presentation, FakeEngineServices services) {
        services.graphics().setSize(360, 640);
        services.viewport().onWindowResize(360, 640);
        services.ui().putFont("fonts/hud.fnt");
        io.github.worldsmiths.core.Font font = services.ui().createFont("fonts/hud.fnt");
        PvpChromeController chrome =
                new PvpChromeController(services.uiKit(), font);
        chrome.setViewport(360, 640);
        presentation.attachChrome(chrome);
        return chrome;
    }

    private static int visibleHistoryRows(PvpChromeController chrome) {
        int count = 0;
        for (int i = 0; i < PvpChromeUi.HISTORY_ROW_CAP; i++) {
            if (chrome.historyRow(i).box.visible()) {
                count++;
            }
        }
        return count;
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

    private static FakeD3.Command findSelectedTopPortPad(
            List<FakeD3.Command> commands, Port port) {
        float x = BoardPlane.cellCenterX(port.index());
        for (FakeD3.Command command : commands) {
            if (command.kind == FakeD3.Command.Kind.INSTANCE_TRS
                    && Math.abs(command.x - x) < 1e-3f
                    && command.z < 0f
                    && Math.abs(command.scaleY - 1.8f) < 1e-4f) {
                return command;
            }
        }
        return null;
    }

    private static FakeD3.Command findSetEmissive(List<FakeD3.Command> commands, int instanceId) {
        for (FakeD3.Command command : commands) {
            if (command.kind == FakeD3.Command.Kind.SET_EMISSIVE && command.i0 == instanceId) {
                return command;
            }
        }
        return null;
    }

    private static boolean isReadableGold(float r, float g, float b, float a) {
        return r >= 0.85f && g >= 0.55f && g <= 0.90f && b <= 0.35f && Math.abs(a - 1f) < 1e-4f;
    }

    private static float boardPitchDegrees(List<FakeD3.Command> commands) {
        FakeD3.Command last = null;
        for (FakeD3.Command command : commands) {
            if (command.kind == FakeD3.Command.Kind.CAMERA_POSITION) {
                last = command;
            }
        }
        if (last == null) {
            return Float.NaN;
        }
        return (float) Math.toDegrees(Math.atan2(last.z - BoardPlane.boardCenterZ(8), last.y));
    }
}
