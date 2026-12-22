package com.f1.f1_backend.live.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record LiveLapDto(
        @JsonProperty("lap_number")         Integer lap_number,
        @JsonProperty("lap_duration")        Double  lapDuration,
        @JsonProperty("duration_sector_1")   Double  durationSector1,
        @JsonProperty("duration_sector_2")   Double  durationSector2,
        @JsonProperty("duration_sector_3")   Double  durationSector3,
        @JsonProperty("i1_speed")            Integer i1Speed,
        @JsonProperty("i2_speed")            Integer i2Speed,
        @JsonProperty("st_speed")            Integer stSpeed,
        @JsonProperty("is_pit_out_lap")      Boolean isPitOutLap,
        @JsonProperty("date_start")          String  dateStart,
        @JsonProperty("driver_number")       Integer driverNumber,
        @JsonProperty("session_key")         Integer sessionKey,
        @JsonProperty("meeting_key")         Integer meetingKey
) {}
