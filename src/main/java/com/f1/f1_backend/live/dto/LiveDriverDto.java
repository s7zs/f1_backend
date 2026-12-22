package com.f1.f1_backend.live.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record LiveDriverDto(
        @JsonProperty("driver_number")   Integer driverNumber,
        @JsonProperty("first_name")      String  firstName,
        @JsonProperty("last_name")       String  lastName,
        @JsonProperty("full_name")       String  fullName,
        @JsonProperty("broadcast_name")  String  broadcastName,
        @JsonProperty("name_acronym")    String  nameAcronym,
        @JsonProperty("team_name")       String  teamName,
        @JsonProperty("team_colour")     String  teamColour,
        @JsonProperty("headshot_url")    String  headshotUrl,
        @JsonProperty("meeting_key")     Integer meetingKey,
        @JsonProperty("session_key")     Integer sessionKey
) {}
