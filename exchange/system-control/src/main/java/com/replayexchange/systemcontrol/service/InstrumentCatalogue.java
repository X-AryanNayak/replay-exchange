package com.replayexchange.systemcontrol.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.http.*;
import java.time.*;
import java.util.*;

/**
 * Cached NSE CM metadata from Angel One's public instrument master. The catalogue does not imply
 * that a historical-data provider supports every instrument.
 */
public final class InstrumentCatalogue {
  private static final URI SOURCE =
      URI.create("https://margincalculator.angelone.in/OpenAPI_File/files/OpenAPIScripMaster.json");
  private final ObjectMapper mapper;
  private final HttpClient client =
      HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
  private List<JsonNode> instruments = List.of();
  private Instant refreshed = Instant.EPOCH;

  /**
   * Create a catalogue that uses the setup service's JSON reader.
   *
   * @param mapper shared JSON reader
   */
  public InstrumentCatalogue(ObjectMapper mapper) {
    this.mapper = mapper;
  }

  /**
   * Refresh at most every six hours and return bounded, ranked substring matches.
   *
   * @param query NSE CM symbol or company name
   * @return exact-symbol matches first, followed by alphabetical matches
   * @throws IllegalStateException if no usable catalogue can be downloaded
   */
  public synchronized List<JsonNode> search(String query) {
    String normalized = query.trim().toUpperCase(Locale.ROOT);
    if (normalized.isEmpty()) return List.of();
    if (instruments.isEmpty() || refreshed.plus(Duration.ofHours(6)).isBefore(Instant.now())) {
      try {
        var response =
            client.send(
                HttpRequest.newBuilder(SOURCE).timeout(Duration.ofSeconds(60)).GET().build(),
                HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200)
          throw new IllegalStateException("Instrument catalogue unavailable");
        var loaded = parse(mapper.readTree(response.body()));
        if (loaded.isEmpty()) throw new IllegalStateException("Instrument catalogue is empty");
        instruments = loaded;
        refreshed = Instant.now();
      } catch (Exception error) {
        if (error instanceof InterruptedException) Thread.currentThread().interrupt();
        if (instruments.isEmpty())
          throw new IllegalStateException(
              "NSE instrument catalogue unavailable. Retry search or upload CSV.", error);
      }
    }
    return instruments.stream()
        .filter(
            item ->
                (item.path("symbol").asText()
                        + " "
                        + item.path("masterSymbol").asText()
                        + " "
                        + item.path("name").asText())
                    .toUpperCase(Locale.ROOT)
                    .contains(normalized))
        .sorted(
            Comparator.<JsonNode, Boolean>comparing(
                    item -> !item.path("symbol").asText().equals(normalized))
                .thenComparing(item -> item.path("symbol").asText()))
        .limit(100)
        .toList();
  }

  /**
   * Validate every provider mapping against the downloaded master.
   *
   * @param symbol simulator identity including venue/series when necessary
   * @param reference requested historical provider ticker
   * @return whether the master supplied this exact nonempty NSE CM mapping
   */
  public synchronized boolean isReference(String symbol, String reference) {
    return reference != null
        && !reference.isBlank()
        && search(symbol).stream()
            .anyMatch(
                item ->
                    item.path("symbol").asText().equals(symbol)
                        && item.path("reference").asText().equals(reference));
  }

  /**
   * Normalize NSE CM listings whose raw master symbol contains EQ, preserving venue and series
   * identities.
   *
   * @param master raw provider array
   * @return unique simulator identities, download mappings and metadata
   */
  public List<JsonNode> parse(JsonNode master) {
    Map<String, JsonNode> bySymbol = new TreeMap<>();
    for (var record : master) {
      String venue = record.path("exch_seg").asText();
      if (!venue.equals("NSE")) continue;
      String raw = record.path("symbol").asText();
      if (!record.path("instrumenttype").asText().isEmpty()) continue;
      if (!raw.contains("EQ")) continue;
      String name = record.path("name").asText();
      String base = raw.endsWith("-EQ") ? raw.substring(0, raw.length() - 3) : raw;
      String symbol = base.toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9&_-]", "_");
      if (symbol.length() > 32)
        symbol = symbol.substring(0, 20) + "_" + record.path("token").asText();
      var item = mapper.createObjectNode();
      item.put("symbol", symbol);
      item.put("name", name + " · " + venue);
      item.put("exchange", venue);
      item.put("masterSymbol", raw);
      item.put("isIndex", false);
      String reference = raw.contains("-") ? raw.substring(0, raw.lastIndexOf('-')) : raw;
      item.put("reference", reference);
      item.put(
          "tickSize",
          Math.max(1, new java.math.BigDecimal(record.path("tick_size").asText("5")).intValue()));
      bySymbol.put(symbol, item);
    }
    return List.copyOf(bySymbol.values());
  }
}
