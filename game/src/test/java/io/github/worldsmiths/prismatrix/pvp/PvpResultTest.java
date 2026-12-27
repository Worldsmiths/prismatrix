package io.github.worldsmiths.prismatrix.pvp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.worldsmiths.core.FakeDraw2D;
import io.github.worldsmiths.core.FakeEngineServices;
import io.github.worldsmiths.core.FakeInput;
import io.github.worldsmiths.core.Font;
import io.github.worldsmiths.core.Key;
import io.github.worldsmiths.core.ui.FakeUiKit;
import io.github.worldsmiths.core.ui.UiBounds;
import io.github.worldsmiths.prismatrix.PrismatrixTheme;
import io.github.worldsmiths.prismatrix.optics.BoardState;
import io.github.worldsmiths.prismatrix.optics.OrbColorPalette;
import io.github.worldsmiths.prismatrix.optics.PieceType;
import io.github.worldsmiths.prismatrix.optics.Port;
import io.github.worldsmiths.prismatrix.puzzle.PlacementBoard;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

/** Result modal, forfeit copy, Rematch, and hidden secrets after ENDED. */
class PvpResultTest {

    @Test
    void winningHumanGuessShowsYouWinCorrectGuessRematchAndHub() {
        FakeEngineServices services = fakeServices();
        MatchKernel kernel = playingKernelHumanFirst(classicBoard(), classicBoard());
        PvpPresentation presentation =
                new PvpPresentation(
                        kernel, SeatId.A, SeatId.B, idleAi(), services.d3(), new Random(1));
        presentation.update(services.input(), 800, 600, services.viewport());
        fillClassicDeduction(presentation);
        FakeInput input = services.input();
        input.setKeyDown(Key.G, true);
        presentation.update(input, 800, 600, services.viewport());

        assertEquals(PvpPresentation.UiPhase.ENDED, presentation.uiPhase());
        PvpChromeUi.Model result = presentation.chromeModel();
        assertEquals("You win", result.resultTitle(), "winning Guess must name You win");
        assertEquals(
                "Correct Guess",
                result.resultReason(),
                "WIN reason must name Correct Guess, was " + result.resultReason());
        assertTrue(result.resultOpen(), "result modal must open after the match ends");
        assertTrue(
                result.resultTitle().contains("You win")
                        && !result.statusLine().equals("PvP: ENDED"),
                "ENDED must not use PvP: ENDED as the only result: " + result.statusLine());
    }

    @Test
    void losingAiGuessAfterLingerShowsYouLoseAndCorrectGuess() {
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

        assertEquals(
                PvpPresentation.UiPhase.AI_GUESS_LINGER,
                presentation.uiPhase(),
                "result must wait for the AI Guess linger");
        assertFalse(
                presentation.chromeModel().resultOpen(),
                "result modal must stay closed during AI Guess linger");
        presentation.continueLinger();
        assertEquals(PvpPresentation.UiPhase.ENDED, presentation.uiPhase());
        PvpChromeUi.Model result = presentation.chromeModel();
        assertEquals("You lose", result.resultTitle());
        assertEquals("Correct Guess", result.resultReason());
        assertTrue(result.resultOpen());
    }

    @Test
    void resultChromeShowsRematchAndHub() {
        FakeEngineServices services = fakeServices();
        services.graphics().setSize(360, 640);
        services.viewport().onWindowResize(360, 640);
        services.ui().putFont("fonts/hud.fnt");
        Font font = services.ui().createFont("fonts/hud.fnt");
        FakeUiKit uiKit = services.uiKit();
        PvpChromeUi.seedFakeMeasures(uiKit, seedEndedModel());

        MatchKernel kernel = playingKernelHumanFirst(classicBoard(), classicBoard());
        PvpPresentation presentation =
                new PvpPresentation(
                        kernel, SeatId.A, SeatId.B, idleAi(), services.d3(), new Random(1));
        presentation.update(services.input(), 360, 640, services.viewport());
        fillClassicDeduction(presentation);
        FakeInput input = services.input();
        input.setKeyDown(Key.G, true);
        presentation.update(input, 360, 640, services.viewport());

        PvpChromeController chrome = new PvpChromeController(uiKit, font);
        chrome.setViewport(360, 640);
        chrome.sync(presentation.chromeModel());
        chrome.draw(services.draw2d(), font);

        UiBounds rematch = chrome.buttonBounds(PvpChromeUi.ID_REMATCH);
        UiBounds hub = chrome.buttonBounds(PvpChromeUi.ID_RESULT_HUB);
        assertTrue(rematch != null && rematch.width > 0f, "Rematch must be on the result modal");
        assertTrue(hub != null && hub.width > 0f, "Hub must be on the result modal");
        assertEquals("You win", presentation.chromeModel().resultTitle());
    }

