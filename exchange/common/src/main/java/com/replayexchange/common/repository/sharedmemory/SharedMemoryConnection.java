package com.replayexchange.common.repository.sharedmemory;

import java.io.IOException;
import java.nio.MappedByteBuffer;
import java.nio.channels.*;
import java.nio.file.*;
import java.util.*;
import org.agrona.IoUtil;
import org.agrona.concurrent.UnsafeBuffer;
import org.agrona.concurrent.broadcast.*;
import org.agrona.concurrent.ringbuffer.*;

/** Maps an initialized IPC generation and owns its mapping/attachment lifetime. */
public final class SharedMemoryConnection implements AutoCloseable {
  private final Map<String, MappedByteBuffer> mappingsByName = new HashMap<>();
  private final FileChannel leaseChannel;
  private final FileLock leaseLock;

  /**
   * Attach only to a compatible fully initialized directory.
   *
   * @param directory IPC root
   * @throws IOException missing, incompatible or malformed files
   */
  public SharedMemoryConnection(Path directory) throws IOException {
    leaseChannel =
        FileChannel.open(
            directory.resolve("attach.lock"), StandardOpenOption.READ, StandardOpenOption.WRITE);
    // A unique byte range permits multiple independent readers in the same JVM tests too.
    FileLock acquiredLock = null;
    for (int slot = 1; slot < 1024 && acquiredLock == null; slot++) {
      try {
        acquiredLock = leaseChannel.tryLock(slot, 1, true);
      } catch (OverlappingFileLockException ignored) {
        /* Another local mapping owns this byte. */
      }
    }
    if (acquiredLock == null) {
      leaseChannel.close();
      throw new IOException("IPC is being initialized");
    }
    leaseLock = acquiredLock;
    try {
      if (!Files.readString(directory.resolve("ready"))
          .equals(Integer.toString(SharedMemoryLayout.VERSION)))
        throw new IOException("IPC version mismatch");
      for (var entry : SharedMemoryLayout.files().entrySet()) {
        Path file = directory.resolve(entry.getKey());
        if (Files.size(file) != entry.getValue())
          throw new IOException("Invalid IPC size: " + file);
        mappingsByName.put(entry.getKey(), IoUtil.mapExistingFile(file.toFile(), entry.getKey()));
      }
    } catch (Exception error) {
      close();
      throw error;
    }
  }

  /**
   * Access a mapped atomic buffer.
   *
   * @param name manifest file
   * @return buffer view
   */
  public UnsafeBuffer buffer(String name) {
    return new UnsafeBuffer(Objects.requireNonNull(mappingsByName.get(name), name));
  }

  /**
   * Create a ring view; only its designated thread may produce/consume.
   *
   * @param name pipe name
   * @return SPSC ring
   */
  public OneToOneRingBuffer pipe(String name) {
    return new OneToOneRingBuffer(buffer(name));
  }

  /**
   * Create an independent event cursor.
   *
   * @return copying receiver that detects overwritten events
   */
  public CopyBroadcastReceiver receiver() {
    return new CopyBroadcastReceiver(new BroadcastReceiver(buffer("events_broadcast.dat")));
  }

  /**
   * Create the engine's sole transmitter.
   *
   * @return broadcast writer
   */
  public BroadcastTransmitter transmitter() {
    return new BroadcastTransmitter(buffer("events_broadcast.dat"));
  }

  /**
   * Unmap all buffers and release the attachment lease.
   *
   * @throws IOException close failure
   */
  public void close() throws IOException {
    mappingsByName.values().forEach(IoUtil::unmap);
    mappingsByName.clear();
    leaseLock.close();
    leaseChannel.close();
  }
}
