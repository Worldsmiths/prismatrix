package io.github.worldsmiths.prismatrix.pvp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.worldsmiths.core.DrawMode;
import io.github.worldsmiths.core.FakeDraw2D;
import io.github.worldsmiths.core.FakeEngineServices;
import io.github.worldsmiths.core.FakeInput;
import io.github.worldsmiths.core.FakeUi;
import io.github.worldsmiths.core.Font;
import io.github.worldsmiths.core.Key;
import io.github.worldsmiths.prismatrix.PlayMetrics;
import io.github.worldsmiths.prismatrix.PrismatrixTheme;
import io.github.worldsmiths.core.ui.FakeUiKit;
import io.github.worldsmiths.core.ui.Insets;
import io.github.worldsmiths.core.ui.Theme;
import io.github.worldsmiths.core.ui.UiBounds;
import io.github.worldsmiths.core.ui.UiPointers;
import io.github.worldsmiths.prismatrix.optics.BoardState;
import io.github.worldsmiths.prismatrix.optics.Cell;
import io.github.worldsmiths.prismatrix.optics.OrbColorPalette;
import io.github.worldsmiths.prismatrix.optics.PieceType;
import io.github.worldsmiths.prismatrix.optics.Port;
import io.github.worldsmiths.prismatrix.puzzle.PlacementBoard;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** UiKit PvP play chrome: Ready / Fire / Guess activate without keyboard. */
class PvpChromeUiTest {

    private FakeEngineServices services;
    private FakeUiKit uiKit;
    private Font font;
    private PvpChromeController chrome;

    @BeforeEach
    void setUp() {
        services = new FakeEngineServices();
        uiKit = services.uiKit();
        seedPvpMeasures(uiKit);
        services.graphics().setSize(800, 600);
        services.viewport().onWindowResize(800, 600);
        services.ui().putFont("fonts/hud.fnt");
        font = services.ui().createFont("fonts/hud.fnt");
        PrismatrixTheme.seedFakeTextures(services.textures());
        chrome = new PvpChromeController(uiKit, font);
        UiPointers.reset();
    }

    @Test
    void pvpChromeTopDockDrawsWithNineSliceSkin() {
        PvpChromeUi.Model model =
                model(PvpPresentation.UiPhase.OWN_TURN, false, true, true, true);
        seedStatusLine(uiKit, model);
        chrome.sync(model);
        chrome.draw(services.draw2d(), font);

        assertTrue(
                containsTexturedRegion(services.draw2d().commands(), PrismatrixTheme.PANEL_NINE),
                "PvP TOP nested card must paint Theme nine-slice " + PrismatrixTheme.PANEL_NINE);
        assertTrue(
                contains(uiKit.commands(), FakeUiKit.Command.Kind.CREATE, PvpChromeUi.ID_READY)
                        || contains(
                                uiKit.commands(), FakeUiKit.Command.Kind.CREATE, PvpChromeUi.ID_FIRE),
                "restyle keeps Ready / Fire tap ids");
        chrome.buttonBounds(PvpChromeUi.ID_LEAVE);
        chrome.buttonBounds(PvpChromeUi.ID_FIRE);
        chrome.buttonBounds(PvpChromeUi.ID_GUESS);
    }

    @Test
    void buildRecordsReadyFireGuessCreateIds() {
        PvpChromeUi.Model model =
                model(PvpPresentation.UiPhase.OWN_TURN, false, true, true, true);
        seedStatusLine(uiKit, model);
        chrome.sync(model);
        chrome.draw(services.draw2d(), font);

        assertTrue(
                contains(uiKit.commands(), FakeUiKit.Command.Kind.CREATE, PvpChromeUi.ID_FIRE),
                "CREATE pvp-fire");
        assertTrue(
                contains(uiKit.commands(), FakeUiKit.Command.Kind.CREATE, PvpChromeUi.ID_GUESS),
                "CREATE pvp-guess");
    }

    @Test
    void hudPhaseAndTrayChangesKeepTheExistingChromeTree() {
        PvpChromeUi.Model setup =
                model(PvpPresentation.UiPhase.SETUP, true, false, false, true);
        seedStatusLine(uiKit, setup);
        chrome.setViewport(360, 640);
        chrome.sync(setup);
        chrome.draw(services.draw2d(), font);

        PvpChromeUi.Model ownTurn =
                model(PvpPresentation.UiPhase.OWN_TURN, false, true, true, true);
        seedStatusLine(uiKit, ownTurn);
        uiKit.clearCommands();
        chrome.sync(ownTurn);
        chrome.draw(services.draw2d(), font);

        assertFalse(
                contains(uiKit.commands(), FakeUiKit.Command.Kind.CREATE, PvpChromeUi.ID_LEAVE),
                "phase and HUD changes update chrome in place");
        assertFalse(
                contains(uiKit.commands(), FakeUiKit.Command.Kind.DISPOSE, PvpChromeUi.ID_LEAVE),
                "phase change must not kit.clear the retained tree");
    }

    @Test
    void liveChromeDocksStatusOnTopAndVerbsOnBottom() {
        chrome.setViewport(360, 640);
        PvpChromeUi.Model model =
                model(PvpPresentation.UiPhase.OWN_TURN, false, true, true, true);
        seedStatusLine(uiKit, model);
        chrome.sync(model);
        chrome.draw(services.draw2d(), font);

        UiBounds top = chrome.dockBounds(PvpChromeUi.ID_TOP);
        UiBounds bottom = chrome.dockBounds(PvpChromeUi.ID_BOTTOM);
        UiBounds fire = chrome.buttonBounds(PvpChromeUi.ID_FIRE);
        assertTrue(top.y < 80f, "TOP dock must sit at the top, y=" + top.y);
        assertTrue(
                bottom.y >= 320f,
                "BOTTOM dock must sit in the bottom half, y=" + bottom.y);
        assertTrue(fire.y >= 320f, "Fire must sit in the bottom dock, y=" + fire.y);
        assertTrue(
                top.y + top.height < bottom.y,
                "board band must remain between TOP and BOTTOM docks");
    }

    @Test
    void setupRemainingInventorySitsInTheTopDock() {
        MatchKernel kernel = new MatchKernel(MatchRules.classic(), new Random(1));
        PvpPresentation presentation =
                new PvpPresentation(
                        kernel, SeatId.A, SeatId.B, idleAi(), services.d3(), new Random(1));
        presentation.update(services.input(), 360, 640, services.viewport());
        chrome.setViewport(360, 640);
        PvpChromeUi.Model model = chromeModel(presentation, false, false, false);
        seedStatusLine(uiKit, model);
        chrome.sync(model);
        chrome.draw(services.draw2d(), font);

        String remainingText = model.remainingLine();
        assertTrue(
                remainingText.contains("Orbs 3 left") && remainingText.contains("Mirrors 4 left"),
                remainingText);
        assertTrue(
                containsDrawn(services.ui(), remainingText),
                "SETUP remaining inventory must be visible: " + remainingText);
        FakeUiKit.Command remaining = lastLayout(uiKit.commands(), PvpChromeUi.ID_HUD_REMAINING);
        assertNotNull(remaining, "remaining inventory must be laid out");
        UiBounds top = chrome.dockBounds(PvpChromeUi.ID_TOP);
        UiBounds bottom = chrome.dockBounds(PvpChromeUi.ID_BOTTOM);
        assertTrue(
                remaining.y >= top.y - 0.5f && remaining.y + remaining.height <= top.y + top.height + 0.5f,
                "remaining inventory must sit in the TOP dock, y="
                        + remaining.y
                        + " top="
                        + top.y
                        + ".."
                        + (top.y + top.height));
        assertTrue(
                remaining.y + remaining.height <= bottom.y + 0.5f,
                "remaining inventory must not sit in the BOTTOM dock, remainingY="
                        + remaining.y
                        + " bottomY="
                        + bottom.y);
    }

    @Test
    void practicePreviewUsesFilledPracticePill() {
        MatchKernel kernel = new MatchKernel(MatchRules.classic(), new Random(1));
        PvpPresentation presentation =
                new PvpPresentation(
                        kernel, SeatId.A, SeatId.B, idleAi(), services.d3(), new Random(1));
        presentation.update(services.input(), 360, 640, services.viewport());
        presentation.practicePort(Port.of(Port.Side.T, 0, 8));
        chrome.setViewport(360, 640);
        PvpChromeUi.Model model = chromeModel(presentation, false, false, false);
        seedStatusLine(uiKit, model);
        chrome.sync(model);
        services.draw2d().clear();
        services.ui().clear();
        chrome.draw(services.draw2d(), font);

        assertEquals(PvpChromeUi.PRACTICE_LABEL, model.practiceLabel());
        assertTrue(
                containsDrawn(services.ui(), PvpChromeUi.PRACTICE_LABEL),
                "Practice — local preview must be visible when a port is previewed");
        assertEquals(
                "practice",
                chrome.label(PvpChromeUi.ID_HUD_PRACTICE).variation(),
                "Practice must use Label variation practice as a filled pill");
        Theme theme = PrismatrixTheme.restyle();
        Theme.LabelVariation skin = theme.labelVariation("practice");
        assertTrue(skin != null, "restyle must author Label practice");
        assertTrue(
                containsFilledColor(
                        services.draw2d().commands(), skin.fillR, skin.fillG, skin.fillB, skin.fillA),
                "Practice pill must paint the practice fill");
    }

