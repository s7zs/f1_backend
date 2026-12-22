package com.f1.f1_backend.live.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record LivePitDto(
        @JsonProperty("date")          String  date,
        @JsonProperty("driver_number") Integer driverNumber,
        @JsonProperty("lap_number")    Integer lapNumber,
        @JsonProperty("meeting_key")   Integer meetingKey,
        @JsonProperty("pit_duration")  Double  pitDuration,
        @JsonProperty("session_key")   Integer sessionKey
) {}
