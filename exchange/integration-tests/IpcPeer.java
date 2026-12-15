import com.replayexchange.common.codec.ControlCommandCodec;
import com.replayexchange.common.codec.DepthCodec;
import com.replayexchange.common.codec.ExecutionEventCodec;
import com.replayexchange.common.codec.OrderHistoryCodec;
import com.replayexchange.common.repository.sharedmemory.SharedClockView;
import com.replayexchange.common.repository.sharedmemory.SharedMemoryConnection;
import java.nio.file.Path;
import org.agrona.concurrent.UnsafeBuffer;

/** Synthetic IPC peer for service verification only. It does not match or validate any order. */
class IpcPeer {
  /**
   * Create the main from the supplied settings.
   *
   * @param args args supplied for this operation
   */
  public static void main(String[] args) throws Exception {
    try (var channel = new SharedMemoryConnection(Path.of(args[0]))) {
      var transmitter = channel.transmitter();
      var buffer = new UnsafeBuffer(new byte[32768]);
      var clock = new SharedClockView(channel.buffer("clock.dat"));
      var control = channel.pipe("pipe_control.dat");
      long[] sequence = {1};
      while (true) {
        ExecutionEventCodec.encode(
            buffer,
            0,
            5,
            0,
            0,
            0,
            0,
            0,
            0,
            0,
            0,
            0,
            0,
            0,
            0,
            0,
            0,
            clock.simTimeMs(),
            sequence[0]++,
            0);
        transmitter.transmit(1, buffer, 0, 128);
        control.read(
            (type, source, offset, length) -> {
              if (type == 21) {
                transmitter.transmit(21, source, offset, length);
                return;
              }
              int command = ControlCommandCodec.commandType(source, offset);
              long id = ControlCommandCodec.correlationId(source, offset);
              if (command == 6) {
                ExecutionEventCodec.encode(
                    buffer,
                    0,
                    6,
                    0,
                    0,
                    0,
                    0,
                    0,
                    0,
                    0,
                    0,
                    0,
                    0,
                    0,
                    0,
                    0,
                    0,
                    clock.simTimeMs(),
                    sequence[0]++,
                    0);
                transmitter.transmit(1, buffer, 0, 128);
              }
              if (command == 1) {
                DepthCodec.header(buffer, 0, clock.simTimeMs(), sequence[0]++);
                DepthCodec.level(buffer, true, 0, 9995, 50, 1);
                DepthCodec.level(buffer, false, 0, 10005, 50, 1);
                transmitter.transmit(20, buffer, 0, 512);
                ExecutionEventCodec.encode(
                    buffer,
                    0,
                    2,
                    1,
                    0,
                    'F',
                    '1',
                    0,
                    10,
                    123,
                    0,
                    100,
                    10,
                    10000,
                    10,
                    10,
                    10000,
                    clock.simTimeMs(),
                    sequence[0]++,
                    500);
                transmitter.transmit(1, buffer, 0, 128);
                int bytes =
                    OrderHistoryCodec.encode(
                        buffer,
                        "{\"kind\":\"order\",\"sessionId\":1,\"orderId\":10,\"clOrdId\":\"SMOKE-1\",\"symbol\":\"TCS\",\"side\":\"1\",\"rawIn\":\"35=D|11=SMOKE-1|\"}");
                transmitter.transmit(21, buffer, 0, bytes);
              }
              ExecutionEventCodec.encode(
                  buffer,
                  0,
                  4,
                  0,
                  0,
                  0,
                  0,
                  0,
                  0,
                  0,
                  0,
                  id,
                  0,
                  0,
                  0,
                  0,
                  0,
                  clock.simTimeMs(),
                  sequence[0]++,
                  0);
              transmitter.transmit(1, buffer, 0, 128);
            });
        channel.pipe("pipe_anchor.dat").read((type, source, offset, length) -> {});
        channel.pipe("pipe_ambient.dat").read((type, source, offset, length) -> {});
        Thread.sleep(20);
      }
    }
  }
}
