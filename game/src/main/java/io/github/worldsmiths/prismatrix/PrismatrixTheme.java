package io.github.worldsmiths.prismatrix;

import io.github.worldsmiths.core.FakeTextures;
import io.github.worldsmiths.core.ui.Theme;

/** Restyle Theme for Match settings and PvP chrome: lab colors plus Panel nine-slice. */
public final class PrismatrixTheme {

    public static final String PANEL_NINE = "ui/panel.png";
    public static final int PANEL_NINE_TEXELS = 32;
    public static final float PANEL_NINE_BORDER = 8f;

    public static final String ALBEDO_BOARD = "tex/board.png";
    public static final String ALBEDO_MIRROR = "tex/mirror.png";
    public static final String ALBEDO_ORB = "tex/orb.png";
    public static final String ALBEDO_PORT = "tex/port.png";

    private PrismatrixTheme() {}

    /** Fake tests seed packaged restyle textures before {@code textures().preload}. */
    public static void seedFakeTextures(FakeTextures textures) {
        if (textures == null) {
            throw new NullPointerException("textures");
        }
        textures.putTexture(PANEL_NINE, PANEL_NINE_TEXELS, PANEL_NINE_TEXELS);
        textures.putTexture(ALBEDO_BOARD, 32, 32);
        textures.putTexture(ALBEDO_MIRROR, 16, 16);
        textures.putTexture(ALBEDO_ORB, 16, 16);
        textures.putTexture(ALBEDO_PORT, 16, 16);
    }

    /** Lab chrome: deep panel, cyan buttons, gold focus, Panel nine-slice. */
    public static Theme restyle() {
        Theme colors =
                new Theme(
                        0.06f,
                        0.08f,
                        0.14f,
                        0.94f,
                        0.16f,
                        0.48f,
                        0.78f,
                        1f,
                        1f,
                        0.78f,
                        0.22f,
                        1f,
                        0.18f,
                        0.72f,
                        0.42f,
                        1f,
                        0.28f,
                        0.3f,
                        0.38f,
                        1f,
                        0.16f,
                        0.18f,
                        0.24f,
                        1f,
                        0.22f,
                        0.62f,
                        0.88f,
                        1f,
                        0.92f,
                        0.94f,
                        0.98f,
                        1f,
                        0.05f,
                        0.07f,
                        0.12f,
                        0.7f);
        return colors
                .withPanelNine(
                        PANEL_NINE,
                        PANEL_NINE_BORDER,
                        PANEL_NINE_BORDER,
                        PANEL_NINE_BORDER,
                        PANEL_NINE_BORDER)
                .withHoverPressed(0.28f, 0.62f, 0.92f, 1f, 0.12f, 0.36f, 0.64f, 1f)
                .withButtonVariation(
                        "ghost",
                        0.141f,
                        0.188f,
                        0.310f,
                        1f,
                        0.180f,
                        0.240f,
                        0.380f,
                        1f)
                .withRadioVariation(
                        "chip",
                        0.106f,
                        0.153f,
                        0.275f,
                        1f,
                        0.16f,
                        0.48f,
                        0.78f,
                        1f)
                .withLabelVariation("caption", 0.62f, 0.68f, 0.78f, 1f, 0f, 0f, 0f, 0f)
                .withLabelVariation(
                        "banner", 0.98f, 0.86f, 0.72f, 1f, 0.227f, 0.141f, 0.094f, 1f)
                .withLabelVariation(
                        "practice", 0.72f, 0.90f, 0.96f, 1f, 0.114f, 0.239f, 0.290f, 1f);
    }
}
