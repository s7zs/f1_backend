package com.f1.f1_backend.open_f1.controller;

import com.f1.f1_backend.open_f1.dto.LiveTimingDto;
import com.f1.f1_backend.open_f1.services.OpenF1Service;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Proxies live F1 telemetry data from api.openf1.org to the Flutter client.
 * All endpoints are public (no JWT required) — live race data is read-only.
 */
@RestController
@RequestMapping("/f1/live")
@RequiredArgsConstructor
public class OpenF1Controller {

    private final OpenF1Service openF1Service;

    /**
     * GET /f1/live/timing
     *
     * Returns a fully aggregated snapshot:
     *  - session info (name, circuit, status)
     *  - live timing tower (positions, gaps, last lap)
     *  - race control messages (flags, SC, VSC, DRS…)
     *  - weather (air/track temp, rainfall)
     *
     * Flutter calls this every 10 s to refresh the Live Race screen.
     */
    @GetMapping("/timing")
    public LiveTimingDto getLiveTiming() {
        return openF1Service.buildLiveTiming();
    }
}
