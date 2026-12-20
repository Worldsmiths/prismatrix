package io.github.worldsmiths.prismatrix.scenes;

import io.github.worldsmiths.core.ui.UiActions;
import io.github.worldsmiths.core.ui.UiHit;
import io.github.worldsmiths.core.ui.UiKit;
import io.github.worldsmiths.core.ui.UiPointers;
import io.github.worldsmiths.prismatrix.menu.MenuUiController;

/** Shared UiKit overlay polling for hub and stub menu destinations. */
abstract class MenuSceneController implements SceneController {

    final MenuUiController menuUi(SceneRuntime runtime) {
        return runtime.game().menuUi();
    }

    @Override
    public final boolean pollsMenuUi() {
        return true;
    }

    @Override
    public final void render(SceneRuntime runtime) {
        // Menus draw from renderOverlay only.
    }

    @Override
    public final void renderOverlay(SceneRuntime runtime) {
        MenuUiController ui = menuUi(runtime);
        int[] size = runtime.overlaySize();
        ui.setViewport(size[0], size[1], runtime.overlayInsets());
        ui.draw(runtime.services().draw2d(), runtime.font());
    }

    protected void pollMenuInput(SceneRuntime runtime, MenuUiController ui) {
        UiKit kit = runtime.services().uiKit();
        UiActions.poll(runtime.services().actions(), kit.focusScope());
        UiHit hit = UiPointers.poll(runtime.services().input(), kit);
        dispatchHit(runtime, ui, hit);
        if (runtime.services().actions().justPressed("ui_accept")) {
            dispatchHit(runtime, ui, kit.focusScope().activateFocused());
        }
    }

    protected abstract void rebuildMenu(SceneRuntime runtime, MenuUiController ui);

    protected abstract void dispatchMenuId(SceneRuntime runtime, String id);

    private void dispatchHit(SceneRuntime runtime, MenuUiController ui, UiHit hit) {
        if (hit == null || !hit.activated() || hit.id() == null) {
            return;
        }
        dispatchMenuId(runtime, hit.id());
    }
}