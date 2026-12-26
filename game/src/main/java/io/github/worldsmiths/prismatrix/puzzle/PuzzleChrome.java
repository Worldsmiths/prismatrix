package io.github.worldsmiths.prismatrix.puzzle;

import io.github.worldsmiths.core.ui.Button;
import io.github.worldsmiths.core.EngineException;
import io.github.worldsmiths.core.ui.FakeUiKit;
import io.github.worldsmiths.core.ui.HBox;
import io.github.worldsmiths.core.ui.Label;
import io.github.worldsmiths.core.ui.UiKit;
import io.github.worldsmiths.prismatrix.PrismatrixTheme;
import io.github.worldsmiths.core.ui.VBox;
import io.github.worldsmiths.prismatrix.optics.OrbColorPalette;
import io.github.worldsmiths.prismatrix.optics.PieceType;
import java.util.ArrayList;
import java.util.List;

/** Pure UiKit builder for puzzle play chrome (tray glyphs, HUD labels, Verify). */
public final class PuzzleChrome {

    public static final String ID_ROOT = "puzzle-chrome-root";
    public static final String ID_TRAY = "puzzle-tray";
    public static final String ID_TRAY_FORWARD = "puzzle-tray-forward";
    public static final String ID_TRAY_BACK = "puzzle-tray-back";
    public static final String ID_TRAY_ORB_1 = "puzzle-tray-orb-1";
    public static final String ID_TRAY_ORB_2 = "puzzle-tray-orb-2";
    public static final String ID_TRAY_ORB_3 = "puzzle-tray-orb-3";
    public static final String ID_VERIFY = "puzzle-verify";
    public static final String ID_LEAVE = "puzzle-leave";
    public static final String ID_HUD_REMAINING = "puzzle-hud-remaining";
    public static final String ID_HUD_GOALS_HEADER = "puzzle-hud-goals-header";
    public static final String ID_HUD_VERIFY_STATUS = "puzzle-hud-verify-status";

    public static final String LABEL_TRAY_FORWARD = "/";
    public static final String LABEL_TRAY_BACK = "\\";
    public static final String LABEL_TRAY_ORB_1 = "O1";
    public static final String LABEL_TRAY_ORB_2 = "O2";
    public static final String LABEL_TRAY_ORB_3 = "O3";
    public static final String LABEL_VERIFY = "Verify";
    public static final String LABEL_LEAVE = "Back";

    static final float MARGIN = io.github.worldsmiths.prismatrix.PlayMetrics.CHROME_MARGIN;

    private PuzzleChrome() {}

    /**
     * Builds puzzle chrome into {@code kit}. Tray orb buttons appear only when the level budget
     * includes that channel.
     */
    public static ChromeLeaves build(
            UiKit kit,
            PuzzleMode puzzle,
            PieceType selected,
            VerifyResult lastVerify,
            OrbColorPalette palette) {
        if (kit == null) {
            throw new NullPointerException("kit");
        }
        if (puzzle == null) {
            throw new NullPointerException("puzzle");
        }
        kit.setTheme(PrismatrixTheme.restyle());

        VBox root = kit.vbox(ID_ROOT);
        Label remaining = kit.label(ID_HUD_REMAINING, remainingText(puzzle));
        Label goalsHeader = kit.label(ID_HUD_GOALS_HEADER, goalsHeaderText(puzzle));
        root.add(remaining);
        root.add(goalsHeader);
        List<Label> goalLines = new ArrayList<Label>();
        for (GoalDefinition goal : puzzle.goals()) {
            String gid = "puzzle-hud-goal-" + goal.entryPort();
            Label line =
                    kit.label(
                            gid,
                            goal.entryPort()
                                    + " -> "
                                    + goal.exitPort()
                                    + " mask="
                                    + goal.colorMask());
            goalLines.add(line);
            root.add(line);
        }
        Label verifyStatus =
                kit.label(ID_HUD_VERIFY_STATUS, verifyStatusText(puzzle, lastVerify));
        root.add(verifyStatus);

        Button leave = kit.button(ID_LEAVE, LABEL_LEAVE);
        root.add(leave);

        Button verify = kit.button(ID_VERIFY, LABEL_VERIFY);
        verify.enabled(puzzle.canVerify());
        root.add(verify);

        HBox tray = kit.hbox(ID_TRAY);
        Button forward = kit.button(ID_TRAY_FORWARD, LABEL_TRAY_FORWARD);
        Button back = kit.button(ID_TRAY_BACK, LABEL_TRAY_BACK);
        forward.enabled(selected != PieceType.FORWARD);
        back.enabled(selected != PieceType.BACK);
        tray.add(forward);
        tray.add(back);

        Button orb1 = null;
        Button orb2 = null;
        Button orb3 = null;
        if (puzzle.level().orb1() > 0) {
            orb1 = kit.button(ID_TRAY_ORB_1, LABEL_TRAY_ORB_1);
            orb1.enabled(selected != PieceType.ORB_1);
            tray.add(orb1);
        }
        if (puzzle.level().orb2() > 0) {
            orb2 = kit.button(ID_TRAY_ORB_2, LABEL_TRAY_ORB_2);
            orb2.enabled(selected != PieceType.ORB_2);
            tray.add(orb2);
        }
        if (puzzle.level().orb3() > 0) {
            orb3 = kit.button(ID_TRAY_ORB_3, LABEL_TRAY_ORB_3);
            orb3.enabled(selected != PieceType.ORB_3);
            tray.add(orb3);
        }
        root.add(tray);

        kit.focusScope().add(leave);
        kit.focusScope().add(forward);
        kit.focusScope().add(back);
        if (orb1 != null) {
            kit.focusScope().add(orb1);
        }
        if (orb2 != null) {
            kit.focusScope().add(orb2);
        }
        if (orb3 != null) {
            kit.focusScope().add(orb3);
        }
        kit.focusScope().add(verify);

        return new ChromeLeaves(leave, forward, back, orb1, orb2, orb3, verify);
    }

