package io.github.worldsmiths.prismatrix.scenes;

import io.github.worldsmiths.core.ui.UiBounds;
import io.github.worldsmiths.prismatrix.pvp.MatchDraft;
import io.github.worldsmiths.prismatrix.pvp.MatchKernel;
import io.github.worldsmiths.prismatrix.pvp.MatchRules;
import io.github.worldsmiths.prismatrix.pvp.NoviceAiPolicy;
import io.github.worldsmiths.prismatrix.pvp.PvpChromeController;
import io.github.worldsmiths.prismatrix.pvp.PvpPresentation;
import io.github.worldsmiths.prismatrix.pvp.SeatId;
import io.github.worldsmiths.prismatrix.pvp.TacticianAiPolicy;
import java.util.Random;

public final class PvpSceneController implements SceneController {

    private static final PvpSceneController INSTANCE = new PvpSceneController();

    private MatchKernel kernel;
    private PvpPresentation presentation;
    private PvpChromeController chrome;

    private PvpSceneController() {}

    public static PvpSceneController instance() {
        return INSTANCE;
    }

    PvpChromeController chromeForTest() {
        return chrome;
    }

    public UiBounds chromeButtonBounds(String leafId) {
        if (chrome == null) {
            throw new IllegalStateException("pvp not active");
        }
        return chrome.buttonBounds(leafId);
    }

    public PvpPresentation presentationForTest() {
        return presentation;
    }

    @Override
    public String name() {
        return SceneNames.PVP;
    }

    @Override
    public boolean pollsMenuUi() {
        return false;
    }

    @Override
    public void onEnter(SceneRuntime runtime) {
        disposePlay();
        MatchDraft draft = runtime.matchDraft().snapshot();
        runtime.setLastPvpDraft(draft);
        boolean tactician = draft.tactician();
        MatchRules rules = draft.toRules();
        kernel = new MatchKernel(rules, new Random());
        presentation =
                new PvpPresentation(
                        kernel,
                        SeatId.A,
                        SeatId.B,
                        tactician ? new TacticianAiPolicy() : new NoviceAiPolicy(),
                        runtime.services().d3(),
                        new Random(),
                        draft.history());
        chrome = new PvpChromeController(runtime.services().uiKit(), runtime.font());
        presentation.attachChrome(chrome);
        presentation.setOnLeavePlay(
                new Runnable() {
                    @Override
                    public void run() {
                        runtime.hopTo(HubSceneController.instance());
                    }
                });
        presentation.setOnRematch(
                new Runnable() {
                    @Override
                    public void run() {
                        runtime.matchDraft().copyFrom(runtime.lastPvpDraft());
                        runtime.hopTo(PvpSceneController.instance());
                    }
                });
        applyChromeViewport(runtime);
        chrome.sync(presentation.chromeModel());
    }

    @Override
    public void onExit(SceneRuntime runtime) {
        disposePlay();
    }

    @Override
    public void update(SceneRuntime runtime, float delta) {
        if (presentation == null || chrome == null) {
            return;
        }
        presentation.updateTimers(delta);
        int[] logical = runtime.screenSize();
        int[] overlay = runtime.overlaySize();
        applyChromeViewport(runtime);
        chrome.sync(presentation.chromeModel());
        frameBoardFromChrome(runtime, logical);
        presentation.tick(runtime.services().input(), logical[0], logical[1]);
        presentation.pollChromeAndBoard(
                runtime.services().input(), runtime.services().viewport());
        if (presentation != null) {
            presentation.actAiIfDue(delta);
        }
    }

    @Override
    public void render(SceneRuntime runtime) {
        if (presentation == null || runtime.font() == null) {
            return;
        }
        int[] logical = runtime.screenSize();
        presentation.render(
                runtime.services().draw2d(), runtime.font(), logical[0], logical[1]);
    }

    @Override
    public void renderOverlay(SceneRuntime runtime) {
        if (chrome == null || presentation == null || runtime.font() == null) {
            return;
        }
        applyChromeViewport(runtime);
        chrome.sync(presentation.chromeModel());
        frameBoardFromChrome(runtime, runtime.screenSize());
        chrome.draw(runtime.services().draw2d(), runtime.font());
    }

    private void applyChromeViewport(SceneRuntime runtime) {
        int[] overlay = runtime.overlaySize();
        chrome.setViewport(overlay[0], overlay[1], runtime.overlayInsets());
    }

    private void frameBoardFromChrome(SceneRuntime runtime, int[] logical) {
        int[] overlay = runtime.overlaySize();
        float yScale =
                overlay[1] > 0 ? (logical[1] / (float) overlay[1]) : 1f;
        int top = Math.round(chrome.topBandHeight() * yScale);
        int bottom = Math.round(chrome.bottomBandHeight() * yScale);
        presentation.frameBoard(logical[0], logical[1], top, bottom);
    }

    private void disposePlay() {
        if (chrome != null) {
            chrome.clear();
            chrome = null;
        }
        if (presentation != null) {
            presentation.dispose();
            presentation = null;
        }
        kernel = null;
    }
}