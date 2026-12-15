package com.replayexchange.systemcontrol.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.http.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

/** Bounded server-side NSE calendar access avoids browser CORS and shares a successful cache. */
public final class TradingHolidayCalendar {
  private List<String> cachedDates = List.of();
  private Instant expires = Instant.EPOCH;
  private final HttpClient client =
      HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

  /**
   * Read CM dates only; a failed fetch is surfaced rather than claiming holidays are available.
   *
   * @return sorted ISO cash-market holiday dates
   */
  public synchronized List<String> dates() {
    if (Instant.now().isBefore(expires)) return cachedDates;
    try {
      var request =
          HttpRequest.newBuilder(
                  URI.create("https://www.nseindia.in/api/holiday-master?type=trading"))
              .timeout(Duration.ofSeconds(10))
              .header("User-Agent", "Mozilla/5.0")
              .header("Accept", "application/json")
              .GET()
              .build();
      var response = client.send(request, HttpResponse.BodyHandlers.ofString());
      if (response.statusCode() != 200)
        throw new IllegalStateException("NSE returned " + response.statusCode());
      var cash = new ObjectMapper().readTree(response.body()).path("CM");
      if (!cash.isArray()) throw new IllegalStateException("NSE response has no CM calendar");
      Set<String> dates = new TreeSet<>();
      var format = DateTimeFormatter.ofPattern("dd-MMM-yyyy", Locale.ENGLISH);
      for (var holiday : cash)
        dates.add(LocalDate.parse(holiday.path("tradingDate").asText(), format).toString());
      cachedDates = List.copyOf(dates);
      expires = Instant.now().plus(Duration.ofHours(6));
      return cachedDates;
    } catch (InterruptedException error) {
      Thread.currentThread().interrupt();
      throw new ResponseStatusException(
          HttpStatus.SERVICE_UNAVAILABLE, "Holiday calendar interrupted", error);
    } catch (Exception error) {
      throw new ResponseStatusException(
          HttpStatus.SERVICE_UNAVAILABLE,
          "NSE holiday calendar unavailable; retry or upload CSV",
          error);
    }
  }
}
