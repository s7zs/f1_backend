package com.f1.f1_backend.live.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record LiveWeatherDto(
        @JsonProperty("air_temperature")   Double  airTemperature,
        @JsonProperty("date")              String  date,
        @JsonProperty("humidity")          Double  humidity,
        @JsonProperty("meeting_key")       Integer meetingKey,
        @JsonProperty("pressure")          Double  pressure,
        @JsonProperty("rainfall")          Integer rainfall,
        @JsonProperty("session_key")       Integer sessionKey,
        @JsonProperty("track_temperature") Double  trackTemperature,
        @JsonProperty("wind_direction")    Integer windDirection,
        @JsonProperty("wind_speed")        Double  windSpeed
) {}
