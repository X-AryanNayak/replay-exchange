package com.replayexchange.common.config;

import java.nio.file.Path;

/** Resolves one shared-memory root for every process, independent of module working directories. */
public record SharedMemoryPaths(Path directory) {
  /**
   * Resolve a known file within the configured root.
   *
   * @param name file name
   * @return absolute path
   */
  public Path resolve(String name) {
    return directory.toAbsolutePath().normalize().resolve(name);
  }
}
