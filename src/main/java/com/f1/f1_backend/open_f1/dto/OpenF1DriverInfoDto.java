package com.f1.f1_backend.open_f1.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record OpenF1DriverInfoDto(
        @JsonProperty("driver_number")  Integer driverNumber,
        @JsonProperty("broadcast_name") String  broadcastName,
        @JsonProperty("full_name")      String  fullName,
        @JsonProperty("name_acronym")   String  nameAcronym,
        @JsonProperty("team_name")      String  teamName,
        @JsonProperty("team_colour")    String  teamColour,
        @JsonProperty("headshot_url")   String  headshotUrl,
        @JsonProperty("country_code")   String  countryCode,
        @JsonProperty("session_key")    Integer sessionKey
) {}
