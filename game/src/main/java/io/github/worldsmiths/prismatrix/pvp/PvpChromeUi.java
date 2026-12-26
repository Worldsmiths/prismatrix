package io.github.worldsmiths.prismatrix.pvp;

import io.github.worldsmiths.core.EngineException;
import io.github.worldsmiths.core.ui.Button;
import io.github.worldsmiths.core.ui.FakeUiKit;
import io.github.worldsmiths.core.ui.HBox;
import io.github.worldsmiths.core.ui.Label;
import io.github.worldsmiths.core.ui.ModalOverlay;
import io.github.worldsmiths.core.ui.Theme;
import io.github.worldsmiths.core.ui.UiKit;
import io.github.worldsmiths.core.ui.VBox;
import io.github.worldsmiths.prismatrix.optics.OrbColorPalette;
import io.github.worldsmiths.prismatrix.optics.Port;
import io.github.worldsmiths.prismatrix.puzzle.PlacementBoard;
import java.util.Collections;
import java.util.List;

/** Pure UiKit builder for PvP vs AI play chrome (tray, Ready / Fire / Guess, compact HUD). */
public final class PvpChromeUi {

    public static final String ID_ROOT = "pvp-chrome-root";
    public static final String ID_HUD_STATUS = "pvp-hud-status";
    public static final String ID_HUD_REMAINING = "pvp-hud-remaining";
    public static final String ID_HUD_PRACTICE = "pvp-hud-practice";
    public static final String ID_ACTIONS = "pvp-actions";
    public static final String ID_TRAY = "pvp-tray";

    public static final String ID_READY = "pvp-ready";
    public static final String ID_FIRE = "pvp-fire";
    public static final String ID_GUESS = "pvp-guess";
    public static final String ID_LEAVE = "pvp-leave";
    public static final String ID_LEAVE_CONFIRM = "pvp-leave-confirm";
    public static final String ID_LEAVE_CONFIRM_BODY = "pvp-leave-confirm-body";
    public static final String ID_LEAVE_CONFIRM_TITLE = "pvp-leave-confirm-title";
    public static final String ID_LEAVE_CONFIRM_COPY = "pvp-leave-confirm-copy";
    public static final String ID_LEAVE_CONFIRM_ROW = "pvp-leave-confirm-row";
    public static final String ID_STAY = "pvp-stay";
    public static final String ID_CONFIRM_LEAVE = "pvp-confirm-leave";
    public static final String ID_TRAY_ORB_1 = "pvp-tray-orb-1";
    public static final String ID_TRAY_ORB_2 = "pvp-tray-orb-2";
    public static final String ID_TRAY_ORB_3 = "pvp-tray-orb-3";
    public static final String ID_TRAY_FORWARD = "pvp-tray-forward";
    public static final String ID_TRAY_BACK = "pvp-tray-back";

    public static final String LABEL_READY = "Ready";
    public static final String LABEL_FIRE = "Fire";
    public static final String LABEL_GUESS = "Guess";
    public static final String LABEL_LEAVE = "Leave";
    public static final String LABEL_STAY = "Stay";
    public static final String LABEL_LEAVE_MATCH = "Leave match?";
    public static final String LABEL_LEAVE_CONFIRM_COPY =
            "This abandons placement. The opponent board stays hidden.";
    public static final String LABEL_ORB_1 = "1";
    public static final String LABEL_ORB_2 = "2";
    public static final String LABEL_ORB_3 = "3";
    public static final String LABEL_FORWARD = "/";
    public static final String LABEL_BACK = "\\";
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
        seedMeasureOnce(kit, LABEL_STAY, 40f);
        seedMeasureOnce(kit, LABEL_LEAVE_MATCH, 96f);
        seedMeasureOnce(kit, LABEL_LEAVE_CONFIRM_COPY, 280f);
        seedMeasureOnce(kit, LABEL_ORB_1, 16f);
        seedMeasureOnce(kit, LABEL_ORB_2, 16f);
        seedMeasureOnce(kit, LABEL_ORB_3, 16f);
        seedMeasureOnce(kit, LABEL_FORWARD, 16f);
        seedMeasureOnce(kit, LABEL_BACK, 16f);
        seedMeasureOnce(kit, HUD_STATUS_PLACEHOLDER, 120f);
        seedMeasureOnce(kit, REMAINING_PLACEHOLDER, 180f);
        seedMeasureOnce(kit, PRACTICE_LABEL, 160f);
        String status = model.statusLine();
        seedMeasureOnce(kit, status, Math.max(120f, status.length() * 6f));
        String remaining = model.remainingLine();
        seedMeasureOnce(kit, remaining, Math.max(120f, remaining.length() * 6f));
        try {
            kit.seedMeasureLineHeight(20f);
        } catch (EngineException ignored) {
            // already seeded
        }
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
        kit.setTheme(Theme.defaults());
        // Status rides in the same bottom-anchored VBox as Ready/tray (not a top Panel root that
        // would sit over the board ports). The tree is retained; later frames call apply().
        VBox root = kit.vbox(ID_ROOT);
        Label status = kit.label(ID_HUD_STATUS, model.statusLine());
        root.add(status);
        Label remaining = kit.label(ID_HUD_REMAINING, model.remainingLine());
        root.add(remaining);
        Label practice = kit.label(ID_HUD_PRACTICE, PRACTICE_LABEL);
        root.add(practice);

