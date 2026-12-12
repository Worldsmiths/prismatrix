package io.github.worldsmiths.prismatrix;

import static org.junit.jupiter.api.Assertions.fail;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/** AC1 gate: game main sources must not retain pre-pin engine APIs. */
class PinEraApiSourcesTest {

    private static final String[] FORBIDDEN_SUBSTRINGS = {
        "thin3d",
        "createScene",
        ".traySlot(",
        "kit.swatch",
        "draw2d().dispose"
    };

    @Test
    void mainSourcesOmitPinEraEngineApis() throws IOException {
        Path mainRoot =
                Paths.get("src/main/java/io/github/worldsmiths/prismatrix").toAbsolutePath();
        List<String> violations = new ArrayList<String>();
        try (Stream<Path> paths = Files.walk(mainRoot)) {
            paths.filter(p -> p.toString().endsWith(".java"))
                    .forEach(
                            path -> {
                                try {
                                    String text =
                                            new String(
                                                    Files.readAllBytes(path),
                                                    StandardCharsets.UTF_8);
                                    for (String needle : FORBIDDEN_SUBSTRINGS) {
                                        if (text.contains(needle)) {
                                            violations.add(
                                                    mainRoot.relativize(path)
                                                            + ": contains \""
                                                            + needle
                                                            + "\"");
                                        }
                                    }
                                } catch (IOException e) {
                                    throw new RuntimeException(e);
                                }
                            });
        }
        if (!violations.isEmpty()) {
            fail(String.join(System.lineSeparator(), violations));
        }
    }
}