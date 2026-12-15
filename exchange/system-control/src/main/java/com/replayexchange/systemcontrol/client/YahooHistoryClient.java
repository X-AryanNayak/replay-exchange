package com.replayexchange.systemcontrol.client;

import com.fasterxml.jackson.databind.*;
import com.replayexchange.systemcontrol.model.HistoricalCandle;
import com.replayexchange.systemcontrol.service.PriceConversion;
import java.net.*;
import java.net.http.*;
import java.time.*;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Bounded HTTP bridge to Python; Spring request threads are virtual threads. */
@Component
public class YahooHistoryClient implements HistoricalDataClient {
  private final HttpClient httpClient =
      HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build();
  private final ObjectMapper objectMapper;
  private final String baseUrl;

  /**
   * Bind the local service URL.
   *
   * @param baseUrl Python endpoint
   * @param objectMapper JSON mapper
   */
  public YahooHistoryClient(
      @Value("${replay-exchange.yahoo-url}") String baseUrl, ObjectMapper objectMapper) {
    this.baseUrl = baseUrl;
    this.objectMapper = objectMapper;
  }

  /**
   * Identify this source.
   *
   * @return YAHOO
   */
  public String name() {
    return "YAHOO";
  }

  /**
   * Check local readiness with a two-second deadline.
   *
   * @return service health
   */
  public boolean isServiceHealthy() {
    try {
      return httpClient
              .send(
                  HttpRequest.newBuilder(URI.create(baseUrl + "/health"))
                      .timeout(Duration.ofSeconds(2))
                      .GET()
                      .build(),
                  HttpResponse.BodyHandlers.discarding())
              .statusCode()
          == 200;
    } catch (Exception error) {
      if (error instanceof InterruptedException) Thread.currentThread().interrupt();
      return false;
    }
  }

  /**
   * Fetch a normalized cash series.
   *
   * @param request symbol/date/interval
   * @return immutable candles
   */
  public LoadedSeries load(SourceRequest request) {
    if (request.intervalMinutes() != 5 || !request.reference().matches("[A-Z0-9&_-]{1,32}"))
      throw new IllegalArgumentException("Yahoo requires an NSE CM symbol and 5m interval");
    try {
      URI uri =
          URI.create(
              baseUrl
                  + "/fetch?symbol="
                  + URLEncoder.encode(
                      (request.reference() + ".NS"), java.nio.charset.StandardCharsets.UTF_8)
                  + "&day="
                  + request.day()
                  + "&interval=5m");
      var response =
          httpClient.send(
              HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(45)).GET().build(),
              HttpResponse.BodyHandlers.ofString());
      if (response.statusCode() != 200) {
        // Keep provider JSON and transport details out of the instrument's error tooltip.
        String detail = "Yahoo data is unavailable. Retry or upload a CSV.";
        try {
          JsonNode problem = objectMapper.readTree(response.body()).path("detail");
          if (problem.isTextual() && problem.asText().length() <= 400) detail = problem.asText();
        } catch (java.io.IOException ignored) {
          // A proxy may return HTML; the readable fallback remains appropriate.
        }
        throw new IllegalArgumentException(detail);
      }
      JsonNode payload = objectMapper.readTree(response.body());
      List<HistoricalCandle> candles = new ArrayList<>();
      for (JsonNode candle : payload.path("candles"))
        candles.add(
            new HistoricalCandle(
                OffsetDateTime.parse(candle.path("ts").asText()).toInstant().toEpochMilli(),
                PriceConversion.paise(candle.path("o").asText()),
                PriceConversion.paise(candle.path("h").asText()),
                PriceConversion.paise(candle.path("l").asText()),
                PriceConversion.paise(candle.path("c").asText()),
                candle.path("v").asLong()));
      return new LoadedSeries(candles, PriceConversion.paise(payload.path("prevClose").asText()));
    } catch (java.io.IOException error) {
      throw new IllegalArgumentException("Yahoo fetch failed; use CSV", error);
    } catch (InterruptedException error) {
      Thread.currentThread().interrupt();
      throw new IllegalStateException("Yahoo request interrupted", error);
    }
  }
}
