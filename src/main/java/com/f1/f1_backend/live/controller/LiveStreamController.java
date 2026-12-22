package com.f1.f1_backend.live.controller;

import com.f1.f1_backend.live.dto.LiveTimingSnapshot;
import com.f1.f1_backend.live.service.LiveDataService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * SSE endpoint that pushes position + interval snapshots every 10 seconds.
 * Clients connect once; the server pushes updates without polling.
 */
@RestController
@RequestMapping("/f1/live")
@RequiredArgsConstructor
public class LiveStreamController {

    private static final Logger log = LoggerFactory.getLogger(LiveStreamController.class);
    private static final Map<String, String> LATEST = Map.of("session_key", "latest");

    private final LiveDataService service;
    private final List<SseEmitter> emitters = new CopyOnWriteArrayList<>();

    /** GET /f1/live/stream — subscribe to live timing updates */
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream() {
        SseEmitter emitter = new SseEmitter(300_000L);
        emitters.add(emitter);
        emitter.onCompletion(() -> emitters.remove(emitter));
        emitter.onTimeout(() -> emitters.remove(emitter));
        emitter.onError(e -> emitters.remove(emitter));
        pushTo(emitter);
        return emitter;
    }

    @Scheduled(fixedDelay = 10_000)
    public void pushToAll() {
        if (emitters.isEmpty()) return;
        emitters.forEach(this::pushTo);
    }

    private void pushTo(SseEmitter emitter) {
        LiveTimingSnapshot snapshot = new LiveTimingSnapshot(
                service.getPositions(LATEST),
                service.getIntervals(LATEST)
        );
        try {
            emitter.send(SseEmitter.event().name("timing").data(snapshot));
        } catch (IOException e) {
            log.debug("SSE client disconnected");
            emitter.completeWithError(e);
            emitters.remove(emitter);
        }
    }
}
