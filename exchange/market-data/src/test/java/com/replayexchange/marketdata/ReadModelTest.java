package com.replayexchange.marketdata;

import static org.junit.jupiter.api.Assertions.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.replayexchange.common.model.ExecutionEvent;
import com.replayexchange.marketdata.repository.CandleAggregator;
import com.replayexchange.marketdata.repository.OrderHistoryStore;
import org.junit.jupiter.api.Test;

class ReadModelTest {
  /**
   * Verifies that cancel reject adds timeline without replacing accepted accounting. A disagreement
   * fails the automated check.
   */
  @Test
  void cancelRejectAddsTimelineWithoutReplacingAcceptedAccounting() {
    var store = new OrderHistoryStore();
    var accepted = trade(1, 10, 100, 10000, 1000);
    store.accept(accepted);
    store.accept(
        new ExecutionEvent(
            7, 1, 0, 'G', '1', 11, 10, 99, 10, 101, 0, 0, 10, 10, 10000, 1001, 101, 0));
    assertEquals(accepted, store.search("10").getFirst().state());
    assertEquals(2, store.events(10).size());
    assertEquals(1, store.executions(1, false, 0, 20).total());
  }

  /**
   * Verifies that trade. A disagreement fails the automated check.
   *
   * @param session session supplied for this operation
   * @param id id supplied for this operation
   * @param tradeId trade id supplied for this operation
   * @param price price supplied for this operation
   * @param time time supplied for this operation
   * @return trade result
   */
  private ExecutionEvent trade(int session, long id, long tradeId, long price, long time) {
    return new ExecutionEvent(
        2, session, 0, 'F', '1', 0, id, id, 0, id, 10, price, 10, 10, price, time, id, tradeId);
  }

  /**
   * Verifies that counts one trade across two participant reports and keeps boundary close. A
   * disagreement fails the automated check.
   */
  @Test
  void countsOneTradeAcrossTwoParticipantReportsAndKeepsBoundaryClose() {
    var candles = new CandleAggregator();
    assertTrue(candles.accept(trade(1, 10, 100, 10000, 301000), 1000, 300000));
    assertFalse(candles.accept(trade(2, 20, 100, 10000, 301000), 1000, 300000));
    candles.accept(trade(1, 11, 101, 10100, 301001), 1000, 300000);
    assertEquals(2, candles.candles(0).size());
    assertEquals(10, candles.candles(0).getFirst().v());
    assertEquals(1000, candles.candles(0).getFirst().openTs());
  }

  /**
   * Verifies that searches every cl ord id alias and paginates after filtering. A disagreement
   * fails the automated check.
   */
  @Test
  void searchesEveryClOrdIdAliasAndPaginatesAfterFiltering() throws Exception {
    var store = new OrderHistoryStore();
    var mapper = new ObjectMapper();
    store.accept(trade(1, 10, 100, 10000, 1000));
    store.metadata(
        mapper.readTree(
            "{\"kind\":\"order\",\"orderId\":10,\"clOrdId\":\"REPLACE\",\"origClOrdId\":\"ORIGINAL\",\"symbol\":\"TCS\",\"side\":\"1\"}"));
    assertEquals(1, store.search("ORIGINAL").size());
    assertEquals(1, store.search("REPLACE").size());
    assertEquals(1, store.orders(1, null, "TCS", "1", 0, 20).total());
    assertEquals(0, store.orders(2, null, "", "", 0, 20).total());
    assertThrows(IllegalArgumentException.class, () -> store.orders(1, null, "", "", -1, 20));
  }

  @Test
  void preservesPriceFieldsOnStatusButClearsRemovedFieldsOnReplacement() throws Exception {
    var store = new OrderHistoryStore();
    var mapper = new ObjectMapper();
    store.accept(trade(1, 10, 100, 10000, 1000));
    store.metadata(
        mapper.readTree(
            """
      {"kind":"order","messageType":"D","orderId":10,"clOrdId":"new","price":10005,"stopPrice":9995,"execInst":"6","ordType":"4","tif":"1","qty":"100"}
      """));
    store.metadata(
        mapper.readTree(
            """
      {"kind":"order","messageType":"H","orderId":10,"clOrdId":"new"}
      """));
    var retained = store.search("10").getFirst().metadata();
    assertEquals(10005, retained.path("price").asLong());
    assertEquals("1", retained.path("tif").asText());
    assertEquals("6", retained.path("execInst").asText());
    store.metadata(
        mapper.readTree(
            """
      {"kind":"order","messageType":"G","orderId":10,"clOrdId":"replacement","origClOrdId":"new","ordType":"1","qty":"100"}
      """));
    var changed = store.search("new").getFirst().metadata();
    assertFalse(changed.has("price"));
    assertFalse(changed.has("stopPrice"));
    assertEquals("0", changed.path("tif").asText());
  }
}
