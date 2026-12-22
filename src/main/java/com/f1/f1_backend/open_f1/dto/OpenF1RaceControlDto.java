package com.f1.f1_backend.open_f1.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record OpenF1RaceControlDto(
        @JsonProperty("category")    String  category,
        @JsonProperty("message")     String  message,
        @JsonProperty("flag")        String  flag,
        @JsonProperty("scope")       String  scope,
        @JsonProperty("lap_number")  Integer lapNumber,
        @JsonProperty("date")        String  date,
        @JsonProperty("session_key") Integer sessionKey
) {}
