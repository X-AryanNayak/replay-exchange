package com.replayexchange.ordergateway.service;

import com.replayexchange.common.model.ExecutionEvent;
import java.math.BigDecimal;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import quickfix.*;

/**
 * Translates canonical exchange reports into the participant's FIX version without redoing
 * matching.
 */
public final class FixReportService {
  /** Prevents instances of this shared utility; callers use its named operations directly. */
  private FixReportService() {}

  /**
   * Build an execution or cancel-reject report from actual engine accounting.
   *
   * @param event immutable engine report
   * @param request original application fields, used only for readable identity/instrument fields
   * @param version FIX.4.2 or FIX.4.4
   * @return outbound message; QuickFIX/J supplies framing, sequence and sending time
   */
  public static Message report(ExecutionEvent event, Map<Integer, String> request, String version) {
    boolean is42 = version.equals("FIX.4.2"), isCancelReject = event.eventType() == 7;
    var message = new DefaultMessageFactory().create(version, isCancelReject ? "9" : "8");
    message.setString(11, request.get(11));
    message.setString(37, event.orderId() > 0 ? Long.toString(event.orderId()) : "NONE");
    message.setString(39, String.valueOf((char) event.ordStatus()));
    if (request.containsKey(41)) message.setString(41, request.get(41));
    if (isCancelReject) {
      message.setString(434, event.execType() == 'F' ? "1" : "2");
      message.setInt(
          102,
          event.rejectCode() == 5
              ? 1
              : event.rejectCode() == 4
                  ? 0
                  : event.rejectCode() == 6 ? (is42 ? 2 : 6) : (is42 ? 2 : 99));
      return message;
    }
    int execution = event.execType();
    message.setString(17, Long.toString(event.execId()));
    // FIX 4.2 has no ExecType=I; its status response uses the acknowledgement execution type.
    message.setString(
        150,
        String.valueOf(
            (char)
                (is42 && execution == 'I'
                    ? '0'
                    : is42 && execution == 'F'
                        ? (event.leavesQty() == 0 ? '2' : '1')
                        : execution)));
    if (is42) {
      message.setString(20, "0");
      if (execution == '5') message.setString(39, "5");
    }
    for (int tag : new int[] {55, 54, 38, 40, 59, 44, 99, 1})
      if (request.containsKey(tag)) message.setString(tag, request.get(tag));
    message.setString(14, Long.toString(event.cumQty()));
    message.setString(151, Long.toString(event.leavesQty()));
    message.setString(6, BigDecimal.valueOf(event.avgPx(), 2).toPlainString());
    message.setString(
        60,
        DateTimeFormatter.ofPattern("yyyyMMdd-HH:mm:ss.SSS")
            .withZone(ZoneOffset.UTC)
            .format(Instant.ofEpochMilli(event.simTimeMs())));
    if (event.lastQty() > 0) {
      message.setString(32, Long.toString(event.lastQty()));
      message.setString(31, BigDecimal.valueOf(event.lastPx(), 2).toPlainString());
    }
    if (execution == '8')
      message.setInt(103, is42 && event.rejectCode() > 8 ? 0 : event.rejectCode());
    return message;
  }
}
