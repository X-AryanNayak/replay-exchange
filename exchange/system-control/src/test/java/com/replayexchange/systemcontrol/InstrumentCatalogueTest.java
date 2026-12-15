package com.replayexchange.systemcontrol;

import static org.junit.jupiter.api.Assertions.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.replayexchange.systemcontrol.service.InstrumentCatalogue;
import org.junit.jupiter.api.Test;

/** Provider fixtures verify exchange filtering, text-valued ticks and explicit index mapping. */
class InstrumentCatalogueTest {
  @Test
  void equalSymbolAndReferenceStillRequireMembership() throws Exception {
    var mapper = new ObjectMapper();
    var catalogue = new InstrumentCatalogue(mapper);
    var entries =
        catalogue.parse(
            mapper.readTree("[{\"exch_seg\":\"NSE\",\"symbol\":\"TCS-EQ\",\"name\":\"TCS\"}]"));
    org.springframework.test.util.ReflectionTestUtils.setField(catalogue, "instruments", entries);
    org.springframework.test.util.ReflectionTestUtils.setField(
        catalogue, "refreshed", java.time.Instant.now());
    assertTrue(catalogue.isReference("TCS", "TCS"));
    assertFalse(catalogue.isReference("UNKNOWN", "UNKNOWN"));
    assertFalse(catalogue.isReference("TCS", "532540.BO"));
    var source =
        org.mockito.Mockito.mock(
            com.replayexchange.systemcontrol.client.HistoricalDataClient.class);
    org.mockito.Mockito.when(source.name()).thenReturn("YAHOO");
    var setup =
        new com.replayexchange.systemcontrol.service.SimulationSetupService(
            java.util.List.of(source), "../config", mapper);
    org.springframework.test.util.ReflectionTestUtils.setField(setup, "catalogue", catalogue);
    var csv = new com.replayexchange.systemcontrol.service.CsvImportService();
    var parsed =
        csv.parse(
            new org.springframework.mock.web.MockMultipartFile(
                "file",
                "UNKNOWN.csv",
                "text/csv",
                "timestamp,open,high,low,close\n2026-11-30 09:15:00,100,101,99,100\n"
                    .getBytes(java.nio.charset.StandardCharsets.UTF_8)),
            5);
    var selection =
        new com.replayexchange.systemcontrol.service.SimulationSetupService.Selection(
            parsed.instrument(), "YAHOO", "UNKNOWN");
    var prepared =
        setup.prepare(
            new com.replayexchange.systemcontrol.service.SimulationSetupService.Request(
                java.util.List.of(selection),
                java.time.LocalDate.of(2026, 11, 30),
                5,
                null,
                null,
                "Normal",
                null,
                null,
                42,
                null));
    assertTrue(
        prepared.errors().stream().anyMatch(error -> error.contains("NSE CM")),
        prepared.errors().toString());
    org.mockito.Mockito.verify(source, org.mockito.Mockito.never())
        .load(org.mockito.ArgumentMatchers.any());
  }

  @Test
  void checksRawNseSymbolBeforeNormalization() throws Exception {
    var mapper = new ObjectMapper();
    var catalogue = new InstrumentCatalogue(mapper);
    var result =
        catalogue.parse(
            mapper.readTree(
                """
        [{"exch_seg":"NSE","symbol":"TCS-EQ","name":"TCS","tick_size":"5.000000"},
         {"exch_seg":"NSE","symbol":"Nifty 50","name":"NIFTY","instrumenttype":"AMXIDX","tick_size":"0"},
         {"exch_seg":"NSE","symbol":"Unmapped Index","name":"UNMAPPED INDEX","instrumenttype":"AMXIDX"},
         {"exch_seg":"NSE","symbol":"SMALLCO-SM","name":"SMALLCO","token":"123"},
         {"exch_seg":"NSE","symbol":"OTHER-BE","name":"OTHER","token":"124"},
         {"exch_seg":"NSE","symbol":"LT-EQ","name":"LT","token":"125"},
         {"exch_seg":"NFO","symbol":"TCS-FUT","name":"TCS"},
         {"exch_seg":"NSE","symbol":"EQUAL-BE","name":"EQUAL"},
         {"exch_seg":"NSE","symbol":"EQINDEX","instrumenttype":"AMXIDX"},
         {"exch_seg":"BSE","symbol":"TCS-EQ","name":"TCS","token":"532540"}]
        """));
    assertEquals(
        java.util.List.of("EQUAL-BE", "LT", "TCS"),
        result.stream().map(item -> item.path("symbol").asText()).toList());
    assertEquals("EQUAL", result.getFirst().path("reference").asText());
    assertTrue(
        result.stream()
            .allMatch(
                item ->
                    item.path("exchange").asText().equals("NSE")
                        && !item.path("isIndex").asBoolean()));
    var stock =
        result.stream()
            .filter(item -> item.path("symbol").asText().equals("TCS"))
            .findFirst()
            .orElseThrow();
    assertEquals(5, stock.path("tickSize").asInt());
    assertEquals("TCS", stock.path("reference").asText());
  }
}
