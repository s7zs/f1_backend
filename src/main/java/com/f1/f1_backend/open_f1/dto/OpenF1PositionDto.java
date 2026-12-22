package com.f1.f1_backend.open_f1.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record OpenF1PositionDto(
        @JsonProperty("driver_number") Integer driverNumber,
        @JsonProperty("position")      Integer position,
        @JsonProperty("date")          String  date,
        @JsonProperty("session_key")   Integer sessionKey
) {}
