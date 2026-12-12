package io.github.worldsmiths.prismatrix;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.junit.jupiter.api.Test;

/** AC11: CI wires Android debug packaging without claiming phone play Done. */
class CiAndroidPackagingContractTest {

    @Test
    void ciWorkflowAssemblesDebugAndUploadsApkArtifact() throws IOException {
        Path workflow = Paths.get("..", ".github/workflows/ci.yml").toAbsolutePath().normalize();
        String yaml = new String(Files.readAllBytes(workflow), StandardCharsets.UTF_8);
        assertTrue(yaml.contains(":android:assembleDebug"), yaml);
        assertTrue(yaml.contains("upload-artifact"), yaml);
        assertTrue(yaml.contains("ws-assert-android-apk") || yaml.contains("ws-ship-marker.txt"), yaml);
    }

    @Test
    void ciPackagingJobDocumentsPackagingIsNotPhonePlayDone() throws IOException {
        Path workflow = Paths.get("..", ".github/workflows/ci.yml").toAbsolutePath().normalize();
        String yaml = new String(Files.readAllBytes(workflow), StandardCharsets.UTF_8).toLowerCase();
        assertTrue(yaml.contains("android-debug-packaging"), yaml);
        assertTrue(
                yaml.contains("not phone play done"),
                "packaging lane must state CI is not phone play Done");
    }
}