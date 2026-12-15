package com.replayexchange.systemcontrol.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Validated distribution parameters; monetary results are converted back to integer ticks. */
public record BackgroundTraderSettings(
    double sigma,
    double kappa,
    @JsonProperty("lambda") double arrivalRate,
    @JsonProperty("p_marketable") double marketableProbability,
    @JsonProperty("mm_levels") int levels,
    @JsonProperty("mm_spacing_ticks") int spacingTicks,
    @JsonProperty("size_mean") double sizeMean,
    @JsonProperty("size_sigma") double sizeSigma,
    @JsonProperty("cancel_rate") double cancelRate) {
  /** Reject invalid probabilities, distributions and unbounded resource requests. */
  public BackgroundTraderSettings {
    if (!Double.isFinite(sigma)
        || sigma < 0
        || sigma > 1000
        || !Double.isFinite(kappa)
        || kappa < 0
        || kappa > 1
        || !Double.isFinite(arrivalRate)
        || arrivalRate < 0
        || arrivalRate > 600
        || marketableProbability < 0
        || marketableProbability > 1
        || !Double.isFinite(marketableProbability)
        || levels < 1
        || levels > 50
        || spacingTicks < 1
        || spacingTicks > 100
        || !Double.isFinite(sizeMean)
        || Math.abs(sizeMean) > 12
        || !Double.isFinite(sizeSigma)
        || sizeSigma < 0
        || sizeSigma > 3
        || !Double.isFinite(cancelRate)
        || cancelRate < 0
        || cancelRate > 1) throw new IllegalArgumentException("Invalid trader parameters");
  }
}