    @Test
    void matchOverShowsDeductionBoardCaptionInTheBottomDock() {
        FakeEngineServices services = fakeServices();
        services.graphics().setSize(360, 640);
        services.viewport().onWindowResize(360, 640);
        services.ui().putFont("fonts/hud.fnt");
        Font font = services.ui().createFont("fonts/hud.fnt");
        FakeUiKit uiKit = services.uiKit();
        PvpChromeUi.seedFakeMeasures(uiKit, seedEndedModel());

        MatchKernel kernel = playingKernelHumanFirst(classicBoard(), classicBoard());
        PvpPresentation presentation =
                new PvpPresentation(
                        kernel, SeatId.A, SeatId.B, idleAi(), services.d3(), new Random(1));
        presentation.update(services.input(), 360, 640, services.viewport());
        fillClassicDeduction(presentation);
        FakeInput input = services.input();
        input.setKeyDown(Key.G, true);
        presentation.update(input, 360, 640, services.viewport());

        PvpChromeController chrome = new PvpChromeController(uiKit, font);
        chrome.setViewport(360, 640);
        chrome.sync(presentation.chromeModel());
        chrome.draw(services.draw2d(), font);

        assertEquals(PvpPresentation.UiPhase.ENDED, presentation.uiPhase());
        assertEquals(
                PvpChromeUi.LABEL_DEDUCTION_BOARD,
                chrome.label(PvpChromeUi.ID_HUD_DEDUCTION).text(),
                "Match over must name Your deduction board");
        assertTrue(
                chrome.label(PvpChromeUi.ID_HUD_DEDUCTION).visible(),
                "deduction board caption must be visible after the result");
        UiBounds caption = chrome.label(PvpChromeUi.ID_HUD_DEDUCTION).bounds();
        UiBounds bottom = chrome.dockBounds(PvpChromeUi.ID_BOTTOM);
        assertTrue(caption != null && bottom != null, "deduction caption and BOTTOM dock must layout");
        assertTrue(
                caption.y >= bottom.y - 0.5f
                        && caption.y + caption.height <= bottom.y + bottom.height + 0.5f,
                "Your deduction board must sit in the BOTTOM dock, y="
                        + caption.y
                        + " bottom="
                        + bottom.y
                        + ".."
                        + (bottom.y + bottom.height));
        assertEquals(
                null,
                presentation.secretBoard().pieceAt(0, 1),
                "opponent secret must stay hidden after the result");
    }

    @Test
    void resultModalKeepsYourDeductionBoardReadableOn360x640() {
        FakeEngineServices services = fakeServices();
        services.graphics().setSize(360, 640);
        services.viewport().onWindowResize(360, 640);
        services.ui().putFont("fonts/hud.fnt");
        Font font = services.ui().createFont("fonts/hud.fnt");
        FakeUiKit uiKit = services.uiKit();
        PvpChromeUi.seedFakeMeasures(uiKit, seedEndedModel());

        MatchKernel kernel = playingKernelHumanFirst(classicBoard(), classicBoard());
        PvpPresentation presentation =
                new PvpPresentation(
                        kernel, SeatId.A, SeatId.B, idleAi(), services.d3(), new Random(1));
        presentation.update(services.input(), 360, 640, services.viewport());
        fillClassicDeduction(presentation);
        FakeInput input = services.input();
        input.setKeyDown(Key.G, true);
        presentation.update(input, 360, 640, services.viewport());

        PvpChromeController chrome = new PvpChromeController(uiKit, font);
        chrome.setViewport(360, 640);
        chrome.sync(presentation.chromeModel());
        uiKit.clearCommands();
        services.draw2d().clear();
        chrome.draw(services.draw2d(), font);

        assertDeductionBoardReadableWithResult(services, uiKit, chrome, presentation);
    }

