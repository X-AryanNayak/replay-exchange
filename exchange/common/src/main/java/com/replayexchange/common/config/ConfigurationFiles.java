package com.replayexchange.common.config;

import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import java.io.IOException;
import java.nio.file.*;

/** Reads external YAML once at startup; missing or malformed facts fail startup. */
public final class ConfigurationFiles {
  private final Path directory;
  private final ObjectMapper mapper = new ObjectMapper(new YAMLFactory());

  /**
   * Store the config root.
   *
   * @param directory external configuration directory
   */
  public ConfigurationFiles(Path directory) {
    this.directory = directory;
  }

  /**
   * Read a configuration tree.
   *
   * @param name file name
   * @return parsed tree
   * @throws IOException unreadable input
   */
  public JsonNode read(String name) throws IOException {
    return mapper.readTree(directory.resolve(name).toFile());
  }
}
