package io.github.worldsmiths.prismatrix;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.junit.jupiter.api.Test;

/** AC11: mobile targets lock portrait via Worldsmiths settings DSL. */
class MobilePortraitLockContractTest {

    @Test
    void settingsLockPortraitOnAndroidAndIos() throws IOException {
        Path settings = Paths.get("..", "settings.gradle.kts").toAbsolutePath().normalize();
        String kts = new String(Files.readAllBytes(settings), StandardCharsets.UTF_8);
        assertTrue(kts.contains("orientationLandscape.set(false)"), kts);
        assertTrue(kts.contains("android {"), kts);
        assertTrue(kts.contains("ios {"), kts);
    }
}