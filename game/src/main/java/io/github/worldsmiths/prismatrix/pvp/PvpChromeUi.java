package io.github.worldsmiths.prismatrix.pvp;

import io.github.worldsmiths.core.ui.Button;
import io.github.worldsmiths.core.ui.HBox;
import io.github.worldsmiths.core.ui.Panel;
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
    public static final String ID_HUD_PANEL = "pvp-hud-panel";
    public static final String ID_HUD_STATUS = "pvp-hud-status";
    public static final String ID_ACTIONS = "pvp-actions";
    public static final String ID_TRAY = "pvp-tray";

    public static final String ID_READY = "pvp-ready";
    public static final String ID_FIRE = "pvp-fire";
    public static final String ID_GUESS = "pvp-guess";
    public static final String ID_TRAY_ORB_1 = "pvp-tray-orb-1";
    public static final String ID_TRAY_ORB_2 = "pvp-tray-orb-2";
    public static final String ID_TRAY_ORB_3 = "pvp-tray-orb-3";
    public static final String ID_TRAY_FORWARD = "pvp-tray-forward";
    public static final String ID_TRAY_BACK = "pvp-tray-back";

    public static final String LABEL_READY = "Ready";
    public static final String LABEL_FIRE = "Fire";
    public static final String LABEL_GUESS = "Guess";
    public static final String LABEL_ORB_1 = "1";
    public static final String LABEL_ORB_2 = "2";
    public static final String LABEL_ORB_3 = "3";
    public static final String LABEL_FORWARD = "/";
    public static final String LABEL_BACK = "\\";
    /** Seeded in Fake tests; production HUD uses {@link Model#statusLine()}. */
    public static final String HUD_STATUS_PLACEHOLDER = "PvP status";

    private PvpChromeUi() {}

    public static ChromeLeaves build(UiKit kit, Model model) {
        if (kit == null) {
            throw new NullPointerException("kit");
        }
        if (model == null) {
            throw new NullPointerException("model");
        }
        kit.setTheme(Theme.defaults());
        Panel hud = kit.panel(ID_HUD_PANEL);
        // Short fixed band for layout measure; detailed readout stays on board phase / logs.
        hud.label(ID_HUD_STATUS, HUD_STATUS_PLACEHOLDER);

        VBox root = kit.vbox(ID_ROOT);
        HBox actions = kit.hbox(ID_ACTIONS);
        Button ready = null;
        Button fire = null;
        Button guess = null;

        boolean setup = model.phase == PvpPresentation.UiPhase.SETUP;
        boolean ownTurn = model.phase == PvpPresentation.UiPhase.OWN_TURN;

        if (setup) {
            ready = kit.button(ID_READY, LABEL_READY);
            ready.enabled(model.canReady);
            actions.add(ready);
            kit.focusScope().add(ready);
        }
        if (ownTurn) {
            fire = kit.button(ID_FIRE, LABEL_FIRE);
            fire.enabled(model.canFire);
            actions.add(fire);
            guess = kit.button(ID_GUESS, LABEL_GUESS);
            guess.enabled(model.canGuess);
            actions.add(guess);
            kit.focusScope().add(fire);
            kit.focusScope().add(guess);
        }

        Button orb1 = null;
        Button orb2 = null;
        Button orb3 = null;
        Button forward = null;
        Button back = null;
        if (model.showTray) {
            HBox tray = kit.hbox(ID_TRAY);
            orb1 = kit.button(ID_TRAY_ORB_1, LABEL_ORB_1);
            tray.add(orb1);
            orb2 = kit.button(ID_TRAY_ORB_2, LABEL_ORB_2);
            tray.add(orb2);
            orb3 = kit.button(ID_TRAY_ORB_3, LABEL_ORB_3);
            tray.add(orb3);
            forward = kit.button(ID_TRAY_FORWARD, LABEL_FORWARD);
            tray.add(forward);
            back = kit.button(ID_TRAY_BACK, LABEL_BACK);
            tray.add(back);
            kit.focusScope().add(orb1);
            kit.focusScope().add(orb2);
            kit.focusScope().add(orb3);
            kit.focusScope().add(forward);
            kit.focusScope().add(back);
            if (setup || ownTurn) {
                root.add(actions);
            }
            root.add(tray);
        } else if (setup || ownTurn) {
            root.add(actions);
        }

        return new ChromeLeaves(ready, fire, guess, orb1, orb2, orb3, forward, back);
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
                    presentation.colorPalette());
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
                sb.append("  Orbs:")
                        .append(trayBoard.remainingOrbs())
                        .append(" Mirrors:")
                        .append(trayBoard.remainingMirrors());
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
                sb.append("  Practice ").append(practicePort);
                if (practiceColorMask != null) {
                    sb.append(" ").append(palette.label(practiceColorMask.intValue()));
                }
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
    }

    public static final class ChromeLeaves {
        public final Button ready;
        public final Button fire;
        public final Button guess;
        public final Button trayOrb1;
        public final Button trayOrb2;
        public final Button trayOrb3;
        public final Button trayForward;
        public final Button trayBack;

        ChromeLeaves(
                Button ready,
                Button fire,
                Button guess,
                Button trayOrb1,
                Button trayOrb2,
                Button trayOrb3,
                Button trayForward,
                Button trayBack) {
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