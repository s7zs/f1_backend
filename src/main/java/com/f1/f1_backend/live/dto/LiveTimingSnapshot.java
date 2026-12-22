package com.f1.f1_backend.live.dto;

import java.util.List;

public record LiveTimingSnapshot(
        List<LivePositionDto> positions,
        List<LiveIntervalDto> intervals
) {}
