package com.f1.f1_backend.live.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record LiveSessionResultDto(
        @JsonProperty("driver_number") Integer driverNumber,
        @JsonProperty("meeting_key")   Integer meetingKey,
        @JsonProperty("session_key")   Integer sessionKey,
        @JsonProperty("position")      Integer position
) {}
