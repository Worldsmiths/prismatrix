package io.github.worldsmiths.prismatrix.menu;

import io.github.worldsmiths.core.Draw2D;
import io.github.worldsmiths.core.Font;
import io.github.worldsmiths.core.Localization;
import io.github.worldsmiths.core.Save;
import io.github.worldsmiths.core.ui.Focusable;
import io.github.worldsmiths.core.ui.Insets;
import io.github.worldsmiths.core.ui.UiBounds;
import io.github.worldsmiths.core.ui.UiHit;
import io.github.worldsmiths.core.ui.UiKit;
import io.github.worldsmiths.core.ui.UiNode;
import io.github.worldsmiths.prismatrix.PlayMetrics;
import io.github.worldsmiths.prismatrix.optics.OrbColorPalette;
import io.github.worldsmiths.prismatrix.pvp.MatchDraft;
import java.util.HashMap;
import java.util.Map;

/**
 * Thin game-owned menu controller: viewport, clear/rebuild by phase, hit/focus helpers.
 * Builders stay pure; game owns when to clear and which phase is active.
 */
public final class MenuUiController {

    private final UiKit kit;
    private final Font measureFont;
    private final Map<String, UiNode> controlsById = new HashMap<String, UiNode>();
    private AppSettings.SettingsLeaves settingsLeaves;
    private MatchSettings.MatchLeaves matchLeaves;
    private int viewportWidth = 800;
    private int viewportHeight = 600;
    private Insets viewportInsets = Insets.ZERO;

    public MenuUiController(UiKit kit, Font measureFont) {
        if (kit == null) {
            throw new NullPointerException("kit");
        }
        if (measureFont == null) {
            throw new NullPointerException("measureFont");
        }
        this.kit = kit;
        this.measureFont = measureFont;
    }

    public void setViewport(int width, int height) {
        setViewport(width, height, viewportInsets);
    }

    public void setViewport(int width, int height, Insets hostInsets) {
        viewportWidth = width > 0 ? width : 800;
        viewportHeight = height > 0 ? height : 600;
        viewportInsets = PlayMetrics.hostInsets(hostInsets);
    }

    public void rebuild(
            MenuPhase phase,
            OrbColorPalette.Id matchPalette,
            boolean matchDraftTactician,
            Localization localization,
            Save save) {
        MatchDraft draft = MatchDraft.defaults();
        if (matchPalette != null) {
            draft.setPalette(matchPalette);
        }
        draft.setTactician(matchDraftTactician);
        rebuild(phase, draft, localization, save);
    }

    /**
     * Clears kit and rebuilds leaves for {@code phase}. {@code matchDraft} feeds Match settings
     * exclusive radios when phase is {@link MenuPhase#MATCH_SETTINGS}.
     */
    public void rebuild(
            MenuPhase phase, MatchDraft matchDraft, Localization localization, Save save) {
        if (phase == null) {
            throw new NullPointerException("phase");
        }
        controlsById.clear();
        settingsLeaves = null;
        matchLeaves = null;
        kit.clear();
        PlayMetrics.bindOverlayKit(kit, viewportWidth, viewportHeight, viewportInsets);
        kit.bindMeasure(measureFont);
        switch (phase) {
            case HUB:
                rememberHub(MenuHub.build(kit));
                break;
            case WORLD_SELECT:
                rememberWorld(WorldSelect.build(kit));
                break;
            case MATCH_SETTINGS:
                rememberMatch(MatchSettings.build(kit, matchDraft));
                break;
            case APP_SETTINGS:
                if (localization == null || save == null) {
                    throw new NullPointerException("localization and save required for APP_SETTINGS");
                }
                rememberSettings(AppSettings.build(kit, localization, save));
                break;
            default:
                throw new IllegalStateException("unknown phase: " + phase);
        }
        kit.layout();
    }

    public void clear() {
        controlsById.clear();
        settingsLeaves = null;
        matchLeaves = null;
        kit.clear();
    }

    /** Stub-persists music + volume toggles while App Settings is active (no flush). */
    public void persistAppSettings(Save save) {
        if (settingsLeaves == null || save == null) {
            return;
        }
        AppSettings.persistPrefs(save, settingsLeaves.musicToggle, settingsLeaves.volumeSlider);
    }

    public void draw(Draw2D draw2d, Font font) {
        PlayMetrics.bindOverlayKit(kit, viewportWidth, viewportHeight, viewportInsets);
        kit.layout();
        kit.draw(draw2d, font);
    }

