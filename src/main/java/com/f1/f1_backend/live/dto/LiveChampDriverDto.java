package com.f1.f1_backend.live.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record LiveChampDriverDto(
        @JsonProperty("driver_number")    Integer driverNumber,
        @JsonProperty("meeting_key")      Integer meetingKey,
        @JsonProperty("points_current")   Double  pointsCurrent,
        @JsonProperty("points_start")     Double  pointsStart,
        @JsonProperty("position_current") Integer positionCurrent,
        @JsonProperty("position_start")   Integer positionStart,
        @JsonProperty("session_key")      Integer sessionKey
) {}
