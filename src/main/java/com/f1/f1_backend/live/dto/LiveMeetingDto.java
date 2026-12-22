package com.f1.f1_backend.live.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record LiveMeetingDto(
        @JsonProperty("meeting_key")        Integer meetingKey,
        @JsonProperty("meeting_name")       String  meetingName,
        @JsonProperty("year")               Integer year,
        @JsonProperty("country_name")       String  countryName,
        @JsonProperty("circuit_short_name") String  circuitShortName,
        @JsonProperty("date_start")         String  dateStart,
        @JsonProperty("circuit_key")        Integer circuitKey,
        @JsonProperty("circuit_image")      String  circuitImage
) {}
