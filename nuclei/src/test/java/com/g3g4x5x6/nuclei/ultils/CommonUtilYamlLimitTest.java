package com.g3g4x5x6.nuclei.ultils;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class CommonUtilYamlLimitTest {

    @TempDir
    Path tempDir;

    @Test
    void loadsTemplateLargerThanSnakeYamlDefaultLimit() throws Exception {
        // Default SnakeYAML limit is 3 MiB. Build a valid YAML document above that.
        String padding = "a".repeat(3 * 1024 * 1024 + 1024);
        String yaml = "id: oversized-template\ninfo:\n  name: Oversized\n  severity: info\npadding: \"" + padding + "\"\n";
        Path file = tempDir.resolve("oversized.yaml");
        Files.writeString(file, yaml, StandardCharsets.UTF_8);

        LinkedHashMap loaded = CommonUtil.getMapFromYaml(file.toString());
        assertNotNull(loaded);
        assertEquals("oversized-template", loaded.get("id"));
    }

    @Test
    void loadsNormalTemplate() throws Exception {
        Path file = tempDir.resolve("normal.yaml");
        Files.writeString(file, "id: normal\ninfo:\n  name: Normal\n", StandardCharsets.UTF_8);
        LinkedHashMap loaded = CommonUtil.getMapFromYaml(file.toString());
        assertEquals("normal", loaded.get("id"));
    }
}
