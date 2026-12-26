package io.github.worldsmiths.prismatrix;

import io.github.worldsmiths.core.EngineServices;
import io.github.worldsmiths.core.Font;
import io.github.worldsmiths.core.Input;
import io.github.worldsmiths.core.Key;
import io.github.worldsmiths.core.Scene;
import io.github.worldsmiths.core.WorldsmithsGame;
import io.github.worldsmiths.core.viewport.Viewport;
import io.github.worldsmiths.core.ui.UiBounds;
import io.github.worldsmiths.prismatrix.menu.AppSettings;
import io.github.worldsmiths.prismatrix.menu.MenuPhase;
import io.github.worldsmiths.prismatrix.menu.MenuUiController;
import io.github.worldsmiths.prismatrix.optics.OrbColorPalette;
import io.github.worldsmiths.prismatrix.pvp.MatchDraft;
import io.github.worldsmiths.prismatrix.pvp.PvpPresentation;
import io.github.worldsmiths.prismatrix.scenes.AppSettingsSceneController;
import io.github.worldsmiths.prismatrix.scenes.HubSceneController;
import io.github.worldsmiths.prismatrix.scenes.MatchSettingsSceneController;
import io.github.worldsmiths.prismatrix.scenes.PuzzleSceneController;
import io.github.worldsmiths.prismatrix.scenes.PvpSceneController;
import io.github.worldsmiths.prismatrix.scenes.SceneController;
import io.github.worldsmiths.prismatrix.scenes.SceneRuntime;
import io.github.worldsmiths.prismatrix.scenes.WorldSelectSceneController;

/**
 * Prismatrix desktop: scene-based hops for menus and play (Puzzle W1 / PvP vs AI). Menus draw
 * UiKit from {@link #renderOverlay()}; boards stay in {@link #render()}.
 */
public final class PrismatrixGame implements WorldsmithsGame {

    public static final String FIRST_LEVEL_PATH = "levels/w1/01.json";
    public static final String STRINGS_PATH = "i18n/strings.csv";
    static final String HUD_FONT = "fonts/hud.fnt";

    enum PlayMode {
        MENU,
        PUZZLE,
        PVP
    }

    private EngineServices services;
    private Font font;
    private MenuUiController menuUi;
    private SceneRuntime runtime;
    private SceneController active;
    private SceneController sceneAtFrameStart;

    private OrbColorPalette.Id menuOrbColors = OrbColorPalette.Id.RED_YELLOW_BLUE;
    private final MatchDraft matchDraft = MatchDraft.defaults();
    private boolean lastPvpTactician;
    private MatchDraft lastPvpDraft = MatchDraft.defaults();
    private String selectedLevelPath = FIRST_LEVEL_PATH;

    private boolean oneKeyWasDown;
    private boolean twoKeyWasDown;
    private boolean threeKeyWasDown;
    private boolean escapeKeyWasDown;

    SceneController activeScene() {
        return active;
    }

    PlayMode playMode() {
        if (active == PuzzleSceneController.instance()) {
            return PlayMode.PUZZLE;
        }
        if (active == PvpSceneController.instance()) {
            return PlayMode.PVP;
        }
        return PlayMode.MENU;
    }

    MenuPhase menuPhase() {
        if (active == HubSceneController.instance()) {
            return MenuPhase.HUB;
        }
        if (active == WorldSelectSceneController.instance()) {
            return MenuPhase.WORLD_SELECT;
        }
        if (active == MatchSettingsSceneController.instance()) {
            return MenuPhase.MATCH_SETTINGS;
        }
        if (active == AppSettingsSceneController.instance()) {
            return MenuPhase.APP_SETTINGS;
        }
        return MenuPhase.HUB;
    }

    public OrbColorPalette.Id menuOrbColors() {
        return menuOrbColors;
    }

    public void setMenuOrbColors(OrbColorPalette.Id palette) {
        if (palette == null) {
            throw new NullPointerException("palette");
        }
        menuOrbColors = palette;
        matchDraft.setPalette(palette);
    }

