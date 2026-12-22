package com.f1.f1_backend.open_f1.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record OpenF1WeatherDto(
        @JsonProperty("air_temperature")   Double  airTemperature,
        @JsonProperty("track_temperature") Double  trackTemperature,
        @JsonProperty("humidity")          Double  humidity,
        @JsonProperty("wind_speed")        Double  windSpeed,
        @JsonProperty("wind_direction")    Integer windDirection,
        @JsonProperty("rainfall")          Integer rainfall,
        @JsonProperty("date")              String  date,
        @JsonProperty("session_key")       Integer sessionKey
) {}
