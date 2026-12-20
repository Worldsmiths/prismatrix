package io.github.worldsmiths.prismatrix.puzzle;

import io.github.worldsmiths.core.Draw2D;
import io.github.worldsmiths.core.Font;
import io.github.worldsmiths.core.ui.Button;
import io.github.worldsmiths.core.ui.Insets;
import io.github.worldsmiths.core.ui.UiBounds;
import io.github.worldsmiths.core.ui.UiHit;
import io.github.worldsmiths.core.ui.UiKit;
import io.github.worldsmiths.prismatrix.PlayMetrics;
import io.github.worldsmiths.prismatrix.optics.OrbColorPalette;
import io.github.worldsmiths.prismatrix.optics.PieceType;
import java.util.HashMap;
import java.util.Map;

/** Game-owned puzzle chrome: viewport, bottom-anchored UiKit rebuild, hit helpers. */
public final class PuzzleUiController {

    private final UiKit kit;
    private final Font measureFont;
    private final Map<String, Button> buttonsById = new HashMap<String, Button>();
    private int viewportWidth = 800;
    private int viewportHeight = 600;
    private Insets viewportInsets = Insets.ZERO;
    private int lastOverlayViewportWidth = -1;
    private int lastOverlayViewportHeight = -1;

    public PuzzleUiController(UiKit kit, Font measureFont) {
        if (kit == null) {
            throw new NullPointerException("kit");
        }
        if (measureFont == null) {
            throw new NullPointerException("measureFont");
        }
        this.kit = kit;
        this.measureFont = measureFont;
    }

    public void rebuild(
            PuzzleMode puzzle,
            PieceType selected,
            VerifyResult lastVerify,
            OrbColorPalette palette,
            int width,
            int height) {
        rebuild(puzzle, selected, lastVerify, palette, width, height, viewportInsets);
    }

    public void rebuild(
            PuzzleMode puzzle,
            PieceType selected,
            VerifyResult lastVerify,
            OrbColorPalette palette,
            int width,
            int height,
            Insets hostInsets) {
        viewportWidth = width > 0 ? width : 800;
        viewportHeight = height > 0 ? height : 600;
        viewportInsets = PlayMetrics.hostInsets(hostInsets);
        buttonsById.clear();
        kit.clear();
        kit.bindMeasure(measureFont);
        if (kit instanceof io.github.worldsmiths.core.ui.FakeUiKit) {
            PuzzleChrome.seedFakeMeasures(
                    (io.github.worldsmiths.core.ui.FakeUiKit) kit, puzzle, lastVerify);
        }
        remember(PuzzleChrome.build(kit, puzzle, selected, lastVerify, palette));
        layoutAnchored();
    }

    public void setHostInsets(Insets hostInsets) {
        viewportInsets = PlayMetrics.hostInsets(hostInsets);
    }

    public void clear() {
        buttonsById.clear();
        kit.clear();
        viewportInsets = Insets.ZERO;
    }

    public void draw(Draw2D draw2d, Font font) {
        layoutAnchored();
        kit.draw(draw2d, font);
    }

    public UiHit hit(float x, float y) {
        layoutAnchored();
        return kit.hit(x, y);
    }

    public UiBounds buttonBounds(String id) {
        if (id == null) {
            throw new NullPointerException("id");
        }
        layoutAnchored();
        Button button = buttonsById.get(id);
        if (button == null) {
            throw new IllegalArgumentException("unknown puzzle chrome button id: " + id);
        }
        return button.bounds();
    }

    public int overlayViewportWidthForTest() {
        return lastOverlayViewportWidth;
    }

    public int overlayViewportHeightForTest() {
        return lastOverlayViewportHeight;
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
        lastOverlayViewportWidth = viewportWidth;
        lastOverlayViewportHeight = viewportHeight;
        float scale = PlayMetrics.uiScale(viewportWidth);
        Insets safe = PlayMetrics.hostInsets(viewportInsets);
        Insets insets =
                new Insets(
                        safe.top + extraTopInset, safe.right, safe.bottom, safe.left);
        kit.setViewport(viewportWidth, viewportHeight, insets, scale);
    }

    private void remember(PuzzleChrome.ChromeLeaves leaves) {
        buttonsById.put(leaves.leave.id(), leaves.leave);
        buttonsById.put(leaves.forward.id(), leaves.forward);
        buttonsById.put(leaves.back.id(), leaves.back);
        if (leaves.orb1 != null) {
            buttonsById.put(leaves.orb1.id(), leaves.orb1);
        }
        if (leaves.orb2 != null) {
            buttonsById.put(leaves.orb2.id(), leaves.orb2);
        }
        if (leaves.orb3 != null) {
            buttonsById.put(leaves.orb3.id(), leaves.orb3);
        }
        buttonsById.put(leaves.verify.id(), leaves.verify);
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
}