    public MatchDraft matchDraft() {
        return matchDraft;
    }

    public boolean matchDraftTactician() {
        return matchDraft.tactician();
    }

    public void setMatchDraftTactician(boolean tactician) {
        matchDraft.setTactician(tactician);
    }

    boolean lastPvpTactician() {
        return lastPvpTactician;
    }

    public void setLastPvpTactician(boolean tactician) {
        lastPvpTactician = tactician;
    }

    public MatchDraft lastPvpDraft() {
        return lastPvpDraft;
    }

    public void setLastPvpDraft(MatchDraft draft) {
        if (draft == null) {
            throw new NullPointerException("draft");
        }
        lastPvpDraft = draft.snapshot();
        lastPvpTactician = lastPvpDraft.tactician();
        menuOrbColors = lastPvpDraft.palette();
    }

    public void resetMatchDraft() {
        matchDraft.resetToDefaults();
        menuOrbColors = matchDraft.palette();
    }

    public MenuUiController menuUi() {
        return menuUi;
    }

    public String selectedLevelPath() {
        return selectedLevelPath;
    }

    public void setSelectedLevelPath(String path) {
        if (path == null || path.isEmpty()) {
            throw new IllegalArgumentException("path");
        }
        selectedLevelPath = path;
    }

    UiBounds puzzleChromeButtonBounds(String leafId) {
        if (active != PuzzleSceneController.instance()) {
            throw new IllegalStateException("not in puzzle scene");
        }
        return PuzzleSceneController.instance().chromeButtonBounds(leafId);
    }

    UiBounds pvpChromeButtonBounds(String leafId) {
        if (active != PvpSceneController.instance()) {
            throw new IllegalStateException("not in pvp scene");
        }
        return PvpSceneController.instance().chromeButtonBounds(leafId);
    }

    PvpPresentation pvpPresentationForTest() {
        if (active != PvpSceneController.instance()) {
            throw new IllegalStateException("not in pvp scene");
        }
        return PvpSceneController.instance().presentationForTest();
    }

    UiBounds menuButtonBounds(String leafId) {
        return menuUi.buttonBounds(leafId);
    }

    void enterPuzzleForTest() {
        hopTo(PuzzleSceneController.instance());
    }

    void enterPvpForTest(boolean tactician) {
        matchDraft.resetToDefaults();
        matchDraft.setTactician(tactician);
        hopTo(PvpSceneController.instance());
    }

    void goToMenuPhase(MenuPhase phase) {
        if (phase == null) {
            throw new NullPointerException("phase");
        }
        switch (phase) {
            case HUB:
                hopTo(HubSceneController.instance());
                break;
            case WORLD_SELECT:
                hopTo(WorldSelectSceneController.instance());
                break;
            case MATCH_SETTINGS:
                hopTo(MatchSettingsSceneController.instance());
                break;
            case APP_SETTINGS:
                hopTo(AppSettingsSceneController.instance());
                break;
            default:
                throw new IllegalStateException("unknown phase: " + phase);
        }
    }

    public void hopTo(SceneController next) {
        if (next == null) {
            throw new NullPointerException("next");
        }
        if (active != null) {
            active.onExit(runtime);
        }
        if (menuUi != null) {
            menuUi.clear();
        } else {
            services.uiKit().clear();
        }
        active = next;
        services.scenes().switchTo(new Scene(next.name()));
        active.onEnter(runtime);
    }

    /** FIT logical world pass size (board / D3 ortho). */
    public int[] screenSize() {
        Viewport viewport = services.viewport();
        int w = viewport.logicalWidth();
        int h = viewport.logicalHeight();
        if (w <= 0) {
            w = PlayMetrics.LOGICAL_WIDTH;
        }
        if (h <= 0) {
            h = PlayMetrics.LOGICAL_HEIGHT;
        }
        return new int[] {w, h};
    }

    /** Graphics / window size for sharp UiKit overlay. */
    public int[] overlaySize() {
        int w = services.graphics().getWidth();
        int h = services.graphics().getHeight();
        if (w <= 0) {
            w = PlayMetrics.LOGICAL_WIDTH;
        }
        if (h <= 0) {
            h = PlayMetrics.LOGICAL_HEIGHT;
        }
        return new int[] {w, h};
    }

