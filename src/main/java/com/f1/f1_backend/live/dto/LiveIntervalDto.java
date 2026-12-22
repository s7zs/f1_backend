package com.f1.f1_backend.live.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record LiveIntervalDto(
        @JsonProperty("date")          String  date,
        @JsonProperty("driver_number") Integer driverNumber,
        @JsonProperty("gap_to_leader") String  gapToLeader,
        @JsonProperty("interval")      String  interval,
        @JsonProperty("meeting_key")   Integer meetingKey,
        @JsonProperty("session_key")   Integer sessionKey
) {}