    @Test
    void incorrectGuessShowsFilledMissBanner() {
        MatchKernel kernel = playingHumanFirst();
        PvpPresentation presentation =
                new PvpPresentation(
                        kernel, SeatId.A, SeatId.B, idleAi(), services.d3(), new Random(1));
        presentation.update(services.input(), 360, 640, services.viewport());
        fillWrongGuess(presentation.deductionBoard());
        FakeInput input = services.input();
        input.setKeyDown(Key.G, true);
        presentation.update(input, 360, 640, services.viewport());
        chrome.setViewport(360, 640);
        PvpChromeUi.Model model = chromeModel(presentation, false, false, false);
        seedStatusLine(uiKit, model);
        chrome.sync(model);
        services.draw2d().clear();
        services.ui().clear();
        chrome.draw(services.draw2d(), font);

        assertEquals(PvpChromeUi.LABEL_MISS, model.missBanner());
        assertTrue(
                containsDrawn(services.ui(), PvpChromeUi.LABEL_MISS),
                "Guess incorrect — turn lost must be visible after a miss");
        assertEquals(
                "banner",
                chrome.label(PvpChromeUi.ID_HUD_MISS).variation(),
                "Miss must use Label variation banner as a filled banner");
        Theme theme = PrismatrixTheme.restyle();
        Theme.LabelVariation skin = theme.labelVariation("banner");
        assertTrue(skin != null, "restyle must author Label banner");
        assertTrue(
                containsFilledColor(
                        services.draw2d().commands(), skin.fillR, skin.fillG, skin.fillB, skin.fillA),
                "Miss banner must paint the banner fill");
        assertTrue(kernel.activeSeat() == SeatId.B, "miss must end the human turn");
    }

    @Test
    void setupLeaveConfirmNamesPlacementAbandon() {
        MatchKernel kernel = new MatchKernel(MatchRules.classic(), new Random(1));
        PvpPresentation presentation =
                new PvpPresentation(
                        kernel, SeatId.A, SeatId.B, idleAi(), services.d3(), new Random(1));
        presentation.update(services.input(), 360, 640, services.viewport());
        presentation.requestLeaveConfirm();
        chrome.setViewport(360, 640);
        PvpChromeUi.Model model = chromeModel(presentation, false, false, false);
        seedStatusLine(uiKit, model);
        chrome.sync(model);
        services.ui().clear();
        chrome.draw(services.draw2d(), font);

        assertTrue(presentation.leaveConfirmOpen(), "SETUP Leave must open confirm");
        assertEquals(
                "This abandons placement. The opponent board stays hidden.",
                chrome.label(PvpChromeUi.ID_LEAVE_CONFIRM_COPY).text(),
                "SETUP Leave copy must name placement abandon");
        assertTrue(
                chrome.buttonBounds(PvpChromeUi.ID_STAY).width > 0f,
                "Stay must be available on SETUP Leave confirm");
        assertTrue(
                chrome.buttonBounds(PvpChromeUi.ID_CONFIRM_LEAVE).width > 0f,
                "Leave must be available on SETUP Leave confirm");
    }

    @Test
    void liveLeaveConfirmStillAbandonsTheMatch() {
        MatchKernel kernel = playingHumanFirst();
        PvpPresentation presentation =
                new PvpPresentation(
                        kernel, SeatId.A, SeatId.B, idleAi(), services.d3(), new Random(1));
        presentation.update(services.input(), 360, 640, services.viewport());
        presentation.requestLeaveConfirm();
        chrome.setViewport(360, 640);
        PvpChromeUi.Model model = chromeModel(presentation, false, true, true);
        seedStatusLine(uiKit, model);
        chrome.sync(model);
        chrome.draw(services.draw2d(), font);

        assertTrue(presentation.leaveConfirmOpen(), "live Leave must open confirm");
        assertEquals(
                "This abandons the match. The opponent board stays hidden.",
                chrome.label(PvpChromeUi.ID_LEAVE_CONFIRM_COPY).text(),
                "live Leave copy must still abandon the match");
    }

    @Test
    void dockLeaveConfirmLeaveAndResultHubUseGhostChrome() {
        MatchKernel kernel = playingHumanFirst();
        PvpPresentation presentation =
                new PvpPresentation(
                        kernel, SeatId.A, SeatId.B, idleAi(), services.d3(), new Random(1));
        presentation.update(services.input(), 360, 640, services.viewport());
        chrome.setViewport(360, 640);
        PvpChromeUi.Model live = chromeModel(presentation, false, true, true);
        seedStatusLine(uiKit, live);
        chrome.sync(live);
        chrome.draw(services.draw2d(), font);

        assertEquals(
                "ghost",
                chrome.button(PvpChromeUi.ID_LEAVE).variation(),
                "dock Leave must use ghost chrome");

        presentation.requestLeaveConfirm();
        PvpChromeUi.Model confirm = chromeModel(presentation, false, true, true);
        seedStatusLine(uiKit, confirm);
        chrome.sync(confirm);
        chrome.draw(services.draw2d(), font);
        assertEquals(
                "ghost",
                chrome.button(PvpChromeUi.ID_CONFIRM_LEAVE).variation(),
                "confirm Leave must use ghost chrome");

        presentation.stayInMatch();
        fillClassicDeduction(presentation);
        FakeInput input = services.input();
        input.setKeyDown(Key.G, true);
        presentation.update(input, 360, 640, services.viewport());
        PvpChromeUi.Model result = chromeModel(presentation, false, false, false);
        seedStatusLine(uiKit, result);
        chrome.sync(result);
        chrome.draw(services.draw2d(), font);
        assertTrue(result.resultOpen(), "winning Guess must open the result");
        assertEquals(
                "ghost",
                chrome.button(PvpChromeUi.ID_RESULT_HUB).variation(),
                "result Hub must use ghost chrome");
    }

    @Test
    void incomingFireNamesTheSecretBeingProbedAndRequiresContinue() {
        Port entry = Port.of(Port.Side.T, 0, 8);
        Random coin =
                new Random() {
                    @Override
                    public boolean nextBoolean() {
                        return false;
                    }
                };
        MatchKernel kernel = new MatchKernel(MatchRules.classic(), coin);
        assertTrue(kernel.ready(SeatId.A, classicBoard()).accepted());
        assertTrue(kernel.ready(SeatId.B, classicBoard()).accepted());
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
        for (int i = 0; i < 80; i++) {
            if (presentation.uiPhase() != PvpPresentation.UiPhase.AI_TURN
                    && presentation.uiPhase() != PvpPresentation.UiPhase.SETUP) {
                break;
            }
            presentation.update(services.input(), 360, 640, services.viewport());
        }
        assertEquals(
                PvpPresentation.UiPhase.INCOMING_FIRE,
                presentation.uiPhase(),
                "expected Incoming Fire, was " + presentation.uiPhase());

        chrome.setViewport(360, 640);
        PvpChromeUi.Model model = chromeModel(presentation, false, false, false);
        seedStatusLine(uiKit, model);
        chrome.sync(model);
        chrome.draw(services.draw2d(), font);

        assertEquals(PvpChromeUi.LABEL_PHASE_INCOMING, model.phaseLine());
        assertEquals(
                PvpChromeUi.LABEL_INCOMING_PROBE,
                chrome.label(PvpChromeUi.ID_HUD_PROBE).text(),
                "Incoming Fire must name the secret being probed");
        assertTrue(
                chrome.label(PvpChromeUi.ID_HUD_PROBE).visible(),
                "Incoming Fire subtitle must be visible");

        FakeInput input = services.input();
        input.setJustTouched(true);
        input.setPointer(180, 320);
        presentation.update(input, 360, 640, services.viewport());
        assertEquals(
                PvpPresentation.UiPhase.INCOMING_FIRE,
                presentation.uiPhase(),
                "board tap must not dismiss Incoming Fire; Continue is required");

        presentation.continueLinger();
        assertEquals(PvpPresentation.UiPhase.OWN_TURN, presentation.uiPhase());
    }

    @Test
    void topDockStacksHudTallerThanTheRootPanelBand() {
        MatchKernel kernel = playingHumanFirst();
        PvpPresentation presentation =
                new PvpPresentation(
                        kernel,
                        SeatId.A,
                        SeatId.B,
                        idleAi(),
                        services.d3(),
                        new Random(1),
                        HistoryMode.FULL);
        presentation.update(services.input(), 360, 640, services.viewport());
        assertTrue(presentation.fireAsHuman(Port.of(Port.Side.T, 0, 8)).accepted());
        presentation.continueLinger();
        for (int i = 0; i < 80; i++) {
            if (presentation.uiPhase() == PvpPresentation.UiPhase.OWN_TURN) {
                break;
            }
            if (presentation.uiPhase() == PvpPresentation.UiPhase.INCOMING_FIRE
                    || presentation.uiPhase() == PvpPresentation.UiPhase.FIRE_RESULT) {
                presentation.continueLinger();
            }
            presentation.update(services.input(), 360, 640, services.viewport());
        }
        assertTrue(
                presentation.uiPhase() == PvpPresentation.UiPhase.OWN_TURN,
                "expected own turn after one shot, was " + presentation.uiPhase());
        assertTrue(
                !presentation.chromeModel().historyLines().isEmpty(),
                "Full history must show the own shot");

        chrome.setViewport(360, 640);
        PvpChromeUi.Model model = chromeModel(presentation, false, true, true);
        seedStatusLine(uiKit, model);
        chrome.sync(model);
        chrome.draw(services.draw2d(), font);

        UiBounds top = chrome.dockBounds(PvpChromeUi.ID_TOP);
        assertTrue(
                top.height > 40f,
                "TOP dock must stack HUD taller than the 40px Panel band, height=" + top.height);
        FakeUiKit.Command status = lastLayout(uiKit.commands(), PvpChromeUi.ID_HUD_STATUS);
        FakeUiKit.Command linger = lastLayout(uiKit.commands(), PvpChromeUi.ID_HUD_LINGER);
        FakeUiKit.Command history = lastLayout(uiKit.commands(), PvpChromeUi.ID_HISTORY);
        assertNotNull(status, "status layout missing");
        boolean lingerShown = linger != null && linger.height > 0f;
        boolean historyShown = history != null && history.height > 0f;
        assertTrue(lingerShown || historyShown, "linger or history must be laid out");
        if (lingerShown) {
            assertTrue(
                    status.y != linger.y,
                    "status and linger must not share Y: status="
                            + status.y
                            + " linger="
                            + linger.y);
        }
        if (historyShown) {
            assertTrue(
                    status.y != history.y,
                    "status and history must not share Y: status="
                            + status.y
                            + " history="
                            + history.y);
        }
    }

