package io.github.worldsmiths.prismatrix;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.junit.jupiter.api.Test;

/** Headed HUD bitmap font must cover spec copy glyphs that currently tofu. */
class HudFontGlyphContractTest {

    @Test
    void hudFontContainsEmDashArrowAndMultiplyGlyphs() throws IOException {
        String fnt = readHudFnt();
        assertTrue(
                hasCharId(fnt, 8212),
                "hud.fnt must contain U+2014 em dash (char id=8212) so Practice, miss, and absorb dash draw");
        assertTrue(
                hasCharId(fnt, 8594),
                "hud.fnt must contain U+2192 arrow (char id=8594) so history path arrows draw");
        assertTrue(
                hasCharId(fnt, 215),
                "hud.fnt must contain U+00D7 multiply (char id=215) so 8×8 and 6×6 board sizes draw");
    }

    private static boolean hasCharId(String fnt, int id) {
        String needle = "char id=" + id + " ";
        return fnt.contains(needle) || fnt.contains("char id=" + id + "\t");
    }

    private static String readHudFnt() throws IOException {
        Path[] candidates =
                new Path[] {
                    Paths.get("assets", "fonts", "hud.fnt"),
                    Paths.get("..", "assets", "fonts", "hud.fnt")
                };
        for (Path candidate : candidates) {
            if (Files.isRegularFile(candidate)) {
                return new String(Files.readAllBytes(candidate), StandardCharsets.UTF_8);
            }
        }
        fail(
                "Could not find assets/fonts/hud.fnt (cwd="
                        + Paths.get("").toAbsolutePath()
                        + ")");
        return "";
    }
}
