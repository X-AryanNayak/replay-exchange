package com.replayexchange.matchingengine;

import static org.junit.jupiter.api.Assertions.*;

import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.*;
import java.nio.file.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

class PluginExtensionTest {
  @TempDir Path directory;

  /** Verifies that copy configuration. A disagreement fails the automated check. */
  private void copyConfiguration() throws Exception {
    try (var files = Files.list(Path.of("../config"))) {
      for (Path file : files.toList())
        if (file.toString().endsWith(".yml"))
          Files.copy(file, directory.resolve(file.getFileName()));
    }
  }

  /**
   * Verifies that external component and yaml enable aflow without kernel changes. A disagreement
   * fails the automated check.
   */
  @Test
  void externalComponentAndYamlEnableAFlowWithoutKernelChanges() throws Exception {
    copyConfiguration();
    ObjectMapper mapper = new ObjectMapper();
    JsonNode matrix = mapper.readTree(directory.resolve("compat-matrix.yml").toFile());
    for (JsonNode row : matrix.path("rows"))
      if (row.path("ord-type").asText().equals("2")) ((ArrayNode) row.path("tifs")).add("5");
    mapper.writeValue(directory.resolve("compat-matrix.yml").toFile(), matrix);
    JsonNode profiles = mapper.readTree(directory.resolve("order-profiles.yml").toFile());
    ((ArrayNode) profiles.path("profiles"))
        .add(
            mapper.readTree(
                "{\"id\":\"tif_custom_test\",\"when\":{\"tif\":[\"5\"]},\"use\":[\"tif_custom_test\"]}"));
    mapper.writeValue(directory.resolve("order-profiles.yml").toFile(), profiles);
    assertThrows(
        IllegalArgumentException.class,
        () -> {
          try (var fixture = new EngineFixture(directory)) {}
        });
    try (var fixture = new EngineFixture(directory, "com.replayexchange.customflow")) {
      fixture.order(-3, 1, '2', '2', '0', 10, 10000);
      fixture.order(1, 1, '1', '2', '5', 10, 10000);
      assertEquals('4', fixture.order(1, 1).status);
      assertEquals(10, fixture.order(-3, 1).leavesQty);
    }
  }

  /**
   * Verifies that conflicting time in force slots fail at startup. A disagreement fails the
   * automated check.
   */
  @Test
  void conflictingTimeInForceSlotsFailAtStartup() throws Exception {
    copyConfiguration();
    ObjectMapper mapper = new ObjectMapper();
    JsonNode profiles = mapper.readTree(directory.resolve("order-profiles.yml").toFile());
    ((ArrayNode) profiles.path("profiles"))
        .add(mapper.readTree("{\"id\":\"bad\",\"when\":{\"tif\":[\"0\"]},\"use\":[\"tif_gtc\"]}"));
    mapper.writeValue(directory.resolve("order-profiles.yml").toFile(), profiles);
    assertThrows(
        IllegalArgumentException.class,
        () -> {
          try (var fixture = new EngineFixture(directory)) {}
        });
  }
}
