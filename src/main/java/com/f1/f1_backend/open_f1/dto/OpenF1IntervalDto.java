package com.f1.f1_backend.open_f1.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record OpenF1IntervalDto(
        @JsonProperty("driver_number")   Integer driverNumber,
        @JsonProperty("gap_to_leader")   String  gapToLeader,
        @JsonProperty("interval")        String  interval,
        @JsonProperty("date")            String  date,
        @JsonProperty("session_key")     Integer sessionKey
) {}