    @Test
    void loseAfterLingerKeepsYourDeductionBoardReadableOn360x640() {
        FakeEngineServices services = fakeServices();
        services.graphics().setSize(360, 640);
        services.viewport().onWindowResize(360, 640);
        services.ui().putFont("fonts/hud.fnt");
        Font font = services.ui().createFont("fonts/hud.fnt");
        FakeUiKit uiKit = services.uiKit();
        PvpChromeUi.seedFakeMeasures(uiKit, seedEndedModel());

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
        assertEquals(PvpPresentation.UiPhase.AI_GUESS_LINGER, presentation.uiPhase());
        presentation.continueLinger();
        presentation.update(services.input(), 360, 640, services.viewport());

        PvpChromeController chrome = new PvpChromeController(uiKit, font);
        chrome.setViewport(360, 640);
        chrome.sync(presentation.chromeModel());
        uiKit.clearCommands();
        services.draw2d().clear();
        chrome.draw(services.draw2d(), font);

        assertEquals("You lose", presentation.chromeModel().resultTitle());
        assertDeductionBoardReadableWithResult(services, uiKit, chrome, presentation);
    }

    @Test
    void forfeitResultKeepsYourDeductionBoardReadableOn360x640() {
        FakeEngineServices services = fakeServices();
        services.graphics().setSize(360, 640);
        services.viewport().onWindowResize(360, 640);
        services.ui().putFont("fonts/hud.fnt");
        Font font = services.ui().createFont("fonts/hud.fnt");
        FakeUiKit uiKit = services.uiKit();
        PvpChromeUi.seedFakeMeasures(uiKit, seedEndedModel());

        MatchRules rules = MatchRules.builder().setupSeconds(Integer.valueOf(30)).build();
        MatchKernel kernel = new MatchKernel(rules, new Random(1));
        PvpPresentation presentation =
                new PvpPresentation(
                        kernel, SeatId.A, SeatId.B, idleAi(), services.d3(), new Random(1));
        presentation.updateTimers(30f);
        presentation.update(services.input(), 360, 640, services.viewport());

        PvpChromeController chrome = new PvpChromeController(uiKit, font);
        chrome.setViewport(360, 640);
        chrome.sync(presentation.chromeModel());
        uiKit.clearCommands();
        services.draw2d().clear();
        chrome.draw(services.draw2d(), font);

        assertEquals("You lose", presentation.chromeModel().resultTitle());
        assertEquals("Time forfeit · setup clock", presentation.chromeModel().resultReason());
        assertDeductionBoardReadableWithResult(services, uiKit, chrome, presentation);
    }

    @Test
    void androidBackDoesNotDismissTheResult() {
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
        input.setKeyDown(Key.G, true);
        presentation.update(input, 800, 600, services.viewport());
        input.setKeyDown(Key.G, false);
        presentation.update(input, 800, 600, services.viewport());

        assertTrue(presentation.chromeModel().resultOpen());
        input.setKeyDown(Key.BACK, true);
        presentation.update(input, 800, 600, services.viewport());
        input.setKeyDown(Key.BACK, false);
        presentation.update(input, 800, 600, services.viewport());
        input.setKeyDown(Key.ESCAPE, true);
        presentation.update(input, 800, 600, services.viewport());
        input.setKeyDown(Key.ESCAPE, false);
        presentation.update(input, 800, 600, services.viewport());
        presentation.requestLeaveConfirm();

        assertFalse(left[0], "Back / Esc / Leave on the result must not hop away");
        assertTrue(presentation.chromeModel().resultOpen(), "result stays until Rematch or Hub");
        assertEquals(PvpPresentation.UiPhase.ENDED, presentation.uiPhase());
        assertFalse(presentation.leaveConfirmOpen());
    }

