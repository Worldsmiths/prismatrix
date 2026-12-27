package io.github.worldsmiths.prismatrix.pvp;

import io.github.worldsmiths.core.EngineException;
import io.github.worldsmiths.core.ui.Align;
import io.github.worldsmiths.core.ui.Button;
import io.github.worldsmiths.core.ui.ColorRect;
import io.github.worldsmiths.core.ui.Dock;
import io.github.worldsmiths.core.ui.FakeUiKit;
import io.github.worldsmiths.core.ui.Grid;
import io.github.worldsmiths.core.ui.HBox;
import io.github.worldsmiths.core.ui.Label;
import io.github.worldsmiths.core.ui.ModalOverlay;
import io.github.worldsmiths.core.ui.Panel;
import io.github.worldsmiths.core.ui.Scroll;
import io.github.worldsmiths.core.ui.UiKit;
import io.github.worldsmiths.core.ui.VBox;
import io.github.worldsmiths.prismatrix.PrismatrixTheme;
import io.github.worldsmiths.prismatrix.optics.OrbColorPalette;
import io.github.worldsmiths.prismatrix.optics.PieceType;
import io.github.worldsmiths.prismatrix.optics.Port;
import io.github.worldsmiths.prismatrix.puzzle.PlacementBoard;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Pure UiKit builder for PvP vs AI play chrome (tray, Ready / Fire / Guess, compact HUD). */
public final class PvpChromeUi {

    public static final String ID_ROOT = "pvp-chrome-root";
    public static final String ID_TOP = "pvp-dock-top";
    public static final String ID_TOP_CARD = "pvp-top-card";
    public static final String ID_BOTTOM = "pvp-dock-bottom";
    public static final String ID_HUD_STATUS = "pvp-hud-status";
    public static final String ID_HUD_STARTER = "pvp-hud-starter";
    public static final String ID_HUD_REMAINING = "pvp-hud-remaining";
    public static final String ID_HUD_PRACTICE = "pvp-hud-practice";
    public static final String ID_HUD_MISS = "pvp-hud-miss";
    public static final String ID_HUD_PROBE = "pvp-hud-probe";
    public static final String ID_HUD_DEDUCTION = "pvp-hud-deduction";
    public static final String ID_HUD_CLOCK = "pvp-hud-clock";
    public static final String ID_HUD_GUESSES = "pvp-hud-guesses";
    public static final String ID_HUD_LINGER = "pvp-hud-linger";
    public static final String ID_HISTORY = "pvp-history";
    public static final String ID_HISTORY_LIST = "pvp-history-list";
    public static final String ID_ACTIONS = "pvp-actions";
    public static final String ID_TRAY = "pvp-tray";
    /**
     * Logical Last 3 / Full history viewport at uiScale 1. Overlay layout must apply
     * {@code HISTORY_VIEW_HEIGHT * uiScale} because Scroll uses the requested height as
     * overlay pixels. 84 fits pad(4) plus three composed rows and the two 8px VBox gaps.
     */
    public static final int HISTORY_VIEW_HEIGHT = 84;
    public static final int HISTORY_ROW_CAP = 64;
    public static final float HISTORY_MARK_SIZE = 12f;
    public static final String LABEL_HISTORY_ABSORB = "—";

    public static final String ID_READY = "pvp-ready";
    public static final String ID_FIRE = "pvp-fire";
    public static final String ID_GUESS = "pvp-guess";
    public static final String ID_LEAVE = "pvp-leave";
    public static final String ID_CONTINUE = "pvp-continue";
    public static final String ID_LEAVE_CONFIRM = "pvp-leave-confirm";
    public static final String ID_LEAVE_CONFIRM_BODY = "pvp-leave-confirm-body";
    public static final String ID_LEAVE_CONFIRM_TITLE = "pvp-leave-confirm-title";
    public static final String ID_LEAVE_CONFIRM_COPY = "pvp-leave-confirm-copy";
    public static final String ID_LEAVE_CONFIRM_ROW = "pvp-leave-confirm-row";
    public static final String ID_RESULT_BODY = "pvp-result-body";
    public static final String ID_RESULT_TITLE = "pvp-result-title";
    public static final String ID_RESULT_REASON = "pvp-result-reason";
    public static final String ID_RESULT_DEDUCTION = "pvp-result-deduction";
    public static final String ID_RESULT_ROW = "pvp-result-row";
    public static final String LABEL_FORFEIT = "forfeit";
    public static final String LABEL_FORFEIT_MATCH_CLOCK = "Time forfeit · match clock";
    public static final String LABEL_FORFEIT_SETUP_CLOCK = "Time forfeit · setup clock";
    public static final String ID_STAY = "pvp-stay";
    public static final String ID_CONFIRM_LEAVE = "pvp-confirm-leave";
    public static final String ID_REMATCH = "pvp-rematch";
    public static final String ID_RESULT_HUB = "pvp-result-hub";
    public static final String LABEL_REMATCH = "Rematch";
    public static final String LABEL_HUB = "Hub";
    public static final String LABEL_YOU_WIN = "You win";
    public static final String LABEL_YOU_LOSE = "You lose";
    public static final String LABEL_CORRECT_GUESS = "Correct Guess";
    public static final String ID_TRAY_ORB_1 = "pvp-tray-orb-1";
    public static final String ID_TRAY_ORB_2 = "pvp-tray-orb-2";
    public static final String ID_TRAY_ORB_3 = "pvp-tray-orb-3";
    public static final String ID_TRAY_FORWARD = "pvp-tray-forward";
    public static final String ID_TRAY_BACK = "pvp-tray-back";