    @Test
    void fireAndLeaveMeetMinHitHeightOnPhoneLogicalSize() {
        chrome.setViewport(360, 640);
        PvpChromeUi.Model model =
                model(PvpPresentation.UiPhase.OWN_TURN, false, true, true, true);
        seedStatusLine(uiKit, model);
        chrome.sync(model);
        chrome.draw(services.draw2d(), font);

        UiBounds fire = chrome.buttonBounds(PvpChromeUi.ID_FIRE);
        UiBounds leave = chrome.buttonBounds(PvpChromeUi.ID_LEAVE);
        assertTrue(
                fire.height >= PlayMetrics.MIN_HIT - 0.01f,
                "Fire min-hit height 48, height=" + fire.height);
        assertTrue(
                leave.height >= PlayMetrics.MIN_HIT - 0.01f,
                "Leave min-hit height 48, height=" + leave.height);
    }

    @Test
    void continueMeetsMinHitHeightOnPhoneLogicalSize() {
        MatchKernel kernel = playingHumanFirst();
        PvpPresentation presentation =
                new PvpPresentation(
                        kernel, SeatId.A, SeatId.B, idleAi(), services.d3(), new Random(1));
        presentation.update(services.input(), 360, 640, services.viewport());
        presentation.practicePort(Port.of(Port.Side.T, 0, 8));
        presentation.fireAsHuman(Port.of(Port.Side.T, 0, 8));
        chrome.setViewport(360, 640);
        PvpChromeUi.Model fireModel = chromeModel(presentation, false, false, false);
        seedStatusLine(uiKit, fireModel);
        chrome.sync(fireModel);
        chrome.draw(services.draw2d(), font);

        UiBounds cont = chrome.buttonBounds(PvpChromeUi.ID_CONTINUE);
        assertTrue(
                cont.height >= PlayMetrics.MIN_HIT - 0.01f,
                "Continue min-hit height 48, height=" + cont.height);
    }

    @Test
    void continueButtonShowsOnFireResult() {
        MatchKernel kernel = playingHumanFirst();
        PvpPresentation presentation =
                new PvpPresentation(
                        kernel, SeatId.A, SeatId.B, idleAi(), services.d3(), new Random(1));
        presentation.update(services.input(), 800, 600, services.viewport());
        presentation.practicePort(Port.of(Port.Side.T, 0, 8));
        presentation.fireAsHuman(Port.of(Port.Side.T, 0, 8));
        PvpChromeUi.Model fireModel = chromeModel(presentation, false, false, false);
        seedStatusLine(uiKit, fireModel);
        chrome.sync(fireModel);
        presentation.attachChrome(chrome);

        tapLeafAndPoll(presentation, PvpChromeUi.ID_CONTINUE);
        assertTrue(
                containsActivatedHit(uiKit.commands(), PvpChromeUi.ID_CONTINUE),
                "HIT pvp-continue activated");
        assertTrue(
                presentation.uiPhase() != PvpPresentation.UiPhase.FIRE_RESULT,
                "Continue must dismiss Fire linger");
    }

    @Test
    void rybPlacementTrayShowsLettersAndTintedIcons() {
        chrome.setViewport(360, 640);
        PvpChromeUi.Model model =
                model(PvpPresentation.UiPhase.SETUP, true, false, false, true);
        seedStatusLine(uiKit, model);
        chrome.sync(model);
        chrome.draw(services.draw2d(), font);

        assertEquals("pvp-tray-orb-1", PvpChromeUi.ID_TRAY_ORB_1);
        assertEquals("pvp-tray-orb-2", PvpChromeUi.ID_TRAY_ORB_2);
        assertEquals("pvp-tray-orb-3", PvpChromeUi.ID_TRAY_ORB_3);
        assertEquals("pvp-tray-forward", PvpChromeUi.ID_TRAY_FORWARD);
        assertEquals("pvp-tray-back", PvpChromeUi.ID_TRAY_BACK);
        chrome.buttonBounds(PvpChromeUi.ID_TRAY_ORB_1);
        chrome.buttonBounds(PvpChromeUi.ID_TRAY_ORB_2);
        chrome.buttonBounds(PvpChromeUi.ID_TRAY_ORB_3);
        chrome.buttonBounds(PvpChromeUi.ID_TRAY_FORWARD);
        chrome.buttonBounds(PvpChromeUi.ID_TRAY_BACK);

        assertTrue(containsDrawn(services.ui(), "R"), "RYB tray must show letter R");
        assertTrue(containsDrawn(services.ui(), "Y"), "RYB tray must show letter Y");
        assertTrue(containsDrawn(services.ui(), "B"), "RYB tray must show letter B");
        assertTrue(containsDrawn(services.ui(), "/"), "RYB tray must show forward mirror letter /");
        assertTrue(containsDrawn(services.ui(), "\\"), "RYB tray must show back mirror letter \\");

        OrbColorPalette palette = OrbColorPalette.defaultPalette();
        assertTrue(
                containsTintedTexture(
                        services.draw2d().commands(),
                        PrismatrixTheme.ALBEDO_ORB,
                        palette.channelRgba(0)),
                "orb-1 icon must blit tex/orb.png tinted red");
        assertTrue(
                containsTintedTexture(
                        services.draw2d().commands(),
                        PrismatrixTheme.ALBEDO_ORB,
                        palette.channelRgba(1)),
                "orb-2 icon must blit tex/orb.png tinted yellow");
        assertTrue(
                containsTintedTexture(
                        services.draw2d().commands(),
                        PrismatrixTheme.ALBEDO_ORB,
                        palette.channelRgba(2)),
                "orb-3 icon must blit tex/orb.png tinted blue");
        float[] mirrorTint = new float[] {0.353f, 0.820f, 0.541f, 1f};
        assertTrue(
                containsTintedTexture(
                        services.draw2d().commands(), PrismatrixTheme.ALBEDO_MIRROR, mirrorTint),
                "forward mirror icon must blit tex/mirror.png tinted #5ad18a");
        assertEquals(
                2,
                countTintedTexture(
                        services.draw2d().commands(), PrismatrixTheme.ALBEDO_MIRROR, mirrorTint),
                "both mirror slots must blit tex/mirror.png tinted #5ad18a");
    }

    @Test
    void rgbPlacementTrayShowsLettersRgb() {
        chrome.setViewport(360, 640);
        PvpChromeUi.Model model =
                model(
                        PvpPresentation.UiPhase.SETUP,
                        true,
                        false,
                        false,
                        true,
                        OrbColorPalette.redGreenBlue());
        seedStatusLine(uiKit, model);
        chrome.sync(model);
        chrome.draw(services.draw2d(), font);

        chrome.buttonBounds(PvpChromeUi.ID_TRAY_ORB_1);
        chrome.buttonBounds(PvpChromeUi.ID_TRAY_ORB_2);
        chrome.buttonBounds(PvpChromeUi.ID_TRAY_ORB_3);
        assertTrue(containsDrawn(services.ui(), "R"), "RGB tray must show letter R");
        assertTrue(containsDrawn(services.ui(), "G"), "RGB tray must show letter G");
        assertTrue(containsDrawn(services.ui(), "B"), "RGB tray must show letter B");
        assertFalse(containsDrawn(services.ui(), "Y"), "RGB tray must not keep RYB letter Y");
    }

    @Test
    void traySlotsHaveAccessiblePieceNames() {
        PvpChromeUi.ChromeLeaves ryb = buildTrayLeaves(OrbColorPalette.redYellowBlue());
        assertEquals("Red orb", ryb.trayOrb1.accessibleName());
        assertEquals("Yellow orb", ryb.trayOrb2.accessibleName());
        assertEquals("Blue orb", ryb.trayOrb3.accessibleName());
        assertEquals("Forward mirror", ryb.trayForward.accessibleName());
        assertEquals("Back mirror", ryb.trayBack.accessibleName());

        uiKit.clear();
        PvpChromeUi.ChromeLeaves rgb = buildTrayLeaves(OrbColorPalette.redGreenBlue());
        assertEquals("Red orb", rgb.trayOrb1.accessibleName());
        assertEquals("Green orb", rgb.trayOrb2.accessibleName());
        assertEquals("Blue orb", rgb.trayOrb3.accessibleName());
        assertEquals("Forward mirror", rgb.trayForward.accessibleName());
        assertEquals("Back mirror", rgb.trayBack.accessibleName());
    }

