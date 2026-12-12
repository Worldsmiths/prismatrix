package io.github.worldsmiths.prismatrix;

import io.github.worldsmiths.core.ui.Insets;
import io.github.worldsmiths.core.ui.UiKit;
import io.github.worldsmiths.core.viewport.ScaleMode;
import io.github.worldsmiths.core.viewport.Viewport;

/** Shared portrait play sizing: FIT logical, overlay chrome insets, min-hit budget. */
public final class PlayMetrics {

    public static final int LOGICAL_WIDTH = 360;
    public static final int LOGICAL_HEIGHT = 640;

    /** Minimum interactive target in logical pixels before {@linkplain #uiScale overlay scale}. */
    public static final float MIN_HIT = 48f;

    public static final float CHROME_MARGIN = 16f;

    private PlayMetrics() {}

    public static void configurePhoneViewport(Viewport viewport) {
        if (viewport == null) {
            throw new NullPointerException("viewport");
        }
        viewport.setScaleMode(ScaleMode.FIT);
        viewport.setLogicalResolution(LOGICAL_WIDTH, LOGICAL_HEIGHT);
    }

    /**
     * Overlay pass viewport: full graphics size, temporary hardcoded safe-area insets until engine
     * exposes device insets.
     */
    public static void bindOverlayKit(UiKit kit, int graphicsWidth, int graphicsHeight) {
        if (kit == null) {
            throw new NullPointerException("kit");
        }
        int w = graphicsWidth > 0 ? graphicsWidth : LOGICAL_WIDTH;
        int h = graphicsHeight > 0 ? graphicsHeight : LOGICAL_HEIGHT;
        float scale = uiScale(w);
        kit.setViewport(w, h, overlayInsets(w, h, scale), scale);
    }

    /**
     * Density vs the {@value #LOGICAL_WIDTH}-wide design. A 1080-wide phone scales chrome type and
     * hits; desktop FIT windows at design width stay at 1f.
     */
    public static float uiScale(int graphicsWidth) {
        float w = graphicsWidth > 0 ? graphicsWidth : LOGICAL_WIDTH;
        float scale = w / (float) LOGICAL_WIDTH;
        if (scale < 1f) {
            return 1f;
        }
        if (scale > 3.5f) {
            return 3.5f;
        }
        return scale;
    }

  /** Temporary phone insets until host safe-area lands in the bag. */
    public static Insets overlayInsets(int graphicsWidth, int graphicsHeight, float uiScale) {
        float w = graphicsWidth > 0 ? graphicsWidth : LOGICAL_WIDTH;
        float h = graphicsHeight > 0 ? graphicsHeight : LOGICAL_HEIGHT;
        int edge = Math.round(14f * uiScale);
        int top = Math.round((h >= 1000f ? 52f : 36f) * uiScale);
        int bottom = Math.round((h >= 1000f ? 28f : 20f) * uiScale);
        if (w < LOGICAL_WIDTH * 1.5f && h < LOGICAL_HEIGHT * 1.5f) {
            top = Math.round(12f * uiScale);
            bottom = Math.round(12f * uiScale);
            edge = Math.round(8f * uiScale);
        }
        return new Insets(top, edge, bottom, edge);
    }
}