    /** Map an activated UiKit leaf id to tray selection, Verify, or none. */
    /** Seeds {@link FakeUiKit} measure advances required for {@link #build} label text. */
    public static void seedFakeMeasures(
            FakeUiKit kit, PuzzleMode puzzle, VerifyResult lastVerify) {
        if (kit == null || puzzle == null) {
            throw new NullPointerException();
        }
        seedMeasureOnce(kit, LABEL_VERIFY, 48f);
        seedMeasureOnce(kit, LABEL_LEAVE, 32f);
        seedMeasureOnce(kit, LABEL_TRAY_FORWARD, 16f);
        seedMeasureOnce(kit, LABEL_TRAY_BACK, 16f);
        seedMeasureOnce(kit, LABEL_TRAY_ORB_1, 16f);
        seedMeasureOnce(kit, LABEL_TRAY_ORB_2, 16f);
        seedMeasureOnce(kit, LABEL_TRAY_ORB_3, 16f);
        try {
            kit.seedMeasureLineHeight(20f);
        } catch (EngineException ignored) {
            // already seeded
        }
        seedMeasureOnce(kit, remainingText(puzzle), 220f);
        seedMeasureOnce(kit, goalsHeaderText(puzzle), 64f);
        seedMeasureOnce(kit, verifyStatusText(puzzle, lastVerify), 220f);
        for (GoalDefinition goal : puzzle.goals()) {
            String line =
                    goal.entryPort()
                            + " -> "
                            + goal.exitPort()
                            + " mask="
                            + goal.colorMask();
            seedMeasureOnce(kit, line, 160f);
        }
    }

    private static void seedMeasureOnce(FakeUiKit kit, String text, float advance) {
        try {
            kit.seedMeasureAdvance(text, advance);
        } catch (EngineException ignored) {
            // duplicate seed ok across rebuilds
        }
    }

    public static ChromeAction actionForId(String id) {
        if (id == null) {
            return ChromeAction.NONE;
        }
        switch (id) {
            case ID_TRAY_FORWARD:
                return ChromeAction.SELECT_FORWARD;
            case ID_TRAY_BACK:
                return ChromeAction.SELECT_BACK;
            case ID_TRAY_ORB_1:
                return ChromeAction.SELECT_ORB_1;
            case ID_TRAY_ORB_2:
                return ChromeAction.SELECT_ORB_2;
            case ID_TRAY_ORB_3:
                return ChromeAction.SELECT_ORB_3;
            case ID_VERIFY:
                return ChromeAction.VERIFY;
            case ID_LEAVE:
                return ChromeAction.LEAVE;
            default:
                return ChromeAction.NONE;
        }
    }

    public enum ChromeAction {
        NONE,
        SELECT_FORWARD,
        SELECT_BACK,
        SELECT_ORB_1,
        SELECT_ORB_2,
        SELECT_ORB_3,
        VERIFY,
        LEAVE
    }

    public static final class ChromeLeaves {
        public final Button leave;
        public final Button forward;
        public final Button back;
        public final Button orb1;
        public final Button orb2;
        public final Button orb3;
        public final Button verify;

        ChromeLeaves(
                Button leave,
                Button forward,
                Button back,
                Button orb1,
                Button orb2,
                Button orb3,
                Button verify) {
            this.leave = leave;
            this.forward = forward;
            this.back = back;
            this.orb1 = orb1;
            this.orb2 = orb2;
            this.orb3 = orb3;
            this.verify = verify;
        }
    }

    private static String remainingText(PuzzleMode puzzle) {
        StringBuilder sb = new StringBuilder();
        sb.append("Remaining: ")
                .append(puzzle.remainingMirrors())
                .append(" / ")
                .append(puzzle.mirrorBudget())
                .append(" mirrors");
        if (puzzle.level().orb1() > 0
                || puzzle.level().orb2() > 0
                || puzzle.level().orb3() > 0) {
            sb.append(" | orbs ")
                    .append(puzzle.remainingOrb(PieceType.ORB_1))
                    .append("/")
                    .append(puzzle.remainingOrb(PieceType.ORB_2))
                    .append("/")
                    .append(puzzle.remainingOrb(PieceType.ORB_3));
        }
        return sb.toString();
    }

    private static String goalsHeaderText(PuzzleMode puzzle) {
        return "Goals: " + puzzle.goals().size();
    }

    private static String verifyStatusText(PuzzleMode puzzle, VerifyResult lastVerify) {
        if (!puzzle.canVerify()) {
            return "Verify: disabled (spend inventory)";
        }
        if (lastVerify == null) {
            return "Verify: ready (ENTER / V / tap)";
        }
        if (lastVerify.isOk()) {
            return "Verify: OK";
        }
        if (lastVerify.isRefused()) {
            return "Verify: disabled (spend inventory)";
        }
        return "Verify: FAIL";
    }
}