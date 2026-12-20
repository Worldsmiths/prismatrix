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
     * Overlay pass viewport: full graphics size, host {@code safeInsets()}, scale {@code width/360}.
     */
    public static void bindOverlayKit(
            UiKit kit, int graphicsWidth, int graphicsHeight, Insets hostInsets) {
        if (kit == null) {
            throw new NullPointerException("kit");
        }
        int w = graphicsWidth > 0 ? graphicsWidth : LOGICAL_WIDTH;
        int h = graphicsHeight > 0 ? graphicsHeight : LOGICAL_HEIGHT;
        float scale = uiScale(w);
        kit.setViewport(w, h, hostInsets(hostInsets), scale);
    }

    /**
     * Density vs the {@value #LOGICAL_WIDTH}-wide design. A 1080-wide phone scales chrome type and
     * hits; desktop FIT windows at design width stay at 1f. Not {@code graphics.density()}.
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

    /** Host safe-area insets, or {@link Insets#ZERO} when the host reports none. */
    public static Insets hostInsets(Insets hostInsets) {
        return hostInsets == null ? Insets.ZERO : hostInsets;
    }
}
