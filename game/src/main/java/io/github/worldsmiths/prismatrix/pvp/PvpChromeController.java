package io.github.worldsmiths.prismatrix.pvp;

import io.github.worldsmiths.core.Draw2D;
import io.github.worldsmiths.core.Font;
import io.github.worldsmiths.core.Input;
import io.github.worldsmiths.core.ui.Button;
import io.github.worldsmiths.core.ui.Insets;
import io.github.worldsmiths.core.ui.UiBounds;
import io.github.worldsmiths.core.ui.UiHit;
import io.github.worldsmiths.core.ui.UiKit;
import io.github.worldsmiths.core.ui.UiPointers;
import io.github.worldsmiths.prismatrix.PlayMetrics;
import java.util.HashMap;
import java.util.Map;

/**
 * Game-owned PvP play chrome: retained tree, bottom-anchored layout, overlay draw, pointer poll.
 */
public final class PvpChromeController {

    private final UiKit kit;
    private final Font measureFont;
    private final Map<String, Button> buttonsById = new HashMap<String, Button>();
    private int viewportWidth = 800;
    private int viewportHeight = 600;
    private PvpChromeUi.ChromeLeaves leaves;
    private PvpPresentation.UiPhase builtPhase;
    private boolean builtShowTray;
    private String builtStatus;

    public PvpChromeController(UiKit kit, Font measureFont) {
        if (kit == null) {
            throw new NullPointerException("kit");
        }
        if (measureFont == null) {
            throw new NullPointerException("measureFont");
        }
        this.kit = kit;
        this.measureFont = measureFont;
    }

    public UiKit kit() {
        return kit;
    }

    public void setViewport(int width, int height) {
        viewportWidth = width > 0 ? width : 800;
        viewportHeight = height > 0 ? height : 600;
    }

    /**
     * Builds chrome once, then applies {@code model} in place. Rebuilds only when the widget set
     * or HUD string changes. Pin {@code Label} has no text setter, so a new HUD line rebuilds.
     */
    public void sync(PvpChromeUi.Model model) {
        if (model == null) {
            throw new NullPointerException("model");
        }
        if (leaves != null && !needsRebuild(model)) {
            applyEnabled(model);
            layoutAnchored();
            return;
        }
        rebuild(model);
    }

    /** Force layout + draw for overlay pass (call each frame when visible). */
    public void draw(Draw2D draw2d, Font font) {
        layoutAnchored();
        kit.draw(draw2d, font);
    }

    public UiHit poll(Input input) {
        return UiPointers.poll(input, kit);
    }

    public UiBounds buttonBounds(String leafId) {
        if (leafId == null) {
            throw new NullPointerException("leafId");
        }
        layoutAnchored();
        Button button = buttonsById.get(leafId);
        if (button == null) {
            throw new IllegalArgumentException("unknown pvp chrome id: " + leafId);
        }
        return button.bounds();
    }

    /** True when {@code (x, y)} sits on a PvP chrome control, including min-hit expansion. */
    public boolean hitsControl(float x, float y) {
        layoutAnchored();
        for (Button button : buttonsById.values()) {
            UiBounds bounds = button.bounds();
            if (bounds != null
                    && bounds.expandToMinSize(PlayMetrics.MIN_HIT).contains(x, y)) {
                return true;
            }
        }
        return false;
    }

    public void clear() {
        buttonsById.clear();
        leaves = null;
        builtPhase = null;
        builtShowTray = false;
        builtStatus = null;
        kit.clear();
    }

    private boolean needsRebuild(PvpChromeUi.Model model) {
        return builtPhase != model.phase
                || builtShowTray != model.showTray
                || builtStatus == null
                || !builtStatus.equals(model.statusLine());
    }

    private void applyEnabled(PvpChromeUi.Model model) {
        if (leaves.ready != null) {
            leaves.ready.enabled(model.canReady);
        }
        if (leaves.fire != null) {
            leaves.fire.enabled(model.canFire);
        }
        if (leaves.guess != null) {
            leaves.guess.enabled(model.canGuess);
        }
    }

    private void rebuild(PvpChromeUi.Model model) {
        buttonsById.clear();
        kit.clear();
        kit.bindMeasure(measureFont);
        if (kit instanceof io.github.worldsmiths.core.ui.FakeUiKit) {
            PvpChromeUi.seedFakeMeasures(
                    (io.github.worldsmiths.core.ui.FakeUiKit) kit, model);
        }
        leaves = PvpChromeUi.build(kit, model);
        remember(leaves);
        builtPhase = model.phase;
        builtShowTray = model.showTray;
        builtStatus = model.statusLine();
        layoutAnchored();
    }

    private void layoutAnchored() {
        applyOverlayViewport(0);
        kit.layout();
        float chromeBottom = chromeBottomY();
        int extraTop =
                Math.max(
                        0,
                        (int) (viewportHeight - chromeBottom - PlayMetrics.CHROME_MARGIN));
        applyOverlayViewport(extraTop);
        kit.layout();
    }

    private void applyOverlayViewport(int extraTopInset) {
        float scale = PlayMetrics.uiScale(viewportWidth);
        Insets safe = PlayMetrics.overlayInsets(viewportWidth, viewportHeight, scale);
        Insets insets =
                new Insets(
                        safe.top + extraTopInset, safe.right, safe.bottom, safe.left);
        kit.setViewport(viewportWidth, viewportHeight, insets, scale);
    }

    private float chromeBottomY() {
        float max = 0f;
        for (Button button : buttonsById.values()) {
            UiBounds b = button.bounds();
            if (b != null) {
                max = Math.max(max, b.y + b.height);
            }
        }
        return max;
    }

    private void remember(PvpChromeUi.ChromeLeaves leaves) {
        rememberButton(leaves.leave);
        rememberButton(leaves.ready);
        rememberButton(leaves.fire);
        rememberButton(leaves.guess);
        rememberButton(leaves.trayOrb1);
        rememberButton(leaves.trayOrb2);
        rememberButton(leaves.trayOrb3);
        rememberButton(leaves.trayForward);
        rememberButton(leaves.trayBack);
    }

    private void rememberButton(Button button) {
        if (button != null) {
            buttonsById.put(button.id(), button);
        }
    }
}
