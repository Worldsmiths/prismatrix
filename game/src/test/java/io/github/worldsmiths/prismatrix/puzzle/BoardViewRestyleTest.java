package io.github.worldsmiths.prismatrix.puzzle;

import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.worldsmiths.core.FakeEngineServices;
import io.github.worldsmiths.core.d3.FakeD3;
import io.github.worldsmiths.prismatrix.PrismatrixTheme;
import io.github.worldsmiths.prismatrix.optics.BoardState;
import java.util.List;
import org.junit.jupiter.api.Test;

class BoardViewRestyleTest {

    @Test
    void beamsUseStrongerEmissiveThanAlbedo() {
        FakeEngineServices services = new FakeEngineServices();
        PrismatrixTheme.seedFakeTextures(services.textures());
        FakeD3 d3 = services.d3();
        BoardView board = new BoardView(d3, 8);
        board.ensureSized(360, 640);

        boolean found = false;
        for (FakeD3.Command command : d3.commands()) {
            if (command.kind != FakeD3.Command.Kind.CREATE_BOX_EMISSIVE) {
                continue;
            }
            found = true;
            assertTrue(
                    command.emissiveR + 1e-4f >= command.r
                            && command.emissiveG + 1e-4f >= command.g
                            && command.emissiveB + 1e-4f >= command.b
                            && (command.emissiveR > command.r + 0.05f
                                    || command.emissiveG > command.g + 0.05f
                                    || command.emissiveB > command.b + 0.05f
                                    || command.r + command.g + command.b < 0.05f),
                    "beam emissive must read stronger than albedo: albedo="
                            + command.r
                            + ","
                            + command.g
                            + ","
                            + command.b
                            + " emissive="
                            + command.emissiveR
                            + ","
                            + command.emissiveG
                            + ","
                            + command.emissiveB);
        }
        assertTrue(found, "board bind must create emissive beam models");
    }

    @Test
    void boardBindAppliesPackagedAlbedoMaps() {
        FakeEngineServices services = new FakeEngineServices();
        PrismatrixTheme.seedFakeTextures(services.textures());
        FakeD3 d3 = services.d3();
        BoardView board = new BoardView(d3, 8);
        board.ensureSized(360, 640);
        board.renderBoard(BoardState.builder(8).build(), null);

        assertTrue(
                containsAlbedoMap(d3.commands(), PrismatrixTheme.ALBEDO_BOARD),
                "board bind must apply albedo map " + PrismatrixTheme.ALBEDO_BOARD);
        assertTrue(
                containsAlbedoMap(d3.commands(), PrismatrixTheme.ALBEDO_PORT),
                "port pads must apply albedo map " + PrismatrixTheme.ALBEDO_PORT);
    }

    private static boolean containsAlbedoMap(List<FakeD3.Command> commands, String path) {
        for (FakeD3.Command command : commands) {
            if (command.kind == FakeD3.Command.Kind.SET_ALBEDO_MAP && path.equals(command.path)) {
                return true;
            }
        }
        return false;
    }
}
