package com.f1.f1_backend.open_f1.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record OpenF1LapDto(
        @JsonProperty("driver_number")      Integer driverNumber,
        @JsonProperty("lap_number")         Integer lapNumber,
        @JsonProperty("lap_duration")       Double  lapDuration,
        @JsonProperty("duration_sector_1")  Double  durationSector1,
        @JsonProperty("duration_sector_2")  Double  durationSector2,
        @JsonProperty("duration_sector_3")  Double  durationSector3,
        @JsonProperty("is_pit_out_lap")     Boolean isPitOutLap,
        @JsonProperty("st_speed")           Integer stSpeed,
        @JsonProperty("session_key")        Integer sessionKey
) {}