    @Test
    void traySlotsKeepFortyEightLogicalPixelHit() {
        chrome.setViewport(360, 640);
        PvpChromeUi.Model model =
                model(PvpPresentation.UiPhase.SETUP, true, false, false, true);
        seedStatusLine(uiKit, model);
        chrome.sync(model);
        chrome.draw(services.draw2d(), font);

        assertMinHit(chrome.buttonBounds(PvpChromeUi.ID_TRAY_ORB_1), "orb-1");
        assertMinHit(chrome.buttonBounds(PvpChromeUi.ID_TRAY_ORB_2), "orb-2");
        assertMinHit(chrome.buttonBounds(PvpChromeUi.ID_TRAY_ORB_3), "orb-3");
        assertMinHit(chrome.buttonBounds(PvpChromeUi.ID_TRAY_FORWARD), "forward");
        assertMinHit(chrome.buttonBounds(PvpChromeUi.ID_TRAY_BACK), "back");
    }

    @Test
    void setupTraySlotsSitFullyInside360WideOverlay() {
        chrome.setViewport(360, 640);
        PvpChromeUi.Model model =
                model(PvpPresentation.UiPhase.SETUP, true, false, false, true);
        seedStatusLine(uiKit, model);
        chrome.sync(model);
        chrome.draw(services.draw2d(), font);

        assertTraySlotInsideOverlay(chrome.buttonBounds(PvpChromeUi.ID_TRAY_ORB_1), "orb-1");
        assertTraySlotInsideOverlay(chrome.buttonBounds(PvpChromeUi.ID_TRAY_ORB_2), "orb-2");
        assertTraySlotInsideOverlay(chrome.buttonBounds(PvpChromeUi.ID_TRAY_ORB_3), "orb-3");
        assertTraySlotInsideOverlay(chrome.buttonBounds(PvpChromeUi.ID_TRAY_FORWARD), "forward");
        assertTraySlotInsideOverlay(chrome.buttonBounds(PvpChromeUi.ID_TRAY_BACK), "back");
    }

    @Test
    void tappingYellowOrbPaintsSelectedChromeOnYOnly() {
        MatchKernel kernel = new MatchKernel(MatchRules.classic(), new Random(3));
        PvpPresentation presentation =
                new PvpPresentation(
                        kernel, SeatId.A, SeatId.B, idleAi(), services.d3(), new Random(3));
        chrome.setViewport(360, 640);
        PvpChromeUi.Model setup = chromeModel(presentation, false, false, false);
        seedStatusLine(uiKit, setup);
        chrome.sync(setup);
        presentation.attachChrome(chrome);
        chrome.draw(services.draw2d(), font);

        tapLeafAndPoll(presentation, PvpChromeUi.ID_TRAY_ORB_2);
        PvpChromeUi.Model after = presentation.chromeModel();
        seedStatusLine(uiKit, after);
        chrome.sync(after);
        services.draw2d().clear();
        services.ui().clear();
        chrome.draw(services.draw2d(), font);

        assertTrue(
                chrome.button(PvpChromeUi.ID_TRAY_ORB_2).selected(),
                "tapped Y must paint selected chrome");
        assertFalse(chrome.button(PvpChromeUi.ID_TRAY_ORB_1).selected(), "R stays unselected");
        assertFalse(chrome.button(PvpChromeUi.ID_TRAY_ORB_3).selected(), "B stays unselected");
        assertFalse(chrome.button(PvpChromeUi.ID_TRAY_FORWARD).selected(), "/ stays unselected");
        assertFalse(chrome.button(PvpChromeUi.ID_TRAY_BACK).selected(), "\\ stays unselected");

        io.github.worldsmiths.core.ui.Theme theme = PrismatrixTheme.restyle();
        assertTrue(
                containsFilledColor(
                        services.draw2d().commands(),
                        theme.selectedR,
                        theme.selectedG,
                        theme.selectedB,
                        theme.selectedA),
                "selected tray slot must paint Theme selected chrome");
        assertFalse(
                containsFilledColor(
                        services.draw2d().commands(),
                        theme.focusR,
                        theme.focusG,
                        theme.focusB,
                        theme.focusA),
                "selected chrome must stay distinct from the focus ring fill");
    }

    @Test
    void fullHistoryRowsComposePathLetterAndCircleMark() {
        MatchKernel kernel = playingHumanFirst();
        PvpPresentation presentation =
                new PvpPresentation(
                        kernel,
                        SeatId.A,
                        SeatId.B,
                        idleAi(),
                        services.d3(),
                        new Random(1),
                        HistoryMode.FULL);
        presentation.update(services.input(), 360, 640, services.viewport());
        playHumanFireAndReturn(presentation, Port.of(Port.Side.T, 0, 8));
        playHumanFireAndReturn(presentation, Port.of(Port.Side.T, 1, 8));

        chrome.setViewport(360, 640);
        PvpChromeUi.Model model = chromeModel(presentation, false, true, true);
        seedStatusLine(uiKit, model);
        chrome.sync(model);
        chrome.draw(services.draw2d(), font);

        ObservedShot shot0 = kernel.seat(SeatId.A).fireLog().get(0);
        ObservedShot shot1 = kernel.seat(SeatId.A).fireLog().get(1);
        String path0 = historyPath(shot0);
        String path1 = historyPath(shot1);
        String letter0 = historyLetter(presentation.colorPalette(), shot0);
        String letter1 = historyLetter(presentation.colorPalette(), shot1);

        assertTrue(
                contains(uiKit.commands(), FakeUiKit.Command.Kind.CREATE, "pvp-history-path-0"),
                "history row must keep a path Label");
        assertTrue(
                contains(uiKit.commands(), FakeUiKit.Command.Kind.CREATE, "pvp-history-letter-0"),
                "history row must keep a letter Label");
        assertTrue(
                contains(uiKit.commands(), FakeUiKit.Command.Kind.CREATE, "pvp-history-mark-0"),
                "history row must keep a CIRCLE ColorRect mark");
        assertTrue(
                contains(uiKit.commands(), FakeUiKit.Command.Kind.CREATE, "pvp-history-path-1"),
                "second own shot must keep a path Label");
        assertEquals(path0, chrome.historyRow(0).path.text(), "own shot path");
        assertEquals(path1, chrome.historyRow(1).path.text(), "own shot path");
        assertEquals(letter0, chrome.historyRow(0).letter.text(), "own shot letter");
        assertEquals(letter1, chrome.historyRow(1).letter.text(), "own shot letter");
        assertTrue(chrome.historyRow(0).mark.visible(), "own shot must show the color mark");
        assertTrue(chrome.historyRow(1).mark.visible(), "own shot must show the color mark");
        assertTrue(containsDrawn(services.ui(), path0), "own shot path missing: " + path0);
        assertTrue(containsDrawn(services.ui(), path1), "own shot path missing: " + path1);
        assertTrue(containsDrawn(services.ui(), letter0), "own shot letter missing: " + letter0);
        assertTrue(containsDrawn(services.ui(), letter1), "own shot letter missing: " + letter1);
        assertTrue(
                contains(uiKit.commands(), FakeUiKit.Command.Kind.DRAW_COLOR_RECT, "pvp-history-mark-0"),
                "own shot must paint a ColorRect mark");
        FakeUiKit.Command markLayout = lastLayout(uiKit.commands(), "pvp-history-mark-0");
        assertNotNull(markLayout, "history color mark must be laid out");
        assertEquals(markLayout.width, markLayout.height, 0.01f, "CIRCLE mark needs equal width and height");

        FakeUiKit.Command row0 = lastLayout(uiKit.commands(), "pvp-history-row-0");
        assertNotNull(row0, "history row 0 must be laid out");
        assertTrue(row0.x >= 0f, "history row must stay inside the overlay, x=" + row0.x);
        assertTrue(
                row0.x + row0.width <= 360f + 0.5f,
                "history row must stay inside the 360-wide overlay, right="
                        + (row0.x + row0.width));

        assertTrue(
                kernel.seat(SeatId.B).fireLog().size() >= 1,
                "opponent should have Fired so the HUD filter is meaningful");
        assertTrue(
                !containsDrawn(services.ui(), historyPath(kernel.seat(SeatId.B).fireLog().get(0))),
                "opponent log must stay hidden");
        assertEquals(2, kernel.seat(SeatId.A).fireLog().size());
        assertFalse(chrome.historyRow(2).box.visible(), "Full history must list own shots only");
        assertTrue(
                !historyPath(kernel.seat(SeatId.B).fireLog().get(0))
                        .equals(chrome.historyRow(0).path.text()),
                "opponent log must stay hidden");
    }

