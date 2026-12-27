package io.github.worldsmiths.prismatrix.pvp;

import io.github.worldsmiths.core.Draw2D;
import io.github.worldsmiths.core.Font;
import io.github.worldsmiths.core.Input;
import io.github.worldsmiths.core.ui.Button;
import io.github.worldsmiths.core.ui.Insets;
import io.github.worldsmiths.core.ui.Label;
import io.github.worldsmiths.core.ui.UiBounds;
import io.github.worldsmiths.core.ui.UiHit;
import io.github.worldsmiths.core.ui.UiKit;
import io.github.worldsmiths.core.ui.UiNode;
import io.github.worldsmiths.core.ui.UiPointers;
import io.github.worldsmiths.prismatrix.PlayMetrics;
import java.util.HashMap;
import java.util.Map;

/**
 * Game-owned PvP play chrome: retained tree, TOP/BOTTOM docks, overlay draw, pointer poll.
 */
public final class PvpChromeController {

    private final UiKit kit;
    private final Font measureFont;
    private final Map<String, Button> buttonsById = new HashMap<String, Button>();
    private int viewportWidth = 800;
    private int viewportHeight = 600;
    private Insets viewportInsets = Insets.ZERO;
    private PvpChromeUi.ChromeLeaves leaves;
    private PvpChromeUi.ModalLeaves modalLeaves;
    private boolean leaveConfirmOpen;
    private boolean resultOpen;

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
        setViewport(width, height, viewportInsets);
    }

    public void setViewport(int width, int height, Insets hostInsets) {
        viewportWidth = width > 0 ? width : 800;
        viewportHeight = height > 0 ? height : 600;
        viewportInsets = PlayMetrics.hostInsets(hostInsets);
    }

    /**
     * Builds chrome once, then applies {@code model} in place: {@code Label.text}, {@code
     * ColorRect.color}, {@code Button.enabled}, tray letters / icons / selected, history rows, and
     * {@code UiNode.visible}. Does not {@code kit.clear()} on HUD, phase, history, or tray changes.
     */
    public void sync(PvpChromeUi.Model model) {
        if (model == null) {
            throw new NullPointerException("model");
        }
        if (leaves == null) {
            build(model);
        } else {
            apply(model);
        }
        setModal(model);
        layoutAnchored();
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
        return button(leafId).bounds();
    }

    /** Retained composed history row. */
    public PvpChromeUi.HistoryRow historyRow(int index) {
        if (leaves == null) {
            throw new IllegalStateException("pvp chrome not built");
        }
        if (index < 0 || index >= leaves.historyRows.size()) {
            throw new IllegalArgumentException("history row index out of range: " + index);
        }
        return leaves.historyRows.get(index);
    }

    /** Retained history Scroll after layout. */
    public UiBounds historyBounds() {
        layoutAnchored();
        if (leaves == null) {
            throw new IllegalStateException("pvp chrome not built");
        }
        return leaves.history.bounds();
    }

    /** Retained chrome Label for the given HUD id. */
    public Label label(String leafId) {
        if (leafId == null) {
            throw new NullPointerException("leafId");
        }
        if (leaves == null) {
            throw new IllegalStateException("pvp chrome not built");
        }
        if (PvpChromeUi.ID_HUD_PRACTICE.equals(leafId)) {
            return leaves.practice;
        }
        if (PvpChromeUi.ID_HUD_MISS.equals(leafId)) {
            return leaves.miss;
        }
        if (PvpChromeUi.ID_HUD_PROBE.equals(leafId)) {
            return leaves.probe;
        }
        if (PvpChromeUi.ID_HUD_DEDUCTION.equals(leafId)) {
            return leaves.deduction;
        }
        if (PvpChromeUi.ID_RESULT_DEDUCTION.equals(leafId)) {
            if (modalLeaves == null) {
                throw new IllegalStateException("pvp chrome not built");
            }
            return modalLeaves.resultDeduction;
        }
        if (PvpChromeUi.ID_LEAVE_CONFIRM_COPY.equals(leafId)) {
            if (modalLeaves == null) {
                throw new IllegalStateException("pvp chrome not built");
            }
            return modalLeaves.leaveCopy;
        }
        throw new IllegalArgumentException("unknown pvp chrome label id: " + leafId);
    }

    /** Retained chrome Button for the given tap id. */
    public Button button(String leafId) {
        if (leafId == null) {
            throw new NullPointerException("leafId");
        }
        Button button = buttonsById.get(leafId);
        if (button == null) {
            throw new IllegalArgumentException("unknown pvp chrome id: " + leafId);
        }
        return button;
    }

    public UiBounds dockBounds(String dockId) {
        if (dockId == null) {
            throw new NullPointerException("dockId");
        }
        layoutAnchored();
        if (leaves == null) {
            throw new IllegalStateException("pvp chrome not built");
        }
        if (PvpChromeUi.ID_TOP.equals(dockId)) {
            return leaves.top.bounds();
        }
        if (PvpChromeUi.ID_BOTTOM.equals(dockId)) {
            return leaves.bottom.bounds();
        }
        throw new IllegalArgumentException("unknown pvp dock id: " + dockId);
    }

    /** Overlay-pixel height of the TOP dock after layout. */
    public int topBandHeight() {
        layoutAnchored();
        if (leaves == null || leaves.top.bounds() == null) {
            return 0;
        }
        UiBounds top = leaves.top.bounds();
        return Math.max(0, Math.round(top.y + top.height));
    }

    /** Overlay-pixel height of the BOTTOM dock after layout. */
    public int bottomBandHeight() {
        layoutAnchored();
        if (leaves == null || leaves.bottom.bounds() == null) {
            return 0;
        }
        UiBounds bottom = leaves.bottom.bounds();
        return Math.max(0, Math.round(viewportHeight - bottom.y));
    }

    /** True when {@code (x, y)} sits on a PvP chrome control, including min-hit expansion. */
    public boolean hitsControl(float x, float y) {
        layoutAnchored();
        if (leaveConfirmOpen || resultOpen) {
            return true;
        }
        for (Button button : buttonsById.values()) {
            if (isModalButton(button) || !button.visible()) {
                continue;
            }
            UiBounds bounds = button.bounds();
            if (bounds != null
                    && bounds.expandToMinSize(PlayMetrics.MIN_HIT).contains(x, y)) {
                return true;
            }
        }
        if (leaves != null) {
            if (hitsNode(leaves.history, x, y)
                    || hitsNode(leaves.top, x, y)
                    || hitsNode(leaves.bottom, x, y)) {
                return true;
            }
            for (int i = 0; i < leaves.historyRows.size(); i++) {
                PvpChromeUi.HistoryRow row = leaves.historyRows.get(i);
                if (row.box.visible() && hitsNode(row.mark, x, y)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean hitsNode(UiNode node, float x, float y) {
        if (node == null || !node.visible()) {
            return false;
        }
        UiBounds bounds = node.bounds();
        return bounds != null && bounds.contains(x, y);
    }

    public void clear() {
        buttonsById.clear();
        leaves = null;
        modalLeaves = null;
        leaveConfirmOpen = false;
        resultOpen = false;
        kit.clear();
    }

    private void apply(PvpChromeUi.Model model) {
        seedFakeMeasures(model);
        PvpChromeUi.apply(leaves, model);
    }

    private void build(PvpChromeUi.Model model) {
        buttonsById.clear();
        kit.clear();
        kit.bindMeasure(measureFont);
        seedFakeMeasures(model);
        leaves = PvpChromeUi.build(kit, model);
        remember(leaves);
        modalLeaves = PvpChromeUi.buildModal(kit);
        rememberButton(modalLeaves.stay);
        rememberButton(modalLeaves.leave);
        rememberButton(modalLeaves.rematch);
        rememberButton(modalLeaves.hub);
    }

    private void setModal(PvpChromeUi.Model model) {
        leaveConfirmOpen = model.leaveConfirmOpen && !model.resultOpen();
        resultOpen = model.resultOpen() && !leaveConfirmOpen;
        if (modalLeaves != null) {
            PvpChromeUi.applyModal(modalLeaves, model);
        }
    }

    private boolean isModalButton(Button button) {
        return modalLeaves != null
                && (button == modalLeaves.stay
                        || button == modalLeaves.leave
                        || button == modalLeaves.rematch
                        || button == modalLeaves.hub);
    }

    private void seedFakeMeasures(PvpChromeUi.Model model) {
        if (kit instanceof io.github.worldsmiths.core.ui.FakeUiKit) {
            PvpChromeUi.seedFakeMeasures(
                    (io.github.worldsmiths.core.ui.FakeUiKit) kit, model);
        }
    }

    private void layoutAnchored() {
        float scale = PlayMetrics.uiScale(viewportWidth);
        Insets safe = PlayMetrics.hostInsets(viewportInsets);
        kit.setViewport(viewportWidth, viewportHeight, safe, scale);
        // Scroll layout uses requested viewportHeight as overlay pixels and does not
        // multiply uiScale. Labels, pad, and gaps do scale, so Last 3 needs
        // HISTORY_VIEW_HEIGHT * uiScale or later rows clip at the TOP dock.
        if (leaves != null) {
            leaves.history.viewportHeight(PvpChromeUi.HISTORY_VIEW_HEIGHT * scale);
        }
        kit.layout();
    }

    private void remember(PvpChromeUi.ChromeLeaves leaves) {
        rememberButton(leaves.leave);
        rememberButton(leaves.ready);
        rememberButton(leaves.fire);
        rememberButton(leaves.guess);
        rememberButton(leaves.cont);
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
