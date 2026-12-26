package io.github.worldsmiths.prismatrix.scenes;

import io.github.worldsmiths.core.EngineServices;
import io.github.worldsmiths.core.Font;
import io.github.worldsmiths.core.ui.Insets;
import io.github.worldsmiths.prismatrix.PlayMetrics;
import io.github.worldsmiths.prismatrix.PrismatrixGame;
import io.github.worldsmiths.prismatrix.optics.OrbColorPalette;
import io.github.worldsmiths.prismatrix.pvp.MatchDraft;

/** Per-frame bag passed into scene controllers from {@link PrismatrixGame}. */
public final class SceneRuntime {

    private final PrismatrixGame game;
    private final EngineServices services;
    private final Font font;

    public SceneRuntime(PrismatrixGame game, EngineServices services, Font font) {
        this.game = game;
        this.services = services;
        this.font = font;
    }

    public PrismatrixGame game() {
        return game;
    }

    public EngineServices services() {
        return services;
    }

    public Font font() {
        return font;
    }

    public OrbColorPalette.Id menuOrbColors() {
        return game.menuOrbColors();
    }

    public void setMenuOrbColors(OrbColorPalette.Id palette) {
        game.setMenuOrbColors(palette);
    }

    public MatchDraft matchDraft() {
        return game.matchDraft();
    }

    public boolean matchDraftTactician() {
        return game.matchDraftTactician();
    }

    public void setMatchDraftTactician(boolean tactician) {
        game.setMatchDraftTactician(tactician);
    }

    public void setLastPvpTactician(boolean tactician) {
        game.setLastPvpTactician(tactician);
    }

    public void setLastPvpDraft(MatchDraft draft) {
        game.setLastPvpDraft(draft);
    }

    public MatchDraft lastPvpDraft() {
        return game.lastPvpDraft();
    }

    public void resetMatchDraft() {
        game.resetMatchDraft();
    }

    public void hopTo(SceneController next) {
        game.hopTo(next);
    }

    public int[] screenSize() {
        return game.screenSize();
    }

    public int[] overlaySize() {
        return game.overlaySize();
    }

    /** Host cutout clearance in the same pixels as {@link #overlaySize()}. */
    public Insets overlayInsets() {
        if (services.graphics() == null) {
            return Insets.ZERO;
        }
        return PlayMetrics.hostInsets(services.graphics().safeInsets());
    }
}