package com.f1.f1_backend.live.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record LiveRaceControlDto(
        @JsonProperty("date")          String  date,
        @JsonProperty("driver_number") Integer driverNumber,
        @JsonProperty("flag")          String  flag,
        @JsonProperty("lap_number")    Integer lapNumber,
        @JsonProperty("message")       String  message,
        @JsonProperty("meeting_key")   Integer meetingKey,
        @JsonProperty("scope")         String  scope,
        @JsonProperty("sector")        Integer sector,
        @JsonProperty("session_key")   Integer sessionKey
) {}
