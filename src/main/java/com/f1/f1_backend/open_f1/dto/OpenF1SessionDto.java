package com.f1.f1_backend.open_f1.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record OpenF1SessionDto(
        @JsonProperty("session_key")    Integer sessionKey,
        @JsonProperty("session_name")   String  sessionName,
        @JsonProperty("session_type")   String  sessionType,
        @JsonProperty("circuit_short_name") String circuitShortName,
        @JsonProperty("country_name")   String  countryName,
        @JsonProperty("location")       String  location,
        @JsonProperty("date_start")     String  dateStart,
        @JsonProperty("date_end")       String  dateEnd,
        @JsonProperty("year")           Integer year
) {}
