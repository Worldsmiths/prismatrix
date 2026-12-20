package io.github.worldsmiths.prismatrix.pvp;

import io.github.worldsmiths.prismatrix.optics.OrbColorPalette;

/**
 * Match settings snapshot. Radios write in place; Start copies {@link #toRules()} and {@link
 * #history()} into the live match.
 */
public final class MatchDraft {

    public static final int SETUP_SECONDS_ON = 30;
    public static final int MATCH_SECONDS_ON = 180;

    private boolean tactician;
    private OrbColorPalette.Id palette;
    private int gridSize;
    private boolean guessMirrors;
    private Integer maxGuesses;
    private Integer setupSeconds;
    private Integer matchSeconds;
    private HistoryMode history;

    public MatchDraft() {
        resetToDefaults();
    }

    public static MatchDraft defaults() {
        return new MatchDraft();
    }

    public void resetToDefaults() {
        tactician = false;
        palette = OrbColorPalette.Id.RED_YELLOW_BLUE;
        gridSize = 8;
        guessMirrors = false;
        maxGuesses = null;
        setupSeconds = null;
        matchSeconds = null;
        history = HistoryMode.FULL;
    }

    public void copyFrom(MatchDraft other) {
        if (other == null) {
            throw new NullPointerException("other");
        }
        tactician = other.tactician;
        palette = other.palette;
        gridSize = other.gridSize;
        guessMirrors = other.guessMirrors;
        maxGuesses = other.maxGuesses;
        setupSeconds = other.setupSeconds;
        matchSeconds = other.matchSeconds;
        history = other.history;
    }

    public MatchDraft snapshot() {
        MatchDraft copy = new MatchDraft();
        copy.copyFrom(this);
        return copy;
    }

    public boolean tactician() {
        return tactician;
    }

    public void setTactician(boolean tactician) {
        this.tactician = tactician;
    }

    public OrbColorPalette.Id palette() {
        return palette;
    }

    public void setPalette(OrbColorPalette.Id palette) {
        if (palette == null) {
            throw new NullPointerException("palette");
        }
        this.palette = palette;
    }

    public int gridSize() {
        return gridSize;
    }

    public void setGridSize(int gridSize) {
        if (gridSize != 6 && gridSize != 8) {
            throw new IllegalArgumentException("gridSize must be 6 or 8");
        }
        this.gridSize = gridSize;
    }

    public boolean guessMirrors() {
        return guessMirrors;
    }

    public void setGuessMirrors(boolean guessMirrors) {
        this.guessMirrors = guessMirrors;
    }

    /** Null means unlimited. */
    public Integer maxGuesses() {
        return maxGuesses;
    }

    public void setMaxGuesses(Integer maxGuesses) {
        this.maxGuesses = maxGuesses;
    }

    /** Null or 0 means untimed setup. */
    public Integer setupSeconds() {
        return setupSeconds;
    }

    public void setSetupSeconds(Integer setupSeconds) {
        this.setupSeconds = setupSeconds;
    }

    /** Null or 0 means untimed match. */
    public Integer matchSeconds() {
        return matchSeconds;
    }

    public void setMatchSeconds(Integer matchSeconds) {
        this.matchSeconds = matchSeconds;
    }

    public HistoryMode history() {
        return history;
    }

    public void setHistory(HistoryMode history) {
        if (history == null) {
            throw new NullPointerException("history");
        }
        this.history = history;
    }

    public MatchRules toRules() {
        return MatchRules.builder()
                .gridSize(gridSize)
                .guessMirrors(guessMirrors)
                .maxGuesses(maxGuesses)
                .setupSeconds(setupSeconds)
                .matchSeconds(matchSeconds)
                .orbColors(palette)
                .build();
    }
}