    public UiHit hit(float x, float y) {
        return kit.hit(x, y);
    }

    public void focusNext() {
        kit.focusScope().focusNext();
    }

    /**
     * Advances the focus ring until {@code id} is focused, or leaves the ring unchanged if {@code
     * id} is absent.
     */
    public void focusOn(String id) {
        if (id == null) {
            throw new NullPointerException("id");
        }
        for (int i = 0; i < 32; i++) {
            if (id.equals(kit.focusScope().focusedId())) {
                return;
            }
            kit.focusScope().focusNext();
        }
    }

    /** Selects Match radios from {@code draft} without rebuilding the kit. */
    public void applyMatchDraft(MatchDraft draft) {
        if (matchLeaves == null) {
            return;
        }
        MatchSettings.applyDraft(
                matchLeaves.tier,
                matchLeaves.palette,
                matchLeaves.grid,
                matchLeaves.win,
                matchLeaves.guesses,
                matchLeaves.setup,
                matchLeaves.matchClock,
                matchLeaves.history,
                draft);
    }

    /** Selects the Match Novice/Tactician radio without rebuilding the kit. */
    public void applyMatchDraftTactician(boolean draftTactician) {
        if (matchLeaves == null) {
            return;
        }
        MatchSettings.applyExclusiveTier(matchLeaves.tier, draftTactician);
    }

    /** Activates the focused enabled control and returns its id, or null if none. */
    public String activateFocusedId() {
        String id = kit.focusScope().focusedId();
        if (id == null) {
            return null;
        }
        UiNode node = controlsById.get(id);
        if (!(node instanceof Focusable) || !((Focusable) node).enabled()) {
            return null;
        }
        kit.focusScope().activateFocused();
        return id;
    }

    public UiBounds buttonBounds(String id) {
        if (id == null) {
            throw new NullPointerException("id");
        }
        UiNode node = controlsById.get(id);
        if (node == null) {
            throw new IllegalArgumentException("unknown menu button id: " + id);
        }
        return node.bounds();
    }

    private void rememberHub(MenuHub.HubLeaves leaves) {
        controlsById.put(leaves.puzzle.id(), leaves.puzzle);
        controlsById.put(leaves.pvp.id(), leaves.pvp);
        controlsById.put(leaves.settings.id(), leaves.settings);
    }

    private void rememberWorld(WorldSelect.WorldLeaves leaves) {
        for (int i = 1; i <= 5; i++) {
            controlsById.put(leaves.levelButton(i).id(), leaves.levelButton(i));
        }
        controlsById.put(leaves.back.id(), leaves.back);
    }

    private void rememberMatch(MatchSettings.MatchLeaves leaves) {
        matchLeaves = leaves;
        controlsById.put(leaves.start.id(), leaves.start);
        controlsById.put(leaves.novice.id(), leaves.novice);
        controlsById.put(leaves.tactician.id(), leaves.tactician);
        controlsById.put(leaves.ryb.id(), leaves.ryb);
        controlsById.put(leaves.rgb.id(), leaves.rgb);
        controlsById.put(leaves.grid8.id(), leaves.grid8);
        controlsById.put(leaves.grid6.id(), leaves.grid6);
        controlsById.put(leaves.orbsOnly.id(), leaves.orbsOnly);
        controlsById.put(leaves.orbsAndMirrors.id(), leaves.orbsAndMirrors);
        controlsById.put(leaves.guessesUnlimited.id(), leaves.guessesUnlimited);
        controlsById.put(leaves.guesses3.id(), leaves.guesses3);
        controlsById.put(leaves.guesses5.id(), leaves.guesses5);
        controlsById.put(leaves.setupOff.id(), leaves.setupOff);
        controlsById.put(leaves.setup30.id(), leaves.setup30);
        controlsById.put(leaves.matchOff.id(), leaves.matchOff);
        controlsById.put(leaves.match3Min.id(), leaves.match3Min);
        controlsById.put(leaves.historyFull.id(), leaves.historyFull);
        controlsById.put(leaves.historyLast3.id(), leaves.historyLast3);
        controlsById.put(leaves.historyBlind.id(), leaves.historyBlind);
        controlsById.put(leaves.back.id(), leaves.back);
    }

    private void rememberSettings(AppSettings.SettingsLeaves leaves) {
        settingsLeaves = leaves;
        controlsById.put(leaves.back.id(), leaves.back);
        controlsById.put(leaves.localeToggle.id(), leaves.localeToggle);
    }
}
