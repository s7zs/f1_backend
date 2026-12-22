package com.f1.f1_backend.live.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record LiveStintDto(
        @JsonProperty("compound")           String  compound,
        @JsonProperty("driver_number")      Integer driverNumber,
        @JsonProperty("lap_end")            Integer lapEnd,
        @JsonProperty("lap_start")          Integer lapStart,
        @JsonProperty("meeting_key")        Integer meetingKey,
        @JsonProperty("session_key")        Integer sessionKey,
        @JsonProperty("stint_number")       Integer stintNumber,
        @JsonProperty("tyre_age_at_start")  Integer tyreAgeAtStart
) {}