    void syncViewportFromGraphics() {
        int w = services.graphics().getWidth();
        int h = services.graphics().getHeight();
        if (w > 0 && h > 0) {
            services.viewport().onWindowResize(w, h);
        }
    }

    @Override
    public void create(EngineServices services) {
        if (services == null) {
            throw new NullPointerException("services");
        }
        this.services = services;
        services.graphics().setTitle("Prismatrix");
        PlayMetrics.configurePhoneViewport(services.viewport());
        syncViewportFromGraphics();
        services.localization().load(STRINGS_PATH);
        String locale = services.save().getString(AppSettings.KEY_LOCALE, "en");
        services.localization().setLocale(locale);
        font = services.ui().createFont(HUD_FONT);
        services.textures().preload(PrismatrixTheme.PANEL_NINE);
        services.textures().preload(PrismatrixTheme.ALBEDO_BOARD);
        services.textures().preload(PrismatrixTheme.ALBEDO_MIRROR);
        services.textures().preload(PrismatrixTheme.ALBEDO_ORB);
        services.textures().preload(PrismatrixTheme.ALBEDO_PORT);
        menuUi = new MenuUiController(services.uiKit(), font);
        runtime = new SceneRuntime(this, services, font);
        hopTo(HubSceneController.instance());
    }

    @Override
    public void update(float delta) {
        if (services == null || active == null) {
            return;
        }
        services.actions().tick();
        sceneAtFrameStart = active;
        handleEscapeAndHubKeys(services.input());
        if (active.pollsMenuUi()) {
            active.update(runtime, delta);
        } else if (sceneAtFrameStart == active) {
            active.update(runtime, delta);
        }
    }

    @Override
    public void resize(int width, int height) {
        if (services == null || width <= 0 || height <= 0) {
            return;
        }
        services.viewport().onWindowResize(width, height);
    }

    @Override
    public void render() {
        if (services == null || active == null) {
            return;
        }
        active.render(runtime);
    }

    @Override
    public void renderOverlay() {
        if (services == null || active == null || runtime == null) {
            return;
        }
        active.renderOverlay(runtime);
    }

    @Override
    public void pause() {
        if (services != null) {
            services.save().flush();
        }
    }

    @Override
    public void dispose() {
        if (active != null && runtime != null) {
            active.onExit(runtime);
            active = null;
        }
        if (menuUi != null) {
            menuUi.clear();
            menuUi = null;
        }
        if (font != null) {
            font.dispose();
            font = null;
        }
        runtime = null;
        services = null;
    }

    private void handleEscapeAndHubKeys(Input input) {
        if (input == null) {
            return;
        }
        boolean hubAccelerators = active == HubSceneController.instance();

        boolean one = input.isKeyDown(Key.NUM_1);
        if (one && !oneKeyWasDown && hubAccelerators) {
            hopTo(WorldSelectSceneController.instance());
        }
        oneKeyWasDown = one;

        boolean two = input.isKeyDown(Key.NUM_2);
        if (two && !twoKeyWasDown && hubAccelerators) {
            hopTo(MatchSettingsSceneController.instance());
        }
        twoKeyWasDown = two;

        boolean three = input.isKeyDown(Key.NUM_3);
        if (three && !threeKeyWasDown && hubAccelerators) {
            hopTo(AppSettingsSceneController.instance());
        }
        threeKeyWasDown = three;

        boolean esc = input.isKeyDown(Key.ESCAPE);
        if (esc && !escapeKeyWasDown) {
            if (active != PvpSceneController.instance()
                    && active != HubSceneController.instance()) {
                hopTo(HubSceneController.instance());
            }
        }
        escapeKeyWasDown = esc;
    }

    boolean menuModeForTest() {
        return active != null && active.pollsMenuUi();
    }

    String activeSceneNameForTest() {
        return active != null ? active.name() : null;
    }
}