    public static final String LABEL_READY = "Ready";
    public static final String LABEL_FIRE = "Fire";
    public static final String LABEL_GUESS = "Guess";
    public static final String LABEL_LEAVE = "Leave";
    public static final String LABEL_CONTINUE = "Continue";
    public static final String LABEL_STAY = "Stay";
    public static final String LABEL_LEAVE_MATCH = "Leave match?";
    public static final String LABEL_LEAVE_CONFIRM_COPY =
            "This abandons the match. The opponent board stays hidden.";
    public static final String LABEL_LEAVE_CONFIRM_SETUP_COPY =
            "This abandons placement. The opponent board stays hidden.";
    public static final String LABEL_YOU_START = "You start";
    public static final String LABEL_OPPONENT_STARTS = "Opponent starts";
    public static final String LABEL_MISS = "Guess incorrect — turn lost";
    public static final String LABEL_PHASE_SETUP = "Place your secret";
    public static final String LABEL_PHASE_OWN = "Your turn";
    public static final String LABEL_PHASE_FIRE = "Your Fire";
    public static final String LABEL_PHASE_INCOMING = "Incoming Fire";
    public static final String LABEL_INCOMING_PROBE = "Your secret is being probed";
    public static final String LABEL_PHASE_AI = "Opponent playing";
    public static final String LABEL_PHASE_AI_GUESS = "Opponent Guess";
    public static final String LABEL_PHASE_ENDED = "Match over";
    public static final String LABEL_DEDUCTION_BOARD = "Your deduction board";
    public static final String LABEL_ORB_1 = "R";
    public static final String LABEL_ORB_2 = "Y";
    public static final String LABEL_ORB_3 = "B";
    public static final String LABEL_ORB_2_RGB = "G";
    public static final String LABEL_FORWARD = "/";
    public static final String LABEL_BACK = "\\";
    public static final String NAME_ORB_RED = "Red orb";
    public static final String NAME_ORB_YELLOW = "Yellow orb";
    public static final String NAME_ORB_BLUE = "Blue orb";
    public static final String NAME_ORB_GREEN = "Green orb";
    public static final String NAME_FORWARD = "Forward mirror";
    public static final String NAME_BACK = "Back mirror";
    public static final float MIRROR_TINT_R = 90f / 255f;
    public static final float MIRROR_TINT_G = 209f / 255f;
    public static final float MIRROR_TINT_B = 138f / 255f;
    public static final float MIRROR_TINT_A = 1f;
    /** Seeded in Fake tests; production HUD uses {@link Model#statusLine()}. */
    public static final String HUD_STATUS_PLACEHOLDER = "PvP status";
    public static final String PRACTICE_LABEL = "Practice — local preview";
    public static final String REMAINING_PLACEHOLDER = "Orbs 3 left · Mirrors 4 left";

    private PvpChromeUi() {}

    /** Seeds {@link FakeUiKit} measure advances required for {@link #build} label/button text. */
    public static void seedFakeMeasures(FakeUiKit kit, Model model) {
        if (kit == null || model == null) {
            throw new NullPointerException();
        }
        seedMeasureOnce(kit, LABEL_READY, 48f);
        seedMeasureOnce(kit, LABEL_FIRE, 32f);
        seedMeasureOnce(kit, LABEL_GUESS, 40f);
        seedMeasureOnce(kit, LABEL_LEAVE, 40f);
        seedMeasureOnce(kit, LABEL_CONTINUE, 64f);
        seedMeasureOnce(kit, LABEL_STAY, 40f);
        seedMeasureOnce(kit, LABEL_LEAVE_MATCH, 96f);
        seedMeasureOnce(kit, LABEL_LEAVE_CONFIRM_COPY, 280f);
        seedMeasureOnce(kit, LABEL_LEAVE_CONFIRM_SETUP_COPY, 280f);
        seedMeasureOnce(kit, LABEL_REMATCH, 64f);
        seedMeasureOnce(kit, LABEL_HUB, 32f);
        seedMeasureOnce(kit, LABEL_YOU_WIN, 64f);
        seedMeasureOnce(kit, LABEL_YOU_LOSE, 72f);
        seedMeasureOnce(kit, LABEL_CORRECT_GUESS, 96f);
        seedMeasureOnce(kit, LABEL_FORFEIT, 56f);
        seedMeasureOnce(kit, LABEL_FORFEIT_MATCH_CLOCK, 160f);
        seedMeasureOnce(kit, LABEL_FORFEIT_SETUP_CLOCK, 160f);
        seedHudText(kit, model.resultTitle());
        seedHudText(kit, model.resultReason());
        seedMeasureOnce(kit, LABEL_ORB_1, 16f);
        seedMeasureOnce(kit, LABEL_ORB_2, 16f);
        seedMeasureOnce(kit, LABEL_ORB_2_RGB, 16f);
        seedMeasureOnce(kit, LABEL_ORB_3, 16f);
        seedMeasureOnce(kit, LABEL_FORWARD, 16f);
        seedMeasureOnce(kit, LABEL_BACK, 16f);
        seedMeasureOnce(kit, HUD_STATUS_PLACEHOLDER, 120f);
        seedMeasureOnce(kit, REMAINING_PLACEHOLDER, 180f);
        seedMeasureOnce(kit, PRACTICE_LABEL, 160f);
        seedMeasureOnce(kit, LABEL_YOU_START, 72f);
        seedMeasureOnce(kit, LABEL_OPPONENT_STARTS, 112f);
        seedMeasureOnce(kit, LABEL_MISS, 180f);
        seedMeasureOnce(kit, LABEL_PHASE_SETUP, 120f);
        seedMeasureOnce(kit, LABEL_PHASE_OWN, 72f);
        seedMeasureOnce(kit, LABEL_PHASE_FIRE, 72f);
        seedMeasureOnce(kit, LABEL_PHASE_INCOMING, 96f);
        seedMeasureOnce(kit, LABEL_INCOMING_PROBE, 180f);
        seedMeasureOnce(kit, LABEL_PHASE_AI, 120f);
        seedMeasureOnce(kit, LABEL_PHASE_AI_GUESS, 112f);
        seedMeasureOnce(kit, LABEL_PHASE_ENDED, 80f);
        seedMeasureOnce(kit, LABEL_DEDUCTION_BOARD, 140f);
        seedMeasureOnce(kit, "", 8f);
        seedMeasureOnce(kit, LABEL_HISTORY_ABSORB, 16f);
        for (int ch = 'A'; ch <= 'Z'; ch++) {
            seedMeasureOnce(kit, String.valueOf((char) ch), 16f);
        }
        String status = model.statusLine();
        seedMeasureOnce(kit, status, Math.max(120f, status.length() * 6f));
        String remaining = model.remainingLine();
        seedMeasureOnce(kit, remaining, Math.max(120f, remaining.length() * 6f));
        seedHudText(kit, model.phaseLine());
        seedHudText(kit, model.starterLine());
        seedHudText(kit, model.missBanner());
        seedHudText(kit, model.clockLine());
        seedHudText(kit, model.guessesLeftLine());
        seedHudText(kit, model.lingerLine());
        List<String> history = model.historyLines();
        for (int i = 0; i < history.size(); i++) {
            seedHudText(kit, history.get(i));
        }
        List<ObservedShot> shots = model.fireLog;
        for (int i = 0; i < shots.size(); i++) {
            seedHudText(kit, historyPath(shots.get(i)));
            seedHudText(kit, historyLetter(model.palette, shots.get(i)));
        }
        try {
            kit.seedMeasureLineHeight(20f);
        } catch (EngineException ignored) {
            // already seeded
        }
    }

