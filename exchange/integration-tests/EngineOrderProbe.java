import com.replayexchange.common.codec.ExecutionEventCodec;
import com.replayexchange.common.codec.ExecutionInstructions;
import com.replayexchange.common.codec.OptionalOrderFields;
import com.replayexchange.common.codec.OrderCommandCodec;
import com.replayexchange.common.codec.OrderHistoryCodec;
import com.replayexchange.common.repository.sharedmemory.SharedClockView;
import com.replayexchange.common.repository.sharedmemory.SharedMemoryConnection;
import java.nio.file.Path;
import org.agrona.concurrent.UnsafeBuffer;

/** IPC verification client, not a FIX transport or replacement matching engine. */
class EngineOrderProbe {
  /**
   * Submit five real engine orders and relay readable identities after their acknowledgements.
   *
   * @param arguments shared-memory directory as the first argument
   * @throws Exception attachment failure, malformed publication or missing acceptance
   */
  public static void main(String[] arguments) throws Exception {
    try (var channel = new SharedMemoryConnection(Path.of(arguments[0]))) {
      var pipe = channel.pipe("pipe_gateway.dat");
      var receiver = channel.receiver();
      var clock = new SharedClockView(channel.buffer("clock.dat"));
      var buffer = new UnsafeBuffer(new byte[32768]);
      int[] sessions = {2, 1, 2, 1, 1};
      int[] sides = {'2', '1', '2', '1', '1'};
      int[] tifs = {'0', '3', '0', '4', '4'};
      long[] quantities = {10, 25, 10, 25, 10};
      for (int index = 0; index < sessions.length; index++) {
        int session = sessions[index];
        long clientId = 100 + index;
        OrderCommandCodec.encode(
            buffer,
            0,
            1,
            session,
            0,
            sides[index],
            '2',
            tifs[index],
            clientId,
            0,
            quantities[index],
            10000,
            0,
            0,
            0,
            clock.simTimeMs(),
            0,
            0,
            ExecutionInstructions.accountId(session == 1 ? "ACC1" : "ACC2"),
            0,
            OptionalOrderFields.PRICE);
        if (!pipe.write(1, buffer, 0, 160)) throw new AssertionError("Gateway pipe full");
        long[] acceptedOrderId = {0};
        long deadline = System.nanoTime() + 5_000_000_000L;
        while (acceptedOrderId[0] == 0 && System.nanoTime() < deadline) {
          receiver.receive(
              (type, source, offset, length) -> {
                if (type == 1
                    && length == 128
                    && ExecutionEventCodec.clOrdIdHash(source, offset) == clientId
                    && ExecutionEventCodec.sessionId(source, offset) == session
                    && ExecutionEventCodec.execType(source, offset) == '0')
                  acceptedOrderId[0] = ExecutionEventCodec.orderId(source, offset);
              });
          Thread.sleep(5);
        }
        if (acceptedOrderId[0] == 0) throw new AssertionError("No acceptance for " + clientId);
        String name = index == 1 ? "SMOKE-1" : "PROBE-" + index;
        String metadata =
            "{\"kind\":\"order\",\"sessionId\":"
                + session
                + ",\"orderId\":"
                + acceptedOrderId[0]
                + ",\"clOrdId\":\""
                + name
                + "\",\"symbol\":\"TCS\",\"side\":\""
                + (char) sides[index]
                + "\",\"ordType\":\"2\",\"tif\":\""
                + (char) tifs[index]
                + "\",\"qty\":"
                + quantities[index]
                + ",\"price\":10000,\"rawIn\":\"35=D|11="
                + name
                + "|\"}";
        int length = OrderHistoryCodec.encode(buffer, metadata);
        if (!pipe.write(21, buffer, 0, length)) throw new AssertionError("Metadata pipe full");
      }
    }
  }
}