    @Test
    void historyColorMarkSitsFullyInsideHistoryViewportOnPhone() {
        MatchKernel kernel = playingHumanFirst();
        PvpPresentation presentation =
                new PvpPresentation(
                        kernel,
                        SeatId.A,
                        SeatId.B,
                        idleAi(),
                        services.d3(),
                        new Random(1),
                        HistoryMode.FULL);
        presentation.update(services.input(), 360, 640, services.viewport());
        playHumanFireAndReturn(presentation, Port.of(Port.Side.T, 0, 8));

        chrome.setViewport(360, 640);
        PvpChromeUi.Model model = chromeModel(presentation, false, true, true);
        seedStatusLine(uiKit, model);
        chrome.sync(model);
        chrome.draw(services.draw2d(), font);

        UiBounds history = chrome.historyBounds();
        assertNotNull(history, "Full history Scroll must be laid out");
        UiBounds mark = chrome.historyRow(0).mark.bounds();
        assertNotNull(mark, "history color mark must be laid out");
        assertTrue(chrome.historyRow(0).mark.visible(), "own shot must show the color mark");
        float inset = 1f;
        assertTrue(
                mark.x >= history.x + inset,
                "history mark must sit fully inside the history viewport, markX="
                        + mark.x
                        + " historyX="
                        + history.x);
        assertTrue(
                mark.y >= history.y + inset,
                "circular mark is clipped at the history viewport top, markY="
                        + mark.y
                        + " historyY="
                        + history.y);
        assertTrue(
                mark.x + mark.width <= history.x + history.width - inset,
                "circular mark is clipped at the history viewport top-right, markRight="
                        + (mark.x + mark.width)
                        + " historyRight="
                        + (history.x + history.width));
        assertTrue(
                mark.y + mark.height <= history.y + history.height - inset,
                "history mark bottom must sit inside the history viewport, markBottom="
                        + (mark.y + mark.height)
                        + " historyBottom="
                        + (history.y + history.height));
        assertEquals(
                PvpChromeUi.HISTORY_MARK_SIZE,
                mark.width,
                0.01f,
                "CIRCLE mark width must stay HISTORY_MARK_SIZE");
        assertEquals(
                PvpChromeUi.HISTORY_MARK_SIZE,
                mark.height,
                0.01f,
                "CIRCLE mark height must stay HISTORY_MARK_SIZE");
    }

    @Test
    void absorbHistoryRowHidesTheMarkOrShowsADash() {
        PvpChromeUi.Model model =
                new PvpChromeUi.Model(
                        PvpPresentation.UiPhase.OWN_TURN,
                        null,
                        null,
                        java.util.Collections.singletonList(
                                new ObservedShot(Port.of(Port.Side.T, 1, 8), null, 0)),
                        null,
                        null,
                        false,
                        false,
                        true,
                        true,
                        true,
                        OrbColorPalette.defaultPalette());
        chrome.setViewport(360, 640);
        seedStatusLine(uiKit, model);
        chrome.sync(model);
        chrome.draw(services.draw2d(), font);

        PvpChromeUi.HistoryRow row = chrome.historyRow(0);
        assertEquals("T1 → ABSORB", row.path.text());
        assertTrue(
                "—".equals(row.letter.text()) || !row.mark.visible(),
                "absorb row must hide the mark or show a dash, letter="
                        + row.letter.text()
                        + " markVisible="
                        + row.mark.visible());
        assertFalse(row.mark.visible(), "absorb row must hide the color mark");
        assertEquals("—", row.letter.text(), "absorb row must show a dash");
    }

    @Test
    void sourceWhiteHistoryLetterIsW() {
        PvpChromeUi.Model model =
                new PvpChromeUi.Model(
                        PvpPresentation.UiPhase.OWN_TURN,
                        null,
                        null,
                        java.util.Collections.singletonList(
                                new ObservedShot(
                                        Port.of(Port.Side.T, 0, 8),
                                        Port.of(Port.Side.B, 0, 8),
                                        0)),
                        null,
                        null,
                        false,
                        false,
                        true,
                        true,
                        true,
                        OrbColorPalette.defaultPalette());
        chrome.setViewport(360, 640);
        seedStatusLine(uiKit, model);
        chrome.sync(model);
        chrome.draw(services.draw2d(), font);

        assertEquals("W", chrome.historyRow(0).letter.text(), "source white letter must be W");
        assertTrue(chrome.historyRow(0).mark.visible(), "source white must keep the color mark");
    }

    @Test
    void historyRowsUpdateInPlaceWithoutRebuilding() {
        MatchKernel kernel = playingHumanFirst();
        PvpPresentation presentation =
                new PvpPresentation(
                        kernel,
                        SeatId.A,
                        SeatId.B,
                        idleAi(),
                        services.d3(),
                        new Random(1),
                        HistoryMode.FULL);
        presentation.update(services.input(), 360, 640, services.viewport());
        playHumanFireAndReturn(presentation, Port.of(Port.Side.T, 0, 8));

        chrome.setViewport(360, 640);
        PvpChromeUi.Model first = chromeModel(presentation, false, true, true);
        seedStatusLine(uiKit, first);
        chrome.sync(first);
        chrome.draw(services.draw2d(), font);
        String firstPath = chrome.historyRow(0).path.text();
        assertTrue(chrome.historyRow(0).box.visible());

        playHumanFireAndReturn(presentation, Port.of(Port.Side.T, 1, 8));
        PvpChromeUi.Model second = chromeModel(presentation, false, true, true);
        seedStatusLine(uiKit, second);
        uiKit.clearCommands();
        chrome.sync(second);
        chrome.draw(services.draw2d(), font);

        assertFalse(
                contains(uiKit.commands(), FakeUiKit.Command.Kind.CREATE, "pvp-history-path-0"),
                "history rows must update in place");
        assertFalse(
                contains(uiKit.commands(), FakeUiKit.Command.Kind.DISPOSE, "pvp-history-row-0"),
                "a later shot must not rebuild the retained history tree");
        assertEquals(firstPath, chrome.historyRow(0).path.text());
        assertTrue(chrome.historyRow(1).box.visible(), "second own shot must appear on the retained row");
        assertEquals(PvpChromeUi.HISTORY_ROW_CAP, 64);
    }

    @Test
    void last3HistoryKeepsThreeComposedRows() {
        MatchKernel kernel = playingHumanFirst();
        PvpPresentation presentation =
                new PvpPresentation(
                        kernel,
                        SeatId.A,
                        SeatId.B,
                        idleAi(),
                        services.d3(),
                        new Random(1),
                        HistoryMode.LAST_3);
        presentation.update(services.input(), 360, 640, services.viewport());
        playHumanFireAndReturn(presentation, Port.of(Port.Side.T, 0, 8));
        playHumanFireAndReturn(presentation, Port.of(Port.Side.T, 1, 8));
        playHumanFireAndReturn(presentation, Port.of(Port.Side.T, 2, 8));
        playHumanFireAndReturn(presentation, Port.of(Port.Side.T, 3, 8));

        chrome.setViewport(360, 640);
        PvpChromeUi.Model model = chromeModel(presentation, false, true, true);
        seedStatusLine(uiKit, model);
        chrome.sync(model);
        chrome.draw(services.draw2d(), font);

        assertTrue(chrome.historyRow(0).box.visible(), "Last 3 must keep the oldest retained row");
        assertTrue(chrome.historyRow(1).box.visible(), "Last 3 must keep three rows");
        assertTrue(chrome.historyRow(2).box.visible(), "Last 3 must keep three rows");
        assertFalse(chrome.historyRow(3).box.visible(), "Last 3 must drop older composed rows");
        assertTrue(chrome.historyRow(0).path.text().contains("T1"), chrome.historyRow(0).path.text());
        assertTrue(chrome.historyRow(2).path.text().contains("T3"), chrome.historyRow(2).path.text());
        assertTrue(chrome.historyRow(0).mark.visible(), "Last 3 row must keep the color mark");
        assertEquals(4, kernel.seat(SeatId.A).fireLog().size());
    }

    @Test
    void last3HistoryRowsSitFullyInsideHistoryViewportOnPhone() {
        MatchKernel kernel = playingHumanFirst();
        PvpPresentation presentation =
                new PvpPresentation(
                        kernel,
                        SeatId.A,
                        SeatId.B,
                        idleAi(),
                        services.d3(),
                        new Random(1),
                        HistoryMode.LAST_3);
        presentation.update(services.input(), 360, 640, services.viewport());
        playHumanFireAndReturn(presentation, Port.of(Port.Side.T, 0, 8));
        playHumanFireAndReturn(presentation, Port.of(Port.Side.T, 1, 8));
        playHumanFireAndReturn(presentation, Port.of(Port.Side.T, 2, 8));
        playHumanFireAndReturn(presentation, Port.of(Port.Side.T, 3, 8));

        chrome.setViewport(360, 640);
        PvpChromeUi.Model model = chromeModel(presentation, false, true, true);
        seedStatusLine(uiKit, model);
        chrome.sync(model);
        chrome.draw(services.draw2d(), font);

        UiBounds history = chrome.historyBounds();
        assertNotNull(history, "Last 3 history Scroll must be laid out");
        assertTrue(chrome.historyRow(0).path.text().contains("T1"), chrome.historyRow(0).path.text());
        assertTrue(chrome.historyRow(2).path.text().contains("T3"), chrome.historyRow(2).path.text());
        assertFalse(chrome.historyRow(3).box.visible(), "Last 3 must drop older composed rows");

        int visibleMarks = 0;
        for (int i = 0; i < 3; i++) {
            PvpChromeUi.HistoryRow row = chrome.historyRow(i);
            assertTrue(row.box.visible(), "Last 3 must keep row " + i);
            UiBounds box = row.box.bounds();
            assertNotNull(box, "Last 3 row " + i + " must be laid out");
            assertFullyInsideHistory(box, history, "Last 3 row " + i + " box");
            if (row.mark.visible()) {
                UiBounds mark = row.mark.bounds();
                assertNotNull(mark, "Last 3 row " + i + " mark must be laid out");
                assertFullyInsideHistory(mark, history, "Last 3 row " + i + " mark");
                visibleMarks++;
            }
        }
        assertTrue(visibleMarks > 0, "Last 3 must show at least one color mark on-screen");
    }