    private static void seedHudText(FakeUiKit kit, String text) {
        if (text == null) {
            return;
        }
        seedMeasureOnce(kit, text, Math.max(24f, text.length() * 6f));
    }

    private static void seedMeasureOnce(FakeUiKit kit, String text, float advance) {
        try {
            kit.seedMeasureAdvance(text, advance);
        } catch (EngineException ignored) {
            // duplicate seed ok across rebuilds
        }
    }

    public static ChromeLeaves build(UiKit kit, Model model) {
        if (kit == null) {
            throw new NullPointerException("kit");
        }
        if (model == null) {
            throw new NullPointerException("model");
        }
        kit.setTheme(PrismatrixTheme.restyle());
        VBox top = kit.vbox(ID_TOP);
        Panel skin = kit.panel(ID_TOP_CARD);
        skin.pad(4f);
        Label status = kit.label(ID_HUD_STATUS, model.phaseLine());
        skin.add(status);
        Label probe = kit.label(ID_HUD_PROBE, LABEL_INCOMING_PROBE);
        skin.add(probe);
        Label starter = kit.label(ID_HUD_STARTER, model.starterLine());
        skin.add(starter);
        Label remaining = kit.label(ID_HUD_REMAINING, model.remainingLine());
        skin.add(remaining);
        Label practice = kit.label(ID_HUD_PRACTICE, PRACTICE_LABEL).variation("practice");
        skin.add(practice);
        Label miss = kit.label(ID_HUD_MISS, LABEL_MISS).variation("banner");
        skin.add(miss);
        Label clock = kit.label(ID_HUD_CLOCK, model.clockLine());
        skin.add(clock);
        Label guesses = kit.label(ID_HUD_GUESSES, model.guessesLeftLine());
        skin.add(guesses);
        Label linger = kit.label(ID_HUD_LINGER, model.lingerLine());
        skin.add(linger);
        Scroll history = kit.scroll(ID_HISTORY);
        // Logical height at uiScale 1. PvpChromeController multiplies by overlay uiScale
        // before layout so three Last 3 rows stay inside TOP on phone-pixel overlays.
        history.viewportHeight(HISTORY_VIEW_HEIGHT);
        VBox historyList = kit.vbox(ID_HISTORY_LIST);
        historyList.pad(4f);
        List<HistoryRow> historyRows = new ArrayList<HistoryRow>();
        for (int i = 0; i < HISTORY_ROW_CAP; i++) {
            HBox row = kit.hbox("pvp-history-row-" + i);
            row.align(Align.CENTER);
            Label path = kit.label("pvp-history-path-" + i, "");
            Label letter = kit.label("pvp-history-letter-" + i, "");
            ColorRect mark = kit.colorRect("pvp-history-mark-" + i);
            mark.size(HISTORY_MARK_SIZE, HISTORY_MARK_SIZE);
            mark.shape(ColorRect.Shape.CIRCLE);
            row.add(path);
            row.add(letter);
            row.add(mark);
            row.expand(path);
            historyList.add(row);
            historyRows.add(new HistoryRow(row, path, letter, mark));
        }
        history.add(historyList);
        skin.add(history);
        top.add(skin);
        kit.dock(top, Dock.TOP);

        VBox bottom = kit.vbox(ID_BOTTOM);
        Label deduction = kit.label(ID_HUD_DEDUCTION, LABEL_DEDUCTION_BOARD);
        bottom.add(deduction);
        // Icon+letter slots measure 80 wide; five in one HBox overflow the 360 overlay.
        // HBox has no wrap() on this engine, so a 3-column Grid packs orbs then mirrors.
        Grid tray = kit.grid(ID_TRAY).columns(3);
        Button orb1 = kit.button(ID_TRAY_ORB_1, LABEL_ORB_1);
        tray.add(orb1);
        Button orb2 = kit.button(ID_TRAY_ORB_2, LABEL_ORB_2);
        tray.add(orb2);
        Button orb3 = kit.button(ID_TRAY_ORB_3, LABEL_ORB_3);
        tray.add(orb3);
        Button forward = kit.button(ID_TRAY_FORWARD, LABEL_FORWARD);
        tray.add(forward);
        Button back = kit.button(ID_TRAY_BACK, LABEL_BACK);
        tray.add(back);
        applyTrayIdentity(orb1, orb2, orb3, forward, back, model);
        kit.focusScope().add(orb1);
        kit.focusScope().add(orb2);
        kit.focusScope().add(orb3);
        kit.focusScope().add(forward);
        kit.focusScope().add(back);
        bottom.add(tray);

        HBox actions = kit.hbox(ID_ACTIONS);
        Button ready = kit.button(ID_READY, LABEL_READY);
        actions.add(ready);
        kit.focusScope().add(ready);
        Button fire = kit.button(ID_FIRE, LABEL_FIRE);
        actions.add(fire);
        kit.focusScope().add(fire);
        Button guess = kit.button(ID_GUESS, LABEL_GUESS);
        actions.add(guess);
        kit.focusScope().add(guess);
        Button cont = kit.button(ID_CONTINUE, LABEL_CONTINUE);
        actions.add(cont);
        kit.focusScope().add(cont);
        Button leave = kit.button(ID_LEAVE, LABEL_LEAVE).variation("ghost");
        actions.add(leave);
        kit.focusScope().add(leave);
        bottom.add(actions);
        kit.dock(bottom, Dock.BOTTOM);

        ChromeLeaves leaves =
                new ChromeLeaves(
                        top,
                        bottom,
                        status,
                        probe,
                        starter,
                        remaining,
                        deduction,
                        practice,
                        miss,
                        clock,
                        guesses,
                        linger,
                        history,
                        historyRows,
                        actions,
                        tray,
                        leave,
                        ready,
                        fire,
                        guess,
                        cont,
                        orb1,
                        orb2,
                        orb3,
                        forward,
                        back);
        apply(leaves, model);
        return leaves;
    }