    @Test
    void resultKeepsTheOpponentSecretHidden() {
        FakeEngineServices services = fakeServices();
        BoardState human = classicBoard();
        BoardState opponent = distinctOpponentBoard();
        MatchKernel kernel = playingKernelAiFirst(human, opponent);
        AiPolicy guesser =
                new AiPolicy() {
                    @Override
                    public BoardState proposeSetup(MatchRules rules, Random random) {
                        return opponent;
                    }

                    @Override
                    public AiAction decide(MatchView view, Random random) {
                        return AiAction.guess(human);
                    }
                };
        PvpPresentation presentation =
                new PvpPresentation(
                        kernel, SeatId.A, SeatId.B, guesser, services.d3(), new Random(1));
        fillWrongHypothesis(presentation);
        advanceAiTurn(presentation, services);
        presentation.continueLinger();

        assertEquals(PvpPresentation.UiPhase.ENDED, presentation.uiPhase());
        assertEquals("You lose", presentation.chromeModel().resultTitle());
        assertEquals(
                PieceType.ORB_1,
                presentation.deductionBoard().pieceAt(0, 2),
                "result keeps the human hypothesis board");
        assertEquals(
                null,
                presentation.deductionBoard().pieceAt(0, 1),
                "opponent secret must not be copied onto the deduction board");
        assertEquals(
                null,
                presentation.secretBoard().pieceAt(0, 1),
                "opponent secret must stay hidden after the result");
        String copy =
                presentation.chromeModel().resultTitle()
                        + " "
                        + presentation.chromeModel().resultReason()
                        + " "
                        + presentation.chromeModel().statusLine();
        assertFalse(copy.contains("opponent secret"), copy);
    }

    @Test
    void timedForfeitResultNamesForfeit() {
        FakeEngineServices services = fakeServices();
        MatchRules rules = MatchRules.builder().setupSeconds(Integer.valueOf(30)).build();
        MatchKernel kernel = new MatchKernel(rules, new Random(1));
        PvpPresentation presentation =
                new PvpPresentation(
                        kernel, SeatId.A, SeatId.B, idleAi(), services.d3(), new Random(1));
        presentation.updateTimers(30f);

        assertEquals(MatchPhase.ENDED, presentation.kernelPhase());
        assertEquals(EndReason.FORFEIT, presentation.endReason());
        PvpChromeUi.Model result = presentation.chromeModel();
        assertEquals("You lose", result.resultTitle());
        assertEquals(
                "Time forfeit · setup clock",
                result.resultReason(),
                "timed setup forfeit result must name the setup clock, was " + result.resultReason());
        assertTrue(result.resultOpen());
        assertTrue(
                result.clockLine().isEmpty() || result.clockLine() != null,
                "clock line stays a HUD concern");
    }

    @Test
    void matchClockForfeitNamesTheMatchClock() {
        FakeEngineServices services = fakeServices();
        MatchRules rules = MatchRules.builder().matchSeconds(Integer.valueOf(180)).build();
        MatchKernel kernel = new MatchKernel(rules, new Random() {
            @Override
            public boolean nextBoolean() {
                return true;
            }
        });
        assertTrue(kernel.ready(SeatId.A, classicBoard()).accepted());
        assertTrue(kernel.ready(SeatId.B, classicBoard()).accepted());
        PvpPresentation presentation =
                new PvpPresentation(
                        kernel, SeatId.A, SeatId.B, idleAi(), services.d3(), new Random(1));
        presentation.updateTimers(180f);

        assertEquals(MatchPhase.ENDED, presentation.kernelPhase());
        assertEquals(EndReason.FORFEIT, presentation.endReason());
        PvpChromeUi.Model result = presentation.chromeModel();
        assertEquals(
                "Time forfeit · match clock",
                result.resultReason(),
                "match-clock forfeit must name the match clock, was " + result.resultReason());
        assertTrue(result.resultOpen());
    }

    @Test
    void setupClockForfeitNamesTheSetupClock() {
        FakeEngineServices services = fakeServices();
        MatchRules rules = MatchRules.builder().setupSeconds(Integer.valueOf(30)).build();
        MatchKernel kernel = new MatchKernel(rules, new Random(1));
        PvpPresentation presentation =
                new PvpPresentation(
                        kernel, SeatId.A, SeatId.B, idleAi(), services.d3(), new Random(1));
        presentation.updateTimers(30f);

        assertEquals(MatchPhase.ENDED, presentation.kernelPhase());
        assertEquals(EndReason.FORFEIT, presentation.endReason());
        PvpChromeUi.Model result = presentation.chromeModel();
        assertEquals(
                "Time forfeit · setup clock",
                result.resultReason(),
                "setup-clock forfeit must name the setup clock, was " + result.resultReason());
        assertTrue(result.resultOpen());
    }