    @Test
    void last3HistoryRowsAndMarksSitFullyInsideTopDockOnPhone() {
        MatchKernel kernel = playingHumanFirst();
        PvpPresentation presentation =
                new PvpPresentation(
                        kernel,
                        SeatId.A,
                        SeatId.B,
                        idleAi(),
                        services.d3(),
                        new Random(1),
                        HistoryMode.LAST_3);
        presentation.update(services.input(), 360, 640, services.viewport());
        playHumanFireAndReturn(presentation, Port.of(Port.Side.T, 0, 8));
        playHumanFireAndReturn(presentation, Port.of(Port.Side.T, 1, 8));
        assertTrue(presentation.fireAsHuman(Port.of(Port.Side.T, 2, 8)).accepted());
        assertEquals(
                PvpPresentation.UiPhase.FIRE_RESULT,
                presentation.uiPhase(),
                "headed Last 3 clip was observed on Your Fire");

        PvpChromeUi.Model model = chromeModel(presentation, false, false, false);
        seedStatusLine(uiKit, model);

        // Logical 360x640 stays at uiScale 1, where C31's 84px viewport already fits Fake rows.
        // Headed QA ran a maximized overlay, so width/360 raises uiScale and Last 3 clips.
        assertLast3RowsAndMarksInsideTop(model, 360, 640);
        assertLast3RowsAndMarksInsideTop(model, 1080, 1920);
        assertEquals(3, kernel.seat(SeatId.A).fireLog().size());
    }

    private void assertLast3RowsAndMarksInsideTop(
            PvpChromeUi.Model model, int overlayW, int overlayH) {
        chrome.setViewport(overlayW, overlayH);
        chrome.sync(model);
        chrome.draw(services.draw2d(), font);

        assertEquals("Your Fire", model.phaseLine(), "status must match live Your Fire");
        assertTrue(
                model.starterLine().equals("You start") || model.starterLine().equals("Opponent starts"),
                "starter must be visible in live play, starter=" + model.starterLine());
        assertTrue(
                containsDrawn(services.ui(), model.phaseLine()),
                "status must paint: " + model.phaseLine());
        assertTrue(
                containsDrawn(services.ui(), model.starterLine()),
                "starter must paint: " + model.starterLine());
        assertTrue(
                model.practicePort != null
                        && containsDrawn(services.ui(), PvpChromeUi.PRACTICE_LABEL),
                "Practice pill was visible on headed Last 3 Fire");
        assertTrue(
                !model.lingerLine().isEmpty() && containsDrawn(services.ui(), model.lingerLine()),
                "linger line was visible on headed Last 3 Fire: " + model.lingerLine());

        UiBounds top = chrome.dockBounds(PvpChromeUi.ID_TOP);
        UiBounds history = chrome.historyBounds();
        assertNotNull(top, "TOP dock must be laid out");
        assertNotNull(history, "Last 3 history Scroll must be laid out");
        assertTrue(chrome.historyRow(0).box.visible(), "Last 3 must keep three composed rows");
        assertTrue(chrome.historyRow(1).box.visible(), "Last 3 must keep three composed rows");
        assertTrue(chrome.historyRow(2).box.visible(), "Last 3 must keep three composed rows");
        assertFalse(chrome.historyRow(3).box.visible(), "Last 3 must drop older composed rows");
        assertFullyInsideTop(history, top, overlayW + "x" + overlayH + " Last 3 history Scroll");

        int visibleMarks = 0;
        for (int i = 0; i < 3; i++) {
            PvpChromeUi.HistoryRow row = chrome.historyRow(i);
            UiBounds box = row.box.bounds();
            UiBounds path = row.path.bounds();
            UiBounds letter = row.letter.bounds();
            assertNotNull(box, "Last 3 row " + i + " must be laid out");
            assertNotNull(path, "Last 3 row " + i + " path must be laid out");
            assertNotNull(letter, "Last 3 row " + i + " letter must be laid out");
            assertFullyInsideTop(box, top, overlayW + "x" + overlayH + " Last 3 row " + i + " box");
            assertFullyInsideTop(path, top, overlayW + "x" + overlayH + " Last 3 row " + i + " path");
            assertFullyInsideTop(
                    letter, top, overlayW + "x" + overlayH + " Last 3 row " + i + " letter");
            assertFullyInsideOverlay(
                    box, overlayW, overlayH, overlayW + "x" + overlayH + " Last 3 row " + i + " box");
            assertTrue(row.mark.visible(), "Last 3 row " + i + " must keep the CIRCLE mark");
            UiBounds mark = row.mark.bounds();
            assertNotNull(mark, "Last 3 row " + i + " mark must be laid out");
            assertFullyInsideTop(mark, top, overlayW + "x" + overlayH + " Last 3 row " + i + " mark");
            assertFullyInsideOverlay(
                    mark,
                    overlayW,
                    overlayH,
                    overlayW + "x" + overlayH + " Last 3 row " + i + " mark");
            visibleMarks++;
        }
        assertEquals(3, visibleMarks, "Last 3 must keep three CIRCLE marks fully on-screen");
    }

    @Test
    void blindHistoryHidesComposedRowsWhileLingerStillShowsTheShot() {
        MatchKernel kernel = playingHumanFirst();
        PvpPresentation presentation =
                new PvpPresentation(
                        kernel,
                        SeatId.A,
                        SeatId.B,
                        idleAi(),
                        services.d3(),
                        new Random(1),
                        HistoryMode.BLIND);
        presentation.update(services.input(), 360, 640, services.viewport());
        Port entry = Port.of(Port.Side.T, 0, 8);
        assertTrue(presentation.fireAsHuman(entry).accepted());

        chrome.setViewport(360, 640);
        PvpChromeUi.Model model = chromeModel(presentation, false, false, false);
        seedStatusLine(uiKit, model);
        chrome.sync(model);
        chrome.draw(services.draw2d(), font);

        assertFalse(chrome.historyRow(0).box.visible(), "Blind must hide the persistent log");
        FakeUiKit.Command history = lastLayout(uiKit.commands(), PvpChromeUi.ID_HISTORY);
        assertTrue(
                history == null || history.height <= 0f,
                "Blind must hide the history Scroll");
        String linger = presentation.chromeModel().lingerLine();
        assertTrue(linger.contains(entry.toString()), "Blind linger missing entry: " + linger);
        FireObservation hud = presentation.lastFirerHud();
        String exitLabel = hud.exitPort() == null ? "ABSORB" : hud.exitPort().toString();
        assertTrue(linger.contains(exitLabel), "Blind linger missing exit: " + linger);
        assertTrue(
                linger.contains(presentation.colorPalette().label(hud.colorMask())),
                "Blind linger missing color: " + linger);
        assertTrue(containsDrawn(services.ui(), linger), "Blind linger must still paint: " + linger);
    }

    @Test
    void historyOrDockTapDoesNotPickABoardCellOrPort() {
        MatchKernel kernel = playingHumanFirst();
        PvpPresentation presentation =
                new PvpPresentation(
                        kernel,
                        SeatId.A,
                        SeatId.B,
                        idleAi(),
                        services.d3(),
                        new Random(1),
                        HistoryMode.FULL);
        services.graphics().setSize(360, 640);
        services.viewport().onWindowResize(360, 640);
        presentation.update(services.input(), 360, 640, services.viewport());
        playHumanFireAndReturn(presentation, Port.of(Port.Side.T, 0, 8));
        presentation.clearPractice();
        fillClassicDeduction(presentation);

        chrome.setViewport(360, 640);
        PvpChromeUi.Model model = chromeModel(presentation, false, true, true);
        seedStatusLine(uiKit, model);
        chrome.sync(model);
        presentation.attachChrome(chrome);
        chrome.draw(services.draw2d(), font);

        services.d3()
                .seedPickRay(
                        new io.github.worldsmiths.core.d3.Ray(
                                new io.github.worldsmiths.core.d3.Vec3(
                                        io.github.worldsmiths.prismatrix.puzzle.BoardPlane.cellCenterX(0),
                                        10f,
                                        io.github.worldsmiths.prismatrix.puzzle.BoardPlane.portEdgeZ(
                                                Port.of(Port.Side.T, 0, 8), 8)
                                                - 0.4f),
                                new io.github.worldsmiths.core.d3.Vec3(0f, -1f, 0f)));

        int mirrorsBefore = presentation.deductionBoard().remainingMirrors();
        assertTrue(
                presentation.selectedPort() == null,
                "start with no selected port, got " + presentation.selectedPort());

        UiBounds history = chrome.historyBounds();
        assertNotNull(history, "Full history Scroll must be laid out");
        tapPointAndPoll(presentation, history.centerX(), history.centerY());
        assertTrue(
                presentation.selectedPort() == null,
                "history tap must not select a port, got " + presentation.selectedPort());
        assertEquals(
                mirrorsBefore,
                presentation.deductionBoard().remainingMirrors(),
                "history tap must not pick a board cell");

        UiBounds mark = chrome.historyRow(0).mark.bounds();
        assertNotNull(mark, "color mark must be laid out");
        tapPointAndPoll(presentation, mark.centerX(), mark.centerY());
        assertTrue(
                presentation.selectedPort() == null,
                "color mark tap must count as chrome, got " + presentation.selectedPort());
        assertEquals(
                mirrorsBefore,
                presentation.deductionBoard().remainingMirrors(),
                "color mark tap must not pick a board cell");
        assertFalse(
                containsActivatedHit(uiKit.commands(), chrome.historyRow(0).mark.id()),
                "ColorRect hits are non-activating");

        UiBounds top = chrome.dockBounds(PvpChromeUi.ID_TOP);
        tapPointAndPoll(presentation, top.centerX(), top.y + 4f);
        assertTrue(
                presentation.selectedPort() == null,
                "TOP dock tap must not select a port, got " + presentation.selectedPort());
        assertEquals(
                mirrorsBefore,
                presentation.deductionBoard().remainingMirrors(),
                "TOP dock tap must not pick a board cell");

        UiBounds bottom = chrome.dockBounds(PvpChromeUi.ID_BOTTOM);
        tapPointAndPoll(presentation, bottom.x + 4f, bottom.centerY());
        assertTrue(
                presentation.selectedPort() == null,
                "BOTTOM dock tap must not select a port, got " + presentation.selectedPort());
        assertEquals(
                mirrorsBefore,
                presentation.deductionBoard().remainingMirrors(),
                "BOTTOM dock tap must not pick a board cell");
    }