    /** One Modal slot for Confirm Leave and the result body. Call once per retained chrome tree. */
    public static ModalLeaves buildModal(UiKit kit) {
        if (kit == null) {
            throw new NullPointerException("kit");
        }
        ModalOverlay modal = kit.modalOverlay(ID_LEAVE_CONFIRM);
        modal.dismissOnCancel(false);
        VBox leaveBody = kit.vbox(ID_LEAVE_CONFIRM_BODY);
        leaveBody.add(kit.label(ID_LEAVE_CONFIRM_TITLE, LABEL_LEAVE_MATCH));
        Label leaveCopy = kit.label(ID_LEAVE_CONFIRM_COPY, LABEL_LEAVE_CONFIRM_COPY).wrap(true);
        leaveBody.add(leaveCopy);
        HBox leaveRow = kit.hbox(ID_LEAVE_CONFIRM_ROW);
        Button stay = kit.button(ID_STAY, LABEL_STAY);
        Button leave = kit.button(ID_CONFIRM_LEAVE, LABEL_LEAVE).variation("ghost");
        leaveRow.add(stay);
        leaveRow.add(leave);
        leaveBody.add(leaveRow);
        modal.add(leaveBody);
        kit.focusScope().add(stay);
        kit.focusScope().add(leave);

        VBox resultBody = kit.vbox(ID_RESULT_BODY);
        Label title = kit.label(ID_RESULT_TITLE, LABEL_YOU_WIN);
        Label reason = kit.label(ID_RESULT_REASON, LABEL_CORRECT_GUESS);
        Label resultDeduction = kit.label(ID_RESULT_DEDUCTION, LABEL_DEDUCTION_BOARD);
        resultBody.add(title);
        resultBody.add(reason);
        resultBody.add(resultDeduction);
        HBox resultRow = kit.hbox(ID_RESULT_ROW);
        Button rematch = kit.button(ID_REMATCH, LABEL_REMATCH);
        Button hub = kit.button(ID_RESULT_HUB, LABEL_HUB).variation("ghost");
        resultRow.add(rematch);
        resultRow.add(hub);
        resultBody.add(resultRow);
        modal.add(resultBody);
        kit.focusScope().add(rematch);
        kit.focusScope().add(hub);

        leaveBody.visible(false);
        resultBody.visible(false);
        modal.visible(false);
        return new ModalLeaves(
                modal,
                leaveBody,
                leaveCopy,
                stay,
                leave,
                resultBody,
                title,
                reason,
                resultDeduction,
                rematch,
                hub);
    }

    /** One Modal slot for Confirm Leave. Call once per retained chrome tree. */
    public static ConfirmLeaves buildLeaveConfirm(UiKit kit) {
        ModalLeaves modal = buildModal(kit);
        return new ConfirmLeaves(modal.modal, modal.stay, modal.leave);
    }

    public static void applyModal(ModalLeaves leaves, Model model) {
        if (leaves == null || model == null) {
            throw new NullPointerException();
        }
        boolean result = model.resultOpen() && !model.leaveConfirmOpen;
        boolean confirm = model.leaveConfirmOpen && !result;
        leaves.leaveBody.visible(confirm);
        leaves.resultBody.visible(result);
        leaves.modal.visible(confirm || result);
        if (confirm) {
            leaves.leaveCopy.text(leaveConfirmCopy(model));
        }
        if (result) {
            leaves.title.text(model.resultTitle());
            leaves.reason.text(model.resultReason());
            leaves.resultDeduction.text(LABEL_DEDUCTION_BOARD);
            leaves.resultDeduction.visible(true);
        }
    }

    public static final class ConfirmLeaves {
        public final ModalOverlay modal;
        public final Button stay;
        public final Button leave;

        ConfirmLeaves(ModalOverlay modal, Button stay, Button leave) {
            this.modal = modal;
            this.stay = stay;
            this.leave = leave;
        }
    }

    public static final class ModalLeaves {
        public final ModalOverlay modal;
        public final VBox leaveBody;
        public final Label leaveCopy;
        public final Button stay;
        public final Button leave;
        public final VBox resultBody;
        public final Label title;
        public final Label reason;
        public final Label resultDeduction;
        public final Button rematch;
        public final Button hub;

        ModalLeaves(
                ModalOverlay modal,
                VBox leaveBody,
                Label leaveCopy,
                Button stay,
                Button leave,
                VBox resultBody,
                Label title,
                Label reason,
                Label resultDeduction,
                Button rematch,
                Button hub) {
            this.modal = modal;
            this.leaveBody = leaveBody;
            this.leaveCopy = leaveCopy;
            this.stay = stay;
            this.leave = leave;
            this.resultBody = resultBody;
            this.title = title;
            this.reason = reason;
            this.resultDeduction = resultDeduction;
            this.rematch = rematch;
            this.hub = hub;
        }
    }

    /** Updates HUD text, verb enabled state, and phase/tray visibility without rebuilding. */
    public static void apply(ChromeLeaves leaves, Model model) {
        if (leaves == null || model == null) {
            throw new NullPointerException();
        }
        leaves.status.text(model.phaseLine());
        boolean incoming = model.phase == PvpPresentation.UiPhase.INCOMING_FIRE;
        leaves.probe.text(LABEL_INCOMING_PROBE);
        leaves.probe.visible(incoming);
        leaves.starter.text(model.starterLine());
        leaves.starter.visible(!model.starterLine().isEmpty());
        boolean setup = model.phase == PvpPresentation.UiPhase.SETUP;
        boolean ownTurn = model.phase == PvpPresentation.UiPhase.OWN_TURN;
        boolean linger =
                model.phase == PvpPresentation.UiPhase.FIRE_RESULT
                        || model.phase == PvpPresentation.UiPhase.INCOMING_FIRE
                        || model.phase == PvpPresentation.UiPhase.AI_GUESS_LINGER;
        leaves.remaining.text(model.remainingLine());
        leaves.remaining.visible(setup && model.trayBoard != null);
        leaves.practice.text(PRACTICE_LABEL);
        leaves.practice.visible(model.practicePort != null);
        leaves.miss.text(model.missBanner());
        leaves.miss.visible(!model.missBanner().isEmpty());
        leaves.clock.text(model.clockLine());
        leaves.clock.visible(!model.clockLine().isEmpty());
        leaves.guesses.text(model.guessesLeftLine());
        leaves.guesses.visible(!model.guessesLeftLine().isEmpty());
        leaves.linger.text(model.lingerLine());
        leaves.linger.visible(!model.lingerLine().isEmpty());
        List<ObservedShot> shots = model.fireLog;
        boolean showHistory = !shots.isEmpty() && model.historyMode != HistoryMode.BLIND;
        leaves.history.visible(showHistory);
        for (int i = 0; i < leaves.historyRows.size(); i++) {
            HistoryRow row = leaves.historyRows.get(i);
            if (showHistory && i < shots.size()) {
                ObservedShot shot = shots.get(i);
                boolean absorb = shot.exitPort() == null;
                row.path.text(historyPath(shot));
                row.letter.text(historyLetter(model.palette, shot));
                row.path.visible(true);
                row.letter.visible(true);
                if (absorb) {
                    row.mark.visible(false);
                } else {
                    float[] rgba = model.palette.rgba(shot.colorMask());
                    row.mark.color(rgba[0], rgba[1], rgba[2], rgba[3]);
                    row.mark.visible(true);
                }
                row.box.visible(true);
            } else {
                row.path.text("");
                row.letter.text("");
                row.path.visible(false);
                row.letter.visible(false);
                row.mark.visible(false);
                row.box.visible(false);
            }
        }
        leaves.ready.visible(setup);
        leaves.ready.enabled(model.canReady);
        leaves.fire.visible(ownTurn);
        leaves.fire.enabled(model.canFire);
        leaves.guess.visible(ownTurn);
        leaves.guess.enabled(model.canGuess);
        leaves.cont.visible(linger);
        leaves.cont.enabled(linger);
        leaves.actions.visible(true);
        leaves.tray.visible(model.showTray);
        leaves.trayOrb1.visible(model.showTray);
        leaves.trayOrb2.visible(model.showTray);
        leaves.trayOrb3.visible(model.showTray);
        leaves.trayForward.visible(model.showTray);
        leaves.trayBack.visible(model.showTray);
        applyTrayIdentity(
                leaves.trayOrb1,
                leaves.trayOrb2,
                leaves.trayOrb3,
                leaves.trayForward,
                leaves.trayBack,
                model);
        boolean ended = model.phase == PvpPresentation.UiPhase.ENDED;
        leaves.deduction.text(LABEL_DEDUCTION_BOARD);
        leaves.deduction.visible(ended);
        leaves.leave.visible(!ended);
        if (ended) {
            leaves.actions.visible(false);
        }
    }