        Button leave = kit.button(ID_LEAVE, LABEL_LEAVE);
        root.add(leave);
        kit.focusScope().add(leave);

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
        root.add(actions);

        HBox tray = kit.hbox(ID_TRAY);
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
        kit.focusScope().add(orb1);
        kit.focusScope().add(orb2);
        kit.focusScope().add(orb3);
        kit.focusScope().add(forward);
        kit.focusScope().add(back);
        root.add(tray);

        ChromeLeaves leaves =
                new ChromeLeaves(
                        status,
                        remaining,
                        practice,
                        actions,
                        tray,
                        leave,
                        ready,
                        fire,
                        guess,
                        orb1,
                        orb2,
                        orb3,
                        forward,
                        back);
        apply(leaves, model);
        return leaves;
    }

    /** One Modal slot for Confirm Leave. Call once per retained chrome tree. */
    public static ConfirmLeaves buildLeaveConfirm(UiKit kit) {
        if (kit == null) {
            throw new NullPointerException("kit");
        }
        ModalOverlay modal = kit.modalOverlay(ID_LEAVE_CONFIRM);
        modal.dismissOnCancel(false);
        VBox body = kit.vbox(ID_LEAVE_CONFIRM_BODY);
        body.add(kit.label(ID_LEAVE_CONFIRM_TITLE, LABEL_LEAVE_MATCH));
        body.add(kit.label(ID_LEAVE_CONFIRM_COPY, LABEL_LEAVE_CONFIRM_COPY));
        HBox row = kit.hbox(ID_LEAVE_CONFIRM_ROW);
        Button stay = kit.button(ID_STAY, LABEL_STAY);
        Button leave = kit.button(ID_CONFIRM_LEAVE, LABEL_LEAVE);
        row.add(stay);
        row.add(leave);
        body.add(row);
        modal.add(body);
        kit.focusScope().add(stay);
        kit.focusScope().add(leave);
        modal.visible(false);
        return new ConfirmLeaves(modal, stay, leave);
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

    /** Updates HUD text, verb enabled state, and phase/tray visibility without rebuilding. */
    public static void apply(ChromeLeaves leaves, Model model) {
        if (leaves == null || model == null) {
            throw new NullPointerException();
        }
        leaves.status.text(model.statusLine());
        boolean setup = model.phase == PvpPresentation.UiPhase.SETUP;
        boolean ownTurn = model.phase == PvpPresentation.UiPhase.OWN_TURN;
        leaves.remaining.text(model.remainingLine());
        leaves.remaining.visible(setup && model.trayBoard != null);
        leaves.practice.visible(model.practicePort != null);
        leaves.ready.visible(setup);
        leaves.ready.enabled(model.canReady);
        leaves.fire.visible(ownTurn);
        leaves.fire.enabled(model.canFire);
        leaves.guess.visible(ownTurn);
        leaves.guess.enabled(model.canGuess);
        leaves.actions.visible(setup || ownTurn);
        leaves.tray.visible(model.showTray);
        leaves.trayOrb1.visible(model.showTray);
        leaves.trayOrb2.visible(model.showTray);
        leaves.trayOrb3.visible(model.showTray);
        leaves.trayForward.visible(model.showTray);
        leaves.trayBack.visible(model.showTray);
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
        }

        public static Model forPresentation(
                PvpPresentation presentation,
                boolean canReady,
                boolean canFire,
                boolean canGuess,
                PlacementBoard trayBoard) {
            FireObservation hud = presentation.lastFirerHud();
            if (hud != null && hud.visitedCells() != null) {
                hud = null;
            }
            Integer practiceColor =
                    presentation.selectedPort() != null && presentation.practiceColorMask() != null
                            ? presentation.practiceColorMask()
                            : null;
            List<ObservedShot> log =
                    presentation.kernelPhase() == MatchPhase.SETUP
                            ? Collections.<ObservedShot>emptyList()
                            : presentation.fireLog();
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
                    presentation.leaveConfirmOpen());
        }

        public String statusLine() {
            StringBuilder sb = new StringBuilder();
            sb.append("PvP: ").append(phase.name());
            sb.append("  ").append(palette.shortLabel());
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
            if (!fireLog.isEmpty()) {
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
        public final Label status;
        public final Label remaining;
        public final Label practice;
        public final HBox actions;
        public final HBox tray;
        public final Button leave;
        public final Button ready;
        public final Button fire;
        public final Button guess;
        public final Button trayOrb1;
        public final Button trayOrb2;
        public final Button trayOrb3;
        public final Button trayForward;
        public final Button trayBack;

        ChromeLeaves(
                Label status,
                Label remaining,
                Label practice,
                HBox actions,
                HBox tray,
                Button leave,
                Button ready,
                Button fire,
                Button guess,
                Button trayOrb1,
                Button trayOrb2,
                Button trayOrb3,
                Button trayForward,
                Button trayBack) {
            this.status = status;
            this.remaining = remaining;
            this.practice = practice;
            this.actions = actions;
            this.tray = tray;
            this.leave = leave;
            this.ready = ready;
            this.fire = fire;
            this.guess = guess;
            this.trayOrb1 = trayOrb1;
            this.trayOrb2 = trayOrb2;
            this.trayOrb3 = trayOrb3;
            this.trayForward = trayForward;
            this.trayBack = trayBack;
        }
    }
}
