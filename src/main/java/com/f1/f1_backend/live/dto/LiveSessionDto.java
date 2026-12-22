package com.f1.f1_backend.live.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record LiveSessionDto(
        @JsonProperty("session_key")        Integer sessionKey,
        @JsonProperty("session_name")       String  sessionName,
        @JsonProperty("session_type")       String  sessionType,
        @JsonProperty("date_start")         String  dateStart,
        @JsonProperty("date_end")           String  dateEnd,
        @JsonProperty("meeting_key")        Integer meetingKey,
        @JsonProperty("year")               Integer year,
        @JsonProperty("location")           String  location,
        @JsonProperty("country_name")       String  countryName,
        @JsonProperty("circuit_short_name") String  circuitShortName,
        @JsonProperty("gmt_offset")         String  gmtOffset
) {}