    static String leaveConfirmCopy(Model model) {
        if (model != null && model.phase == PvpPresentation.UiPhase.SETUP) {
            return LABEL_LEAVE_CONFIRM_SETUP_COPY;
        }
        return LABEL_LEAVE_CONFIRM_COPY;
    }

    static String historyPath(ObservedShot shot) {
        String exit = shot.exitPort() == null ? "ABSORB" : shot.exitPort().toString();
        return shot.entryPort() + " → " + exit;
    }

    static String historyLetter(OrbColorPalette palette, ObservedShot shot) {
        if (shot.exitPort() == null) {
            return LABEL_HISTORY_ABSORB;
        }
        String name = palette.label(shot.colorMask());
        if (name == null || name.isEmpty()) {
            return "";
        }
        return name.substring(0, 1).toUpperCase();
    }

    static String orbLabel(OrbColorPalette palette, int channel) {
        if (channel == 1 && palette != null && palette.id() == OrbColorPalette.Id.RED_GREEN_BLUE) {
            return LABEL_ORB_2_RGB;
        }
        if (channel == 0) {
            return LABEL_ORB_1;
        }
        if (channel == 1) {
            return LABEL_ORB_2;
        }
        return LABEL_ORB_3;
    }

    static String orbAccessibleName(OrbColorPalette palette, int channel) {
        if (channel == 1 && palette != null && palette.id() == OrbColorPalette.Id.RED_GREEN_BLUE) {
            return NAME_ORB_GREEN;
        }
        if (channel == 0) {
            return NAME_ORB_RED;
        }
        if (channel == 1) {
            return NAME_ORB_YELLOW;
        }
        return NAME_ORB_BLUE;
    }

    private static void applyTrayIdentity(
            Button orb1,
            Button orb2,
            Button orb3,
            Button forward,
            Button back,
            Model model) {
        OrbColorPalette palette = model.palette;
        paintOrb(orb1, palette, 0);
        paintOrb(orb2, palette, 1);
        paintOrb(orb3, palette, 2);
        paintMirror(forward, NAME_FORWARD);
        paintMirror(back, NAME_BACK);
        orb1.selected(model.traySelected == PieceType.ORB_1);
        orb2.selected(model.traySelected == PieceType.ORB_2);
        orb3.selected(model.traySelected == PieceType.ORB_3);
        forward.selected(model.traySelected == PieceType.FORWARD);
        back.selected(model.traySelected == PieceType.BACK);
    }

    private static void paintOrb(Button button, OrbColorPalette palette, int channel) {
        button.label(orbLabel(palette, channel));
        button.accessibleName(orbAccessibleName(palette, channel));
        button.icon(PrismatrixTheme.ALBEDO_ORB);
        float[] rgba = palette.channelRgba(channel);
        button.iconTint(rgba[0], rgba[1], rgba[2], rgba[3]);
    }

    private static void paintMirror(Button button, String accessibleName) {
        button.accessibleName(accessibleName);
        button.icon(PrismatrixTheme.ALBEDO_MIRROR);
        button.iconTint(MIRROR_TINT_R, MIRROR_TINT_G, MIRROR_TINT_B, MIRROR_TINT_A);
    }

    /** View-model for one chrome rebuild (phase, verbs, HUD readout). */
    public static final class Model {
        public final PvpPresentation.UiPhase phase;
        public final PlacementBoard trayBoard;
        public final FireObservation firerHud;
        public final List<ObservedShot> fireLog;
        public final Port practicePort;
        public final Integer practiceColorMask;
        public final boolean inputLocked;
        public final boolean canReady;
        public final boolean canFire;
        public final boolean canGuess;
        public final boolean showTray;
        public final OrbColorPalette palette;
        public final boolean leaveConfirmOpen;
        public final SeatId firstSeat;
        public final SeatId humanSeat;
        public final boolean guessMiss;
        public final HistoryMode historyMode;
        public final Integer guessesLeft;
        public final String clockLine;
        public final SeatId winner;
        public final EndReason endReason;
        public final PieceType traySelected;
        public final ForfeitClock forfeitClock;

        public Model(
                PvpPresentation.UiPhase phase,
                PlacementBoard trayBoard,
                FireObservation firerHud,
                List<ObservedShot> fireLog,
                Port practicePort,
                Integer practiceColorMask,
                boolean inputLocked,
                boolean canReady,
                boolean canFire,
                boolean canGuess,
                boolean showTray,
                OrbColorPalette palette) {
            this(
                    phase,
                    trayBoard,
                    firerHud,
                    fireLog,
                    practicePort,
                    practiceColorMask,
                    inputLocked,
                    canReady,
                    canFire,
                    canGuess,
                    showTray,
                    palette,
                    false);
        }

