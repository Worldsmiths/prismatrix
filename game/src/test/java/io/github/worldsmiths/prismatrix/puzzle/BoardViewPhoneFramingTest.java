package io.github.worldsmiths.prismatrix.puzzle;

import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.worldsmiths.core.d3.FakeD3;
import io.github.worldsmiths.prismatrix.PlayMetrics;
import org.junit.jupiter.api.Test;

/**
 * Phone FIT logical is portrait; the ortho view must contain the square board plus port strips so
 * edge ports are not trimmed.
 */
class BoardViewPhoneFramingTest {

    @Test
    void phoneLogicalViewportContainsBoardAndPortStrips() {
        FakeD3 d3 = new FakeD3();
        int grid = 6;
        BoardView board = new BoardView(d3, grid);
        board.ensureSized(PlayMetrics.LOGICAL_WIDTH, PlayMetrics.LOGICAL_HEIGHT);

        float footprint =
                BoardPlane.boardExtent(grid) + 2f * BoardPlane.portStripMargin(grid);
        FakeD3.Command ortho = null;
        for (FakeD3.Command c : d3.commands()) {
            if (c.kind == FakeD3.Command.Kind.CREATE_ORTHO_CAMERA) {
                ortho = c;
            }
        }
        assertTrue(ortho != null, "ortho camera created");
        float worldW = ortho.x;
        float worldH = ortho.y;
        assertTrue(
                worldW + 1e-3f >= footprint,
                "ortho width must cover board+ports (was "
                        + worldW
                        + ", need >= "
                        + footprint
                        + ") — ports trimmed on portrait");
        assertTrue(
                worldH + 1e-3f >= footprint,
                "ortho height must cover board+ports (was "
                        + worldH
                        + ", need >= "
                        + footprint
                        + ")");
        float aspect = (float) PlayMetrics.LOGICAL_WIDTH / (float) PlayMetrics.LOGICAL_HEIGHT;
        assertTrue(
                Math.abs(worldW / worldH - aspect) < 1e-3f,
                "ortho aspect must match logical viewport");
    }
}