    @Test
    void setupTrayAndReadySitAtBottomCenterOnPhoneLogicalSize() {
        chrome.setViewport(360, 640);
        PvpChromeUi.Model model =
                model(PvpPresentation.UiPhase.SETUP, true, false, false, true);
        seedStatusLine(uiKit, model);
        chrome.sync(model);
        chrome.draw(services.draw2d(), font);

        UiBounds ready = chrome.buttonBounds(PvpChromeUi.ID_READY);
        UiBounds orb1 = chrome.buttonBounds(PvpChromeUi.ID_TRAY_ORB_1);
        assertTrue(
                ready.y >= 320f,
                "Ready must sit in bottom half (was y=" + ready.y + "), not over the board");
        assertTrue(
                orb1.y >= 320f,
                "tray must sit in bottom half (was y=" + orb1.y + "), not over the board");
        float midX = 180f;
        assertTrue(
                Math.abs(ready.centerX() - midX) < 140f,
                "Ready should be near horizontal center (cx=" + ready.centerX() + ")");
        assertTrue(
                Math.abs(orb1.centerX() - midX) < 160f
                        || (orb1.x < midX && orb1.x + orb1.width > midX - 40f),
                "tray should sit near bottom center");
    }

    @Test
    void activateReadyWithoutKeyboard() {
        MatchKernel kernel = new MatchKernel(MatchRules.classic(), new Random(3));
        PvpPresentation presentation =
                new PvpPresentation(
                        kernel,
                        SeatId.A,
                        SeatId.B,
                        idleAi(),
                        services.d3(),
                        new Random(3));
        fillClassicSecret(presentation);
        PvpChromeUi.Model model = chromeModel(presentation, true, false, false);
        seedStatusLine(uiKit, model);
        chrome.sync(model);
        presentation.attachChrome(chrome);

        tapLeafAndPoll(presentation, PvpChromeUi.ID_READY);

        assertTrue(kernel.seat(SeatId.A).ready());
        assertTrue(
                containsActivatedHit(uiKit.commands(), PvpChromeUi.ID_READY),
                "HIT pvp-ready activated without keys");
    }

    @Test
    void activateFireWithoutKeyboard() {
        MatchKernel kernel = playingHumanFirst();
        PvpPresentation presentation =
                new PvpPresentation(
                        kernel, SeatId.A, SeatId.B, idleAi(), services.d3(), new Random(1));
        presentation.update(services.input(), 800, 600, services.viewport());
        assertEquals(PvpPresentation.UiPhase.OWN_TURN, presentation.uiPhase());

        Port entry = Port.of(Port.Side.T, 0, 8);
        presentation.practicePort(entry);
        fillClassicDeduction(presentation);
        PvpChromeUi.Model fireModel = chromeModel(presentation, false, true, true);
        seedStatusLine(uiKit, fireModel);
        chrome.sync(fireModel);
        presentation.attachChrome(chrome);

        tapLeafAndPoll(presentation, PvpChromeUi.ID_FIRE);
        assertTrue(
                containsActivatedHit(uiKit.commands(), PvpChromeUi.ID_FIRE),
                "HIT pvp-fire activated");
        assertTrue(presentation.uiPhase() == PvpPresentation.UiPhase.FIRE_RESULT);
    }

    @Test
    void activateGuessWithoutKeyboard() {
        MatchKernel kernel = playingHumanFirst();
        PvpPresentation presentation =
                new PvpPresentation(
                        kernel, SeatId.A, SeatId.B, idleAi(), services.d3(), new Random(1));
        presentation.update(services.input(), 800, 600, services.viewport());
        fillClassicDeduction(presentation);
        PvpChromeUi.Model guessModel = chromeModel(presentation, false, false, true);
        seedStatusLine(uiKit, guessModel);
        chrome.sync(guessModel);
        presentation.attachChrome(chrome);

        tapLeafAndPoll(presentation, PvpChromeUi.ID_GUESS);
        assertTrue(
                containsActivatedHit(uiKit.commands(), PvpChromeUi.ID_GUESS),
                "HIT pvp-guess activated");
    }