    private static void assertDeductionBoardReadableWithResult(
            FakeEngineServices services,
            FakeUiKit uiKit,
            PvpChromeController chrome,
            PvpPresentation presentation) {
        assertEquals(PvpPresentation.UiPhase.ENDED, presentation.uiPhase());
        assertTrue(presentation.chromeModel().resultOpen(), "result modal must be open");
        assertTrue(
                drewFullViewportScrim(services.draw2d().commands(), 360f, 640f),
                "result modal paints a full-viewport 0.45 scrim");

        int modalAt =
                lastDrawIndex(
                        uiKit.commands(), FakeUiKit.Command.Kind.DRAW_MODAL, PvpChromeUi.ID_LEAVE_CONFIRM);
        int titleAt =
                lastDrawIndex(
                        uiKit.commands(), FakeUiKit.Command.Kind.DRAW_LABEL, PvpChromeUi.ID_RESULT_TITLE);
        assertTrue(modalAt >= 0, "result modal must paint");
        assertTrue(titleAt > modalAt, "result title must paint after the scrim");

        FakeUiKit.Command resultBody = lastLayout(uiKit.commands(), PvpChromeUi.ID_RESULT_BODY);
        FakeUiKit.Command readable = lastLayout(uiKit.commands(), PvpChromeUi.ID_RESULT_DEDUCTION);
        assertTrue(
                readable != null,
                "Your deduction board must be readable with the result, not only a BOTTOM label under the full-viewport scrim");
        int captionAt =
                lastDrawIndex(
                        uiKit.commands(),
                        FakeUiKit.Command.Kind.DRAW_LABEL,
                        PvpChromeUi.ID_RESULT_DEDUCTION);
        assertTrue(
                captionAt > modalAt,
                "Your deduction board must paint with the result after the scrim, captionDraw="
                        + captionAt
                        + " modalDraw="
                        + modalAt);
        assertTrue(resultBody != null, "result body must layout");
        assertTrue(
                readable.y >= resultBody.y - 0.5f
                        && readable.y + readable.height <= resultBody.y + resultBody.height + 0.5f
                        && readable.x >= resultBody.x - 0.5f
                        && readable.x + readable.width <= resultBody.x + resultBody.width + 0.5f,
                "Your deduction board must sit on the result body, caption="
                        + readable.x
                        + ","
                        + readable.y
                        + " "
                        + readable.width
                        + "x"
                        + readable.height
                        + " body="
                        + resultBody.x
                        + ","
                        + resultBody.y
                        + " "
                        + resultBody.width
                        + "x"
                        + resultBody.height);
        assertEquals(
                PvpChromeUi.LABEL_DEDUCTION_BOARD,
                chrome.label(PvpChromeUi.ID_RESULT_DEDUCTION).text(),
                "result must name Your deduction board");
        assertTrue(
                chrome.label(PvpChromeUi.ID_RESULT_DEDUCTION).visible(),
                "Your deduction board must stay visible while the result is open");

        UiBounds rematch = chrome.buttonBounds(PvpChromeUi.ID_REMATCH);
        UiBounds hub = chrome.buttonBounds(PvpChromeUi.ID_RESULT_HUB);
        assertTrue(rematch != null && rematch.width > 0f, "Rematch must stay on the result modal");
        assertTrue(hub != null && hub.width > 0f, "Hub must stay on the result modal");
        assertEquals(
                "ghost",
                chrome.button(PvpChromeUi.ID_RESULT_HUB).variation(),
                "result Hub must use ghost chrome");
        assertEquals(
                null,
                presentation.secretBoard().pieceAt(0, 1),
                "opponent secret must stay hidden after the result");
    }

