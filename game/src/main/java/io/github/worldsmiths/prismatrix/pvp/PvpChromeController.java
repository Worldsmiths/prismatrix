package io.github.worldsmiths.prismatrix.pvp;

import io.github.worldsmiths.core.Draw2D;
import io.github.worldsmiths.core.Font;
import io.github.worldsmiths.core.ui.Button;
import io.github.worldsmiths.core.ui.UiBounds;
import io.github.worldsmiths.core.ui.UiHit;
import io.github.worldsmiths.core.ui.UiKit;
import io.github.worldsmiths.core.ui.UiPointers;
import io.github.worldsmiths.core.Input;
import io.github.worldsmiths.prismatrix.PlayMetrics;
import java.util.HashMap;
import java.util.Map;

/** Game-owned PvP play chrome: rebuild, layout, overlay draw, pointer poll. */
public final class PvpChromeController {

    private final UiKit kit;
    private final Font measureFont;
    private final Map<String, Button> buttonsById = new HashMap<String, Button>();
    private int viewportWidth = 800;
    private int viewportHeight = 600;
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

    /** Clears kit and rebuilds leaves for {@code model}. */
    public void sync(PvpChromeUi.Model model) {
        if (model == null) {
            throw new NullPointerException("model");
        }
        buttonsById.clear();
        kit.clear();
        PlayMetrics.bindOverlayKit(kit, viewportWidth, viewportHeight);
        kit.bindMeasure(measureFont);
        PvpChromeUi.ChromeLeaves leaves = PvpChromeUi.build(kit, model);
        remember(leaves);
        kit.layout();
    }

    /** Force layout + draw for overlay pass (call each frame when visible). */
    public void draw(Draw2D draw2d, Font font) {
        PlayMetrics.bindOverlayKit(kit, viewportWidth, viewportHeight);
        kit.layout();
        kit.draw(draw2d, font);
    }

    public UiHit poll(Input input) {
        return UiPointers.poll(input, kit);
    }

    public UiBounds buttonBounds(String leafId) {
        if (leafId == null) {
            throw new NullPointerException("leafId");
        }
        Button button = buttonsById.get(leafId);
        if (button == null) {
            throw new IllegalArgumentException("unknown pvp chrome id: " + leafId);
        }
        return button.bounds();
    }

    public void clear() {
        buttonsById.clear();
        kit.clear();
    }

    private void remember(PvpChromeUi.ChromeLeaves leaves) {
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