        public Model(
                PvpPresentation.UiPhase phase,
                PlacementBoard trayBoard,
                FireObservation firerHud,
                List<ObservedShot> fireLog,
                Port practicePort,
                Integer practiceColorMask,
                boolean inputLocked,
                boolean canReady,
                boolean canFire,
                boolean canGuess,
                boolean showTray,
                OrbColorPalette palette,
                boolean leaveConfirmOpen) {
            this(
                    phase,
                    trayBoard,
                    firerHud,
                    fireLog,
                    practicePort,
                    practiceColorMask,
                    inputLocked,
                    canReady,
                    canFire,
                    canGuess,
                    showTray,
                    palette,
                    leaveConfirmOpen,
                    null,
                    SeatId.A,
                    false,
                    HistoryMode.FULL);
        }

        public Model(
                PvpPresentation.UiPhase phase,
                PlacementBoard trayBoard,
                FireObservation firerHud,
                List<ObservedShot> fireLog,
                Port practicePort,
                Integer practiceColorMask,
                boolean inputLocked,
                boolean canReady,
                boolean canFire,
                boolean canGuess,
                boolean showTray,
                OrbColorPalette palette,
                boolean leaveConfirmOpen,
                SeatId firstSeat,
                SeatId humanSeat) {
            this(
                    phase,
                    trayBoard,
                    firerHud,
                    fireLog,
                    practicePort,
                    practiceColorMask,
                    inputLocked,
                    canReady,
                    canFire,
                    canGuess,
                    showTray,
                    palette,
                    leaveConfirmOpen,
                    firstSeat,
                    humanSeat,
                    false,
                    HistoryMode.FULL);
        }

        public Model(
                PvpPresentation.UiPhase phase,
                PlacementBoard trayBoard,
                FireObservation firerHud,
                List<ObservedShot> fireLog,
                Port practicePort,
                Integer practiceColorMask,
                boolean inputLocked,
                boolean canReady,
                boolean canFire,
                boolean canGuess,
                boolean showTray,
                OrbColorPalette palette,
                boolean leaveConfirmOpen,
                SeatId firstSeat,
                SeatId humanSeat,
                boolean guessMiss) {
            this(
                    phase,
                    trayBoard,
                    firerHud,
                    fireLog,
                    practicePort,
                    practiceColorMask,
                    inputLocked,
                    canReady,
                    canFire,
                    canGuess,
                    showTray,
                    palette,
                    leaveConfirmOpen,
                    firstSeat,
                    humanSeat,
                    guessMiss,
                    HistoryMode.FULL);
        }

        public Model(
                PvpPresentation.UiPhase phase,
                PlacementBoard trayBoard,
                FireObservation firerHud,
                List<ObservedShot> fireLog,
                Port practicePort,
                Integer practiceColorMask,
                boolean inputLocked,
                boolean canReady,
                boolean canFire,
                boolean canGuess,
                boolean showTray,
                OrbColorPalette palette,
                boolean leaveConfirmOpen,
                SeatId firstSeat,
                SeatId humanSeat,
                boolean guessMiss,
                HistoryMode historyMode) {
            this.phase = phase;
            this.trayBoard = trayBoard;
            this.firerHud = firerHud;
            this.fireLog = fireLog == null ? Collections.<ObservedShot>emptyList() : fireLog;
            this.practicePort = practicePort;
            this.practiceColorMask = practiceColorMask;
            this.inputLocked = inputLocked;
            this.canReady = canReady;
            this.canFire = canFire;
            this.canGuess = canGuess;
            this.showTray = showTray;
            this.palette = palette == null ? OrbColorPalette.defaultPalette() : palette;
            this.leaveConfirmOpen = leaveConfirmOpen;
            this.firstSeat = firstSeat;
            this.humanSeat = humanSeat == null ? SeatId.A : humanSeat;
            this.guessMiss = guessMiss;
            this.historyMode = historyMode == null ? HistoryMode.FULL : historyMode;
            this.guessesLeft = null;
            this.clockLine = "";
            this.winner = null;
            this.endReason = null;
            this.traySelected = null;
            this.forfeitClock = null;
        }

        public Model(
                PvpPresentation.UiPhase phase,
                PlacementBoard trayBoard,
                FireObservation firerHud,
                List<ObservedShot> fireLog,
                Port practicePort,
                Integer practiceColorMask,
                boolean inputLocked,
                boolean canReady,
                boolean canFire,
                boolean canGuess,
                boolean showTray,
                OrbColorPalette palette,
                boolean leaveConfirmOpen,
                SeatId firstSeat,
                SeatId humanSeat,
                boolean guessMiss,
                HistoryMode historyMode,
                Integer guessesLeft,
                String clockLine) {
            this.phase = phase;
            this.trayBoard = trayBoard;
            this.firerHud = firerHud;
            this.fireLog = fireLog == null ? Collections.<ObservedShot>emptyList() : fireLog;
            this.practicePort = practicePort;
            this.practiceColorMask = practiceColorMask;
            this.inputLocked = inputLocked;
            this.canReady = canReady;
            this.canFire = canFire;
            this.canGuess = canGuess;
            this.showTray = showTray;
            this.palette = palette == null ? OrbColorPalette.defaultPalette() : palette;
            this.leaveConfirmOpen = leaveConfirmOpen;
            this.firstSeat = firstSeat;
            this.humanSeat = humanSeat == null ? SeatId.A : humanSeat;
            this.guessMiss = guessMiss;
            this.historyMode = historyMode == null ? HistoryMode.FULL : historyMode;
            this.guessesLeft = guessesLeft;
            this.clockLine = clockLine == null ? "" : clockLine;
            this.winner = null;
            this.endReason = null;
            this.traySelected = null;
            this.forfeitClock = null;
        }

        public Model(
                PvpPresentation.UiPhase phase,
                PlacementBoard trayBoard,
                FireObservation firerHud,
                List<ObservedShot> fireLog,
                Port practicePort,
                Integer practiceColorMask,
                boolean inputLocked,
                boolean canReady,
                boolean canFire,
                boolean canGuess,
                boolean showTray,
                OrbColorPalette palette,
                boolean leaveConfirmOpen,
                SeatId firstSeat,
                SeatId humanSeat,
                boolean guessMiss,
                HistoryMode historyMode,
                Integer guessesLeft,
                String clockLine,
                SeatId winner,
                EndReason endReason) {
            this(
                    phase,
                    trayBoard,
                    firerHud,
                    fireLog,
                    practicePort,
                    practiceColorMask,
                    inputLocked,
                    canReady,
                    canFire,
                    canGuess,
                    showTray,
                    palette,
                    leaveConfirmOpen,
                    firstSeat,
                    humanSeat,
                    guessMiss,
                    historyMode,
                    guessesLeft,
                    clockLine,
                    winner,
                    endReason,
                    null,
                    null);
        }