    private static boolean drewFullViewportScrim(
            List<FakeDraw2D.Command> commands, float width, float height) {
        for (int i = 0; i < commands.size(); i++) {
            FakeDraw2D.Command command = commands.get(i);
            if (command.kind == FakeDraw2D.Command.Kind.RECT
                    && Math.abs(command.x1) < 0.5f
                    && Math.abs(command.y1) < 0.5f
                    && Math.abs(command.x2 - width) < 0.5f
                    && Math.abs(command.y2 - height) < 0.5f
                    && command.r == 0f
                    && command.g == 0f
                    && command.b == 0f
                    && Math.abs(command.alpha - 0.45f) < 0.01f) {
                return true;
            }
        }
        return false;
    }

    private static int lastDrawIndex(
            List<FakeUiKit.Command> commands, FakeUiKit.Command.Kind kind, String id) {
        int last = -1;
        for (int i = 0; i < commands.size(); i++) {
            FakeUiKit.Command command = commands.get(i);
            if (command.kind == kind && id.equals(command.id)) {
                last = i;
            }
        }
        return last;
    }

    private static FakeUiKit.Command lastLayout(List<FakeUiKit.Command> commands, String id) {
        FakeUiKit.Command last = null;
        for (int i = 0; i < commands.size(); i++) {
            FakeUiKit.Command command = commands.get(i);
            if (command.kind == FakeUiKit.Command.Kind.LAYOUT && id.equals(command.id)) {
                last = command;
            }
        }
        return last;
    }

    private static PvpChromeUi.Model seedEndedModel() {
        return new PvpChromeUi.Model(
                PvpPresentation.UiPhase.ENDED,
                null,
                null,
                Collections.<ObservedShot>emptyList(),
                null,
                null,
                false,
                false,
                false,
                false,
                false,
                OrbColorPalette.defaultPalette());
    }

    private static void fillWrongHypothesis(PvpPresentation presentation) {
        PlacementBoard board = presentation.deductionBoard();
        board.place(0, 2, PieceType.ORB_1);
        board.place(1, 2, PieceType.ORB_2);
        board.place(2, 2, PieceType.ORB_3);
        board.place(3, 2, PieceType.FORWARD);
        board.place(4, 2, PieceType.FORWARD);
        board.place(5, 2, PieceType.BACK);
        board.place(6, 2, PieceType.BACK);
    }

    private static void fillClassicDeduction(PvpPresentation presentation) {
        PlacementBoard board = presentation.deductionBoard();
        board.place(0, 0, PieceType.ORB_1);
        board.place(1, 0, PieceType.ORB_2);
        board.place(2, 0, PieceType.ORB_3);
        board.place(3, 0, PieceType.FORWARD);
        board.place(4, 0, PieceType.FORWARD);
        board.place(5, 0, PieceType.BACK);
        board.place(6, 0, PieceType.BACK);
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

    private static void advanceAiTurn(
            PvpPresentation presentation, FakeEngineServices services) {
        for (int i = 0; i < 80; i++) {
            if (presentation.uiPhase() != PvpPresentation.UiPhase.AI_TURN) {
                return;
            }
            presentation.update(services.input(), 800, 600, services.viewport());
        }
    }

    private static MatchKernel playingKernelAiFirst(BoardState human, BoardState ai) {
        Random coin =
                new Random() {
                    @Override
                    public boolean nextBoolean() {
                        return false;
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
                        return true;
                    }
                };
        MatchKernel kernel = new MatchKernel(MatchRules.classic(), coin);
        assertTrue(kernel.ready(SeatId.A, human).accepted());
        assertTrue(kernel.ready(SeatId.B, ai).accepted());
        return kernel;
    }

    private static FakeEngineServices fakeServices() {
        FakeEngineServices services = new FakeEngineServices();
        PrismatrixTheme.seedFakeTextures(services.textures());
        return services;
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

    private static BoardState distinctOpponentBoard() {
        return BoardState.builder(8)
                .place(0, 1, PieceType.ORB_1)
                .place(1, 1, PieceType.ORB_2)
                .place(2, 1, PieceType.ORB_3)
                .place(3, 1, PieceType.FORWARD)
                .place(4, 1, PieceType.FORWARD)
                .place(5, 1, PieceType.BACK)
                .place(6, 1, PieceType.BACK)
                .build();
    }
}
