package io.github.worldsmiths.prismatrix.scenes;

/** Code-built scene hop unit; one instance per destination. */
public interface SceneController {

    /** Value for {@code services.scenes().switchTo(new Scene(name()))}. */
    String name();

    void onEnter(SceneRuntime runtime);

    void onExit(SceneRuntime runtime);

    void update(SceneRuntime runtime, float delta);

    /** World pass (board / retained scene backing). */
    void render(SceneRuntime runtime);

    /** When {@code true}, {@link PrismatrixGame} polls {@code UiActions} / {@code UiPointers}. */
    boolean pollsMenuUi();

    /** UiKit overlay pass at graphics size (menus or play chrome). */
    default void renderOverlay(SceneRuntime runtime) {}
}