        public Model(
                PvpPresentation.UiPhase phase,
                PlacementBoard trayBoard,
                FireObservation firerHud,
                List<ObservedShot> fireLog,
                Port practicePort,
                Integer practiceColorMask,
                boolean inputLocked,
                boolean canReady,
                boolean canFire,
                boolean canGuess,
                boolean showTray,
                OrbColorPalette palette,
                boolean leaveConfirmOpen,
                SeatId firstSeat,
                SeatId humanSeat,
                boolean guessMiss,
                HistoryMode historyMode,
                Integer guessesLeft,
                String clockLine,
                SeatId winner,
                EndReason endReason,
                PieceType traySelected,
                ForfeitClock forfeitClock) {
            this.phase = phase;
            this.trayBoard = trayBoard;
            this.firerHud = firerHud;
            this.fireLog = fireLog == null ? Collections.<ObservedShot>emptyList() : fireLog;
            this.practicePort = practicePort;
            this.practiceColorMask = practiceColorMask;
            this.inputLocked = inputLocked;
            this.canReady = canReady;
            this.canFire = canFire;
            this.canGuess = canGuess;
            this.showTray = showTray;
            this.palette = palette == null ? OrbColorPalette.defaultPalette() : palette;
            this.leaveConfirmOpen = leaveConfirmOpen;
            this.firstSeat = firstSeat;
            this.humanSeat = humanSeat == null ? SeatId.A : humanSeat;
            this.guessMiss = guessMiss;
            this.historyMode = historyMode == null ? HistoryMode.FULL : historyMode;
            this.guessesLeft = guessesLeft;
            this.clockLine = clockLine == null ? "" : clockLine;
            this.winner = winner;
            this.endReason = endReason;
            this.traySelected = traySelected;
            this.forfeitClock = forfeitClock;
        }

        public static Model forPresentation(
                PvpPresentation presentation,
                boolean canReady,
                boolean canFire,
                boolean canGuess,
                PlacementBoard trayBoard) {
            FireObservation hud = null;
            if (presentation.uiPhase() == PvpPresentation.UiPhase.FIRE_RESULT) {
                hud = presentation.lastFirerHud();
                if (hud != null && hud.visitedCells() != null) {
                    hud = null;
                }
            }
            Integer practiceColor =
                    presentation.selectedPort() != null && presentation.practiceColorMask() != null
                            ? presentation.practiceColorMask()
                            : null;
            List<ObservedShot> log =
                    presentation.kernelPhase() == MatchPhase.SETUP
                            ? Collections.<ObservedShot>emptyList()
                            : filterHistory(presentation.fireLog(), presentation.historyMode());
            boolean showTray =
                    presentation.uiPhase() == PvpPresentation.UiPhase.SETUP
                            || presentation.uiPhase() == PvpPresentation.UiPhase.OWN_TURN;
            return new Model(
                    presentation.uiPhase(),
                    trayBoard,
                    hud,
                    log,
                    presentation.selectedPort(),
                    practiceColor,
                    presentation.inputLocked(),
                    canReady,
                    canFire,
                    canGuess,
                    showTray,
                    presentation.colorPalette(),
                    presentation.leaveConfirmOpen(),
                    presentation.firstSeat(),
                    presentation.humanSeat(),
                    presentation.guessMissBanner(),
                    presentation.historyMode(),
                    presentation.guessesLeft(),
                    clockLineFor(presentation),
                    presentation.winner(),
                    presentation.endReason(),
                    presentation.selectedPiece(),
                    presentation.forfeitClock());
        }

        static String clockLineFor(PvpPresentation presentation) {
            if (presentation.kernelPhase() == MatchPhase.SETUP) {
                Float left = presentation.setupRemainingSeconds();
                if (left == null) {
                    return "";
                }
                return "Setup " + formatClock(left.floatValue());
            }
            if (presentation.kernelPhase() == MatchPhase.PLAYING) {
                Float left = presentation.matchRemainingSeconds();
                if (left == null) {
                    return "";
                }
                return "Match " + formatClock(left.floatValue());
            }
            return "";
        }

        static String formatClock(float seconds) {
            int total = Math.max(0, (int) Math.ceil(seconds));
            int minutes = total / 60;
            int rem = total % 60;
            return minutes + ":" + (rem < 10 ? "0" : "") + rem;
        }

        static List<ObservedShot> filterHistory(List<ObservedShot> log, HistoryMode mode) {
            if (log == null || log.isEmpty() || mode == HistoryMode.BLIND) {
                return Collections.<ObservedShot>emptyList();
            }
            if (mode == HistoryMode.LAST_3 && log.size() > 3) {
                return log.subList(log.size() - 3, log.size());
            }
            return log;
        }

        public String missBanner() {
            return guessMiss ? "Guess incorrect — turn lost" : "";
        }

        public String guessesLeftLine() {
            if (guessesLeft == null) {
                return "";
            }
            return "Guesses " + guessesLeft.intValue() + " left";
        }

        public String clockLine() {
            return clockLine;
        }

        public String phaseLine() {
            if (phase == PvpPresentation.UiPhase.SETUP) {
                return LABEL_PHASE_SETUP;
            }
            if (phase == PvpPresentation.UiPhase.OWN_TURN) {
                return LABEL_PHASE_OWN;
            }
            if (phase == PvpPresentation.UiPhase.FIRE_RESULT) {
                return LABEL_PHASE_FIRE;
            }
            if (phase == PvpPresentation.UiPhase.INCOMING_FIRE) {
                return LABEL_PHASE_INCOMING;
            }
            if (phase == PvpPresentation.UiPhase.AI_TURN) {
                return LABEL_PHASE_AI;
            }
            if (phase == PvpPresentation.UiPhase.AI_GUESS_LINGER) {
                return LABEL_PHASE_AI_GUESS;
            }
            if (phase == PvpPresentation.UiPhase.ENDED) {
                return LABEL_PHASE_ENDED;
            }
            return phase.name();
        }

