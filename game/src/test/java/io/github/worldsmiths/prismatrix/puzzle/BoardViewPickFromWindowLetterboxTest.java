package io.github.worldsmiths.prismatrix.puzzle;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import io.github.worldsmiths.core.EngineException;
import io.github.worldsmiths.core.d3.D3;
import io.github.worldsmiths.core.d3.Environment;
import io.github.worldsmiths.core.d3.FakeD3;
import io.github.worldsmiths.core.d3.Model;
import io.github.worldsmiths.core.d3.ModelBatch;
import io.github.worldsmiths.core.d3.ModelBuilder;
import io.github.worldsmiths.core.d3.ModelInstance;
import io.github.worldsmiths.core.d3.OrthographicCamera;
import io.github.worldsmiths.core.d3.PerspectiveCamera;
import io.github.worldsmiths.core.d3.Ray;
import io.github.worldsmiths.core.d3.ShaderMaterial;
import io.github.worldsmiths.core.d3.Vec3;
import io.github.worldsmiths.core.viewport.DefaultViewport;
import io.github.worldsmiths.core.viewport.PresentRect;
import io.github.worldsmiths.core.viewport.Viewport;
import io.github.worldsmiths.prismatrix.PlayMetrics;
import org.junit.jupiter.api.Test;

/**
 * Desktop play FIT letterbox: {@link BoardView#pickFromWindow} then Gdx-style present-rect remap in
 * {@code Camera#getPickRay} (same seam as {@code Presentation.onTap}).
 */
class BoardViewPickFromWindowLetterboxTest {

    @Test
    void clickOnBoardInDesktopPlayPlacesOrSelectsInsteadOfPickOutsidePresentRectLetterboxGutterMiss() {
        DefaultViewport viewport = new DefaultViewport();
        PlayMetrics.configurePhoneViewport(viewport);
        // Desktop-like FIT letterbox vs logical 360×640 (gutter present; board centre still inside).
        viewport.onWindowResize(1280, 720);

        PresentRect present = viewport.presentRect();
        assertNotNull(present);
        float windowX = present.x + present.width * 0.5f;
        float windowY = present.y + present.height * 0.5f;

        FakeD3 fake = new FakeD3();
        // FakeD3 ortho pick is parallel to the board plane; seed a downward ray onto a cell.
        fake.seedPickRay(
                new Ray(
                        new Vec3(BoardPlane.cellCenterX(0), 10f, BoardPlane.cellCenterZ(0)),
                        new Vec3(0f, -1f, 0f)));
        BoardView board = new BoardView(new GdxLikePresentRectRemappingD3(fake, viewport), 6);
        board.ensureSized(PlayMetrics.LOGICAL_WIDTH, PlayMetrics.LOGICAL_HEIGHT);

        BoardView.Pick pick =
                assertDoesNotThrow(
                        () -> board.pickFromWindow(viewport, windowX, windowY),
                        "pick outside present rect (letterbox gutter → miss)");
        assertFalse(
                pick.port() == null && pick.cell() == null,
                "click on the board in desktop play should place/select, not miss");
    }

    /**
     * Mirrors {@code GdxPickRays.fromGdxCamera(..., viewport)}: window pointers remap through the
     * bag present rect; outside present → EngineException with the desktop crash message.
     */
    private static final class GdxLikePresentRectRemappingD3 implements D3 {
        private final FakeD3 inner;
        private final Viewport viewport;

        GdxLikePresentRectRemappingD3(FakeD3 inner, Viewport viewport) {
            this.inner = inner;
            this.viewport = viewport;
        }

        @Override
        public PerspectiveCamera createPerspectiveCamera(
                float fieldOfViewY, float viewportWidth, float viewportHeight) {
            return inner.createPerspectiveCamera(fieldOfViewY, viewportWidth, viewportHeight);
        }

        @Override
        public OrthographicCamera createOrthographicCamera(
                float viewportWidth, float viewportHeight) {
            return new RemappingOrtho(
                    inner.createOrthographicCamera(viewportWidth, viewportHeight), viewport);
        }

        @Override
        public Environment createEnvironment() {
            return inner.createEnvironment();
        }

        @Override
        public ModelBuilder createModelBuilder() {
            return inner.createModelBuilder();
        }

        @Override
        public ModelBatch createModelBatch() {
            return inner.createModelBatch();
        }

        @Override
        public ModelInstance createInstance(Model model) {
            return inner.createInstance(model);
        }

        @Override
        public Model createModelFromLoaded(String path) {
            return inner.createModelFromLoaded(path);
        }

        @Override
        public ShaderMaterial createShaderMaterial(String vertexPath, String fragmentPath) {
            return inner.createShaderMaterial(vertexPath, fragmentPath);
        }
    }

    private static final class RemappingOrtho implements OrthographicCamera {
        private final OrthographicCamera inner;
        private final Viewport viewport;

        RemappingOrtho(OrthographicCamera inner, Viewport viewport) {
            this.inner = inner;
            this.viewport = viewport;
        }

        @Override
        public void setNear(float near) {
            inner.setNear(near);
        }

        @Override
        public void setFar(float far) {
            inner.setFar(far);
        }

        @Override
        public void setPosition(float x, float y, float z) {
            inner.setPosition(x, y, z);
        }

        @Override
        public void setUp(float x, float y, float z) {
            inner.setUp(x, y, z);
        }

        @Override
        public void lookAt(float x, float y, float z) {
            inner.lookAt(x, y, z);
        }

        @Override
        public void setViewportSize(float viewportWidth, float viewportHeight) {
            inner.setViewportSize(viewportWidth, viewportHeight);
        }

        @Override
        public void update() {
            inner.update();
        }

        @Override
        public Ray getPickRay(float screenX, float screenY) {
            PresentRect present = viewport.presentRect();
            if (present != null && present.width > 0 && present.height > 0) {
                float[] out = new float[2];
                if (!viewport.windowToContent(screenX, screenY, out)) {
                    throw new EngineException(
                            "pick outside present rect (letterbox gutter → miss)");
                }
                return inner.getPickRay(out[0], out[1]);
            }
            return inner.getPickRay(screenX, screenY);
        }
    }
}
