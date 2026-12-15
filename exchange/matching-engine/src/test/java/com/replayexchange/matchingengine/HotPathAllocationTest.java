package com.replayexchange.matchingengine;

import static org.junit.jupiter.api.Assertions.*;

import java.lang.management.ManagementFactory;
import java.nio.file.Path;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

class HotPathAllocationTest {
  /**
   * Verifies that warmed limit match path does not allocate per order. A disagreement fails the
   * automated check.
   */
  @Test
  void warmedLimitMatchPathDoesNotAllocatePerOrder() throws Exception {
    var bean = (com.sun.management.ThreadMXBean) ManagementFactory.getThreadMXBean();
    Assumptions.assumeTrue(bean.isThreadAllocatedMemorySupported());
    bean.setThreadAllocatedMemoryEnabled(true);
    try (var fixture = new EngineFixture(Path.of("../config"), null, 20000)) {
      fixture.shouldCapture = false;
      for (int index = 1; index <= 10000; index++)
        fixture.order(-3, index, index % 2 == 0 ? '1' : '2', '2', '0', 1, 10000);
      long thread = Thread.currentThread().threadId();
      long before = bean.getThreadAllocatedBytes(thread);
      for (int index = 10001; index <= 15000; index++)
        fixture.order(-3, index, index % 2 == 0 ? '1' : '2', '2', '0', 1, 10000);
      long allocated = bean.getThreadAllocatedBytes(thread) - before;
      assertTrue(allocated <= 1024, "Warmed 5000-order path allocated " + allocated + " bytes");
      assertEquals(15000, fixture.engine.ledger.size());
    }
  }
}