        /** Human HUD history rows: entry, exit or ABSORB, and color. */
        public List<String> historyLines() {
            List<String> rows = new ArrayList<String>();
            for (int i = 0; i < fireLog.size(); i++) {
                ObservedShot shot = fireLog.get(i);
                String exit = shot.exitPort() == null ? "ABSORB" : shot.exitPort().toString();
                rows.add(
                        shot.entryPort()
                                + " → "
                                + exit
                                + " · "
                                + palette.label(shot.colorMask()));
            }
            return rows;
        }

        /** Linger readout for the shot just fired: entry, exit or ABSORB, and color. */
        public String lingerLine() {
            if (firerHud == null) {
                return "";
            }
            Port exit = firerHud.exitPort();
            String exitLabel = exit == null ? "ABSORB" : exit.toString();
            return firerHud.entryPort()
                    + " → "
                    + exitLabel
                    + " · "
                    + palette.label(firerHud.colorMask());
        }

        /** Who opened play after both Ready. Empty during SETUP. */
        public String starterLine() {
            if (firstSeat == null || phase == PvpPresentation.UiPhase.SETUP) {
                return "";
            }
            return firstSeat == humanSeat ? "You start" : "Opponent starts";
        }

        public String resultTitle() {
            if (!resultOpen() || winner == null) {
                return "";
            }
            return winner == humanSeat ? LABEL_YOU_WIN : LABEL_YOU_LOSE;
        }

        public String resultReason() {
            if (!resultOpen() || endReason == null) {
                return "";
            }
            if (endReason == EndReason.WIN) {
                return LABEL_CORRECT_GUESS;
            }
            if (forfeitClock == ForfeitClock.SETUP) {
                return LABEL_FORFEIT_SETUP_CLOCK;
            }
            if (forfeitClock == ForfeitClock.MATCH) {
                return LABEL_FORFEIT_MATCH_CLOCK;
            }
            return LABEL_FORFEIT;
        }

        public boolean resultOpen() {
            return phase == PvpPresentation.UiPhase.ENDED;
        }

        public String statusLine() {
            StringBuilder sb = new StringBuilder();
            sb.append("PvP: ").append(phase.name());
            sb.append("  ").append(palette.shortLabel());
            String starter = starterLine();
            if (!starter.isEmpty()) {
                sb.append("  ").append(starter);
            }
            if (phase == PvpPresentation.UiPhase.FIRE_RESULT) {
                sb.append(" — Your Fire");
            } else if (phase == PvpPresentation.UiPhase.INCOMING_FIRE) {
                sb.append(" — Incoming Fire");
            } else if (inputLocked) {
                sb.append(" — Input locked");
            }
            if (phase == PvpPresentation.UiPhase.SETUP && trayBoard != null) {
                sb.append("  ").append(remainingLine());
            }
            if (firerHud != null) {
                Port exit = firerHud.exitPort();
                String exitLabel = exit == null ? "ABSORB" : exit.toString();
                sb.append("  Fire ")
                        .append(firerHud.entryPort())
                        .append("->")
                        .append(exitLabel)
                        .append(" ")
                        .append(palette.label(firerHud.colorMask()));
            }
            if (practicePort != null) {
                sb.append("  ").append(practiceLabel());
            }
            if (!fireLog.isEmpty() && historyMode != HistoryMode.BLIND) {
                ObservedShot last = fireLog.get(fireLog.size() - 1);
                sb.append("  Last ")
                        .append(last.entryPort())
                        .append("->")
                        .append(last.exitPort() == null ? "ABSORB" : last.exitPort());
            }
            String line = sb.toString();
            return line.isEmpty() ? HUD_STATUS_PLACEHOLDER : line;
        }

        /** Remaining Classic inventory for SETUP chrome. Empty outside setup. */
        public String remainingLine() {
            if (phase != PvpPresentation.UiPhase.SETUP || trayBoard == null) {
                return "";
            }
            return "Orbs "
                    + trayBoard.remainingOrbs()
                    + " left · Mirrors "
                    + trayBoard.remainingMirrors()
                    + " left";
        }

        /** Local Practice copy while a preview beam is showing; empty otherwise. */
        public String practiceLabel() {
            if (practicePort == null) {
                return "";
            }
            return PRACTICE_LABEL;
        }
    }

    public static final class ChromeLeaves {
        public final VBox top;
        public final VBox bottom;
        public final Label status;
        public final Label probe;
        public final Label starter;
        public final Label remaining;
        public final Label deduction;
        public final Label practice;
        public final Label miss;
        public final Label clock;
        public final Label guesses;
        public final Label linger;
        public final Scroll history;
        public final List<HistoryRow> historyRows;
        public final HBox actions;
        public final Grid tray;
        public final Button leave;
        public final Button ready;
        public final Button fire;
        public final Button guess;
        public final Button cont;
        public final Button trayOrb1;
        public final Button trayOrb2;
        public final Button trayOrb3;
        public final Button trayForward;
        public final Button trayBack;

        ChromeLeaves(
                VBox top,
                VBox bottom,
                Label status,
                Label probe,
                Label starter,
                Label remaining,
                Label deduction,
                Label practice,
                Label miss,
                Label clock,
                Label guesses,
                Label linger,
                Scroll history,
                List<HistoryRow> historyRows,
                HBox actions,
                Grid tray,
                Button leave,
                Button ready,
                Button fire,
                Button guess,
                Button cont,
                Button trayOrb1,
                Button trayOrb2,
                Button trayOrb3,
                Button trayForward,
                Button trayBack) {
            this.top = top;
            this.bottom = bottom;
            this.status = status;
            this.probe = probe;
            this.starter = starter;
            this.remaining = remaining;
            this.deduction = deduction;
            this.practice = practice;
            this.miss = miss;
            this.clock = clock;
            this.guesses = guesses;
            this.linger = linger;
            this.history = history;
            this.historyRows = historyRows;
            this.actions = actions;
            this.tray = tray;
            this.leave = leave;
            this.ready = ready;
            this.fire = fire;
            this.guess = guess;
            this.cont = cont;
            this.trayOrb1 = trayOrb1;
            this.trayOrb2 = trayOrb2;
            this.trayOrb3 = trayOrb3;
            this.trayForward = trayForward;
            this.trayBack = trayBack;
        }
    }

    /** Retained Full / Last 3 history row: path, letter, and circular color mark. */
    public static final class HistoryRow {
        public final HBox box;
        public final Label path;
        public final Label letter;
        public final ColorRect mark;

        HistoryRow(HBox box, Label path, Label letter, ColorRect mark) {
            this.box = box;
            this.path = path;
            this.letter = letter;
            this.mark = mark;
        }
    }
}
