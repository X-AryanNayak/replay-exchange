package com.replayexchange.common.repository.sharedmemory;

import java.io.IOException;
import java.nio.channels.*;
import java.nio.file.*;
import java.util.*;
import org.agrona.IoUtil;

/** Owns an exclusive process lock and initializes a fresh run; attachers hold shared leases. */
public final class SharedMemoryInitializer implements AutoCloseable {
  private FileChannel leaseChannel;
  private FileLock leaseLock;

  /**
   * Allocate and zero all files, then publish the version marker last.
   *
   * @param directory IPC root
   * @throws IOException active process or inaccessible files
   */
  public void allocateAll(Path directory) throws IOException {
    Files.createDirectories(directory);
    leaseChannel =
        FileChannel.open(
            directory.resolve("owner.lock"), StandardOpenOption.CREATE, StandardOpenOption.WRITE);
    try {
      leaseLock = leaseChannel.tryLock();
    } catch (OverlappingFileLockException error) {
      leaseChannel.close();
      throw new IOException("Control already owns this shared-memory directory", error);
    }
    if (leaseLock == null) {
      close();
      throw new IOException("Control already owns this shared-memory directory");
    }
    // Exclusive initialization prevents replacement while another process has attached.
    try (FileChannel attachChannel =
            FileChannel.open(
                directory.resolve("attach.lock"),
                StandardOpenOption.CREATE,
                StandardOpenOption.READ,
                StandardOpenOption.WRITE);
        FileLock initializationLock = attachChannel.tryLock()) {
      if (initializationLock == null)
        throw new IOException("Stop all attached processes before initializing a new run");
      Files.deleteIfExists(directory.resolve("ready"));
      for (var entry : SharedMemoryLayout.files().entrySet()) {
        var mapped =
            IoUtil.mapNewFile(directory.resolve(entry.getKey()).toFile(), entry.getValue(), true);
        mapped.force();
        IoUtil.unmap(mapped);
      }
      Files.writeString(directory.resolve("ready"), Integer.toString(SharedMemoryLayout.VERSION));
    } catch (Exception error) {
      close();
      throw error;
    }
  }

  /**
   * Release the owner's lease after all writers have stopped.
   *
   * @throws IOException close failure
   */
  public void close() throws IOException {
    if (leaseLock != null) leaseLock.close();
    if (leaseChannel != null) leaseChannel.close();
  }
}