    private void playHumanFireAndReturn(PvpPresentation presentation, Port entry) {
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
            presentation.update(services.input(), 360, 640, services.viewport());
        }
        assertTrue(
                presentation.uiPhase() == PvpPresentation.UiPhase.OWN_TURN,
                "expected own turn after Fire cycle, was " + presentation.uiPhase());
    }

    private static String historyPath(ObservedShot shot) {
        String exit = shot.exitPort() == null ? "ABSORB" : shot.exitPort().toString();
        return shot.entryPort() + " → " + exit;
    }

    private static String historyLetter(OrbColorPalette palette, ObservedShot shot) {
        if (shot.exitPort() == null) {
            return "—";
        }
        String name = palette.label(shot.colorMask());
        return name.substring(0, 1).toUpperCase();
    }

    private void tapLeafAndPoll(PvpPresentation presentation, String leafId) {
        chrome.draw(services.draw2d(), font);
        UiBounds bounds = chrome.buttonBounds(leafId);
        tapPointAndPoll(presentation, bounds.centerX(), bounds.centerY());
    }

    private void tapPointAndPoll(PvpPresentation presentation, float x, float y) {
        chrome.draw(services.draw2d(), font);
        FakeInput input = services.input();
        input.tap((int) x, (int) y);
        presentation.pollChromeAndBoard(input, services.viewport());
        input.beginFrame();
        input.release();
        presentation.pollChromeAndBoard(input, services.viewport());
    }

    private static void assertFullyInsideTop(UiBounds inner, UiBounds top, String what) {
        float slack = 0.5f;
        assertTrue(
                inner.x + slack >= top.x,
                what + " must sit fully inside TOP, left=" + inner.x + " topX=" + top.x);
        assertTrue(
                inner.y + slack >= top.y,
                what + " must sit fully inside TOP, top=" + inner.y + " topY=" + top.y);
        assertTrue(
                inner.x + inner.width <= top.x + top.width + slack,
                what
                        + " must sit fully inside TOP, right="
                        + (inner.x + inner.width)
                        + " topRight="
                        + (top.x + top.width));
        assertTrue(
                inner.y + inner.height <= top.y + top.height + slack,
                what
                        + " is clipped by the TOP dock, bottom="
                        + (inner.y + inner.height)
                        + " topBottom="
                        + (top.y + top.height)
                        + " innerH="
                        + inner.height
                        + " topH="
                        + top.height);
    }

    private static void assertFullyInsideOverlay(
            UiBounds inner, float overlayW, float overlayH, String what) {
        float slack = 0.5f;
        assertTrue(
                inner.x + slack >= 0f,
                what + " must sit fully inside the overlay, left=" + inner.x);
        assertTrue(
                inner.y + slack >= 0f,
                what + " must sit fully inside the overlay, top=" + inner.y);
        assertTrue(
                inner.x + inner.width <= overlayW + slack,
                what
                        + " must sit fully inside the overlay, right="
                        + (inner.x + inner.width));
        assertTrue(
                inner.y + inner.height <= overlayH + slack,
                what
                        + " must sit fully inside the overlay, bottom="
                        + (inner.y + inner.height));
    }

    private static void assertFullyInsideHistory(UiBounds inner, UiBounds history, String what) {
        float slack = 0.5f;
        assertTrue(
                inner.x + slack >= history.x,
                what
                        + " must sit fully inside history, left="
                        + inner.x
                        + " historyX="
                        + history.x);
        assertTrue(
                inner.y + slack >= history.y,
                what
                        + " must sit fully inside history, top="
                        + inner.y
                        + " historyY="
                        + history.y);
        assertTrue(
                inner.x + inner.width <= history.x + history.width + slack,
                what
                        + " must sit fully inside history, right="
                        + (inner.x + inner.width)
                        + " historyRight="
                        + (history.x + history.width));
        assertTrue(
                inner.y + inner.height <= history.y + history.height + slack,
                what
                        + " is clipped by the history viewport, bottom="
                        + (inner.y + inner.height)
                        + " historyBottom="
                        + (history.y + history.height));
    }

    private static void assertMinHit(UiBounds bounds, String slot) {
        assertTrue(
                bounds.width >= PlayMetrics.MIN_HIT - 0.01f,
                slot + " tray slot must keep 48 logical-pixel hit width, width=" + bounds.width);
        assertTrue(
                bounds.height >= PlayMetrics.MIN_HIT - 0.01f,
                slot + " tray slot must keep 48 logical-pixel hit height, height=" + bounds.height);
    }

    private static void assertTraySlotInsideOverlay(UiBounds bounds, String slot) {
        assertMinHit(bounds, slot);
        assertTrue(
                bounds.x >= -0.01f,
                slot + " tray slot must start inside x=0..360, x=" + bounds.x);
        assertTrue(
                bounds.x + bounds.width <= 360f + 0.01f,
                slot
                        + " tray slot must sit fully inside x=0..360, right="
                        + (bounds.x + bounds.width));
    }

    private PvpChromeUi.ChromeLeaves buildTrayLeaves(OrbColorPalette palette) {
        PvpChromeUi.Model model =
                model(PvpPresentation.UiPhase.SETUP, true, false, false, true, palette);
        seedStatusLine(uiKit, model);
        PvpChromeUi.seedFakeMeasures(uiKit, model);
        uiKit.bindMeasure(font);
        uiKit.setViewport(360, 640, Insets.ZERO, 1f);
        return PvpChromeUi.build(uiKit, model);
    }

    private static PvpChromeUi.Model chromeModel(
            PvpPresentation presentation, boolean canReady, boolean canFire, boolean canGuess) {
        return PvpChromeUi.Model.forPresentation(
                presentation,
                canReady,
                canFire,
                canGuess,
                presentation.uiPhase() == PvpPresentation.UiPhase.SETUP
                        ? presentation.secretBoard()
                        : (presentation.uiPhase() == PvpPresentation.UiPhase.OWN_TURN
                                ? presentation.deductionBoard()
                                : null));
    }

    private static PvpChromeUi.Model model(
            PvpPresentation.UiPhase phase,
            boolean canReady,
            boolean canFire,
            boolean canGuess,
            boolean showTray) {
        return model(
                phase,
                canReady,
                canFire,
                canGuess,
                showTray,
                io.github.worldsmiths.prismatrix.optics.OrbColorPalette.defaultPalette());
    }

    private static PvpChromeUi.Model model(
            PvpPresentation.UiPhase phase,
            boolean canReady,
            boolean canFire,
            boolean canGuess,
            boolean showTray,
            OrbColorPalette palette) {
        return new PvpChromeUi.Model(
                phase,
                null,
                null,
                java.util.Collections.<ObservedShot>emptyList(),
                null,
                null,
                false,
                canReady,
                canFire,
                canGuess,
                showTray,
                palette);
    }

    private static MatchKernel playingHumanFirst() {
        Random coin =
                new Random() {
                    @Override
                    public boolean nextBoolean() {
                        return true;
                    }
                };
        MatchKernel kernel = new MatchKernel(MatchRules.classic(), coin);
        BoardState classic = classicBoard();
        assertTrue(kernel.ready(SeatId.A, classic).accepted());
        assertTrue(kernel.ready(SeatId.B, classic).accepted());
        return kernel;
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

    private static void fillClassicSecret(PvpPresentation presentation) {
        PlacementBoard board = presentation.secretBoard();
        board.place(0, 0, PieceType.ORB_1);
        board.place(1, 0, PieceType.ORB_2);
        board.place(2, 0, PieceType.ORB_3);
        board.place(3, 0, PieceType.FORWARD);
        board.place(4, 0, PieceType.FORWARD);
        board.place(5, 0, PieceType.BACK);
        board.place(6, 0, PieceType.BACK);
    }

    private static void fillWrongGuess(PlacementBoard board) {
        board.place(0, 1, PieceType.ORB_1);
        board.place(1, 1, PieceType.ORB_2);
        board.place(2, 1, PieceType.ORB_3);
        board.place(3, 1, PieceType.FORWARD);
        board.place(4, 1, PieceType.FORWARD);
        board.place(5, 1, PieceType.BACK);
        board.place(6, 1, PieceType.BACK);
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

    private static void seedStatusLine(FakeUiKit uiKit, PvpChromeUi.Model model) {
        String line = model.statusLine();
        try {
            uiKit.seedMeasureAdvance(line, Math.max(120f, line.length() * 6f));
        } catch (io.github.worldsmiths.core.EngineException already) {
            // duplicate line text across syncs in one test
        }
    }

    static void seedPvpMeasures(FakeUiKit uiKit) {
        uiKit.seedMeasureAdvance(PvpChromeUi.LABEL_READY, 48f);
        uiKit.seedMeasureAdvance(PvpChromeUi.LABEL_FIRE, 32f);
        uiKit.seedMeasureAdvance(PvpChromeUi.LABEL_GUESS, 40f);
        uiKit.seedMeasureAdvance(PvpChromeUi.LABEL_LEAVE, 40f);
        uiKit.seedMeasureAdvance(PvpChromeUi.LABEL_CONTINUE, 64f);
        uiKit.seedMeasureAdvance(PvpChromeUi.LABEL_ORB_1, 16f);
        uiKit.seedMeasureAdvance(PvpChromeUi.LABEL_ORB_2, 16f);
        uiKit.seedMeasureAdvance(PvpChromeUi.LABEL_ORB_2_RGB, 16f);
        uiKit.seedMeasureAdvance(PvpChromeUi.LABEL_ORB_3, 16f);
        uiKit.seedMeasureAdvance(PvpChromeUi.LABEL_FORWARD, 16f);
        uiKit.seedMeasureAdvance(PvpChromeUi.LABEL_BACK, 16f);
        uiKit.seedMeasureAdvance(PvpChromeUi.HUD_STATUS_PLACEHOLDER, 120f);
        uiKit.seedMeasureAdvance(PvpChromeUi.REMAINING_PLACEHOLDER, 180f);
        uiKit.seedMeasureAdvance(PvpChromeUi.PRACTICE_LABEL, 160f);
        uiKit.seedMeasureAdvance(PvpChromeUi.LABEL_STAY, 40f);
        uiKit.seedMeasureAdvance(PvpChromeUi.LABEL_LEAVE_MATCH, 96f);
        uiKit.seedMeasureAdvance(PvpChromeUi.LABEL_LEAVE_CONFIRM_COPY, 280f);
    }

    private static boolean contains(
            List<FakeUiKit.Command> commands, FakeUiKit.Command.Kind kind, String id) {
        for (FakeUiKit.Command command : commands) {
            if (command.kind == kind && id.equals(command.id)) {
                return true;
            }
        }
        return false;
    }

    private static boolean containsFilledColor(
            List<FakeDraw2D.Command> commands, float r, float g, float b, float a) {
        DrawMode mode = null;
        float cr = Float.NaN;
        float cg = Float.NaN;
        float cb = Float.NaN;
        float ca = Float.NaN;
        for (FakeDraw2D.Command command : commands) {
            if (command.kind == FakeDraw2D.Command.Kind.COLOR) {
                cr = command.r;
                cg = command.g;
                cb = command.b;
                ca = command.alpha;
            } else if (command.kind == FakeDraw2D.Command.Kind.BEGIN) {
                mode = command.mode;
            } else if (command.kind == FakeDraw2D.Command.Kind.END) {
                mode = null;
            } else if (command.kind == FakeDraw2D.Command.Kind.RECT
                    && mode == DrawMode.FILLED
                    && Math.abs(cr - r) < 0.02f
                    && Math.abs(cg - g) < 0.02f
                    && Math.abs(cb - b) < 0.02f
                    && Math.abs(ca - a) < 0.02f) {
                return true;
            }
        }
        return false;
    }

    private static boolean containsDrawn(FakeUi ui, String text) {
        for (FakeUi.Command command : ui.commands()) {
            if (command.kind == FakeUi.Command.Kind.DRAW_STRING && text.equals(command.text)) {
                return true;
            }
        }
        return false;
    }

    private static boolean containsTintedTexture(
            List<FakeDraw2D.Command> commands, String path, float[] rgba) {
        return countTintedTexture(commands, path, rgba) > 0;
    }

    private static int countTintedTexture(
            List<FakeDraw2D.Command> commands, String path, float[] rgba) {
        int count = 0;
        for (FakeDraw2D.Command command : commands) {
            if ((command.kind == FakeDraw2D.Command.Kind.TEXTURED_RECT
                            || command.kind == FakeDraw2D.Command.Kind.TEXTURED_REGION)
                    && path.equals(command.path)
                    && Math.abs(command.r - rgba[0]) < 0.02f
                    && Math.abs(command.g - rgba[1]) < 0.02f
                    && Math.abs(command.b - rgba[2]) < 0.02f
                    && Math.abs(command.alpha - rgba[3]) < 0.02f) {
                count++;
            }
        }
        return count;
    }

    private static boolean containsTexturedRegion(List<FakeDraw2D.Command> commands, String path) {
        for (FakeDraw2D.Command command : commands) {
            if (command.kind == FakeDraw2D.Command.Kind.TEXTURED_REGION && path.equals(command.path)) {
                return true;
            }
        }
        return false;
    }

    private static FakeUiKit.Command lastLayout(List<FakeUiKit.Command> commands, String id) {
        FakeUiKit.Command last = null;
        for (FakeUiKit.Command command : commands) {
            if (command.kind == FakeUiKit.Command.Kind.LAYOUT && id.equals(command.id)) {
                last = command;
            }
        }
        return last;
    }

    private static boolean containsActivatedHit(List<FakeUiKit.Command> commands, String id) {
        for (FakeUiKit.Command command : commands) {
            if (command.kind == FakeUiKit.Command.Kind.HIT
                    && id.equals(command.id)
                    && command.activated) {
                return true;
            }
        }
        return false;
    }
}