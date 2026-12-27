package io.github.worldsmiths.prismatrix;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.worldsmiths.prismatrix.pvp.PvpChromeUi;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.junit.jupiter.api.Test;

/** AC1 / V1: CI checks out engine 288e561; pin commit keeps today's tray labels. */
class CiEnginePinContractTest {

    private static final String CONSUME_PIN =
            "288e5614a17abcd026efcdb28345e3482b6e82fa";
    private static final String PREVIOUS_PIN =
            "8bf8ee55a05dd8d221bf50cce36eab0e1f21e349";

    @Test
    void ciPinsEngine288e561BeforeChromeConsume() throws IOException {
        Path workflow = Paths.get("..", ".github/workflows/ci.yml").toAbsolutePath().normalize();
        String yaml = new String(Files.readAllBytes(workflow), StandardCharsets.UTF_8);
        assertTrue(
                yaml.contains("WORLDSMITHS_ENGINE_REF: " + CONSUME_PIN),
                "CI must pin engine "
                        + CONSUME_PIN
                        + " before chrome consume; ci.yml still names 8bf8ee55");
        assertFalse(
                yaml.contains(PREVIOUS_PIN),
                "CI must not still pin " + PREVIOUS_PIN);
    }

    @Test
    void pinCommitKeepsTodaysTrayOrbLabel() {
        assertEquals(
                "1",
                PvpChromeUi.LABEL_ORB_1,
                "pin commit keeps LABEL_ORB_1 = \"1\" until consume");
    }
}
