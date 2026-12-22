package com.f1.f1_backend.open_f1.services;

import com.f1.f1_backend.open_f1.dto.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Proxy service for api.openf1.org.
 * Each public method returns clean aggregated data; callers never touch the raw DTOs.
 */
@Slf4j
@Service
public class OpenF1Service {

    private static final String BASE_URL = "https://api.openf1.org/v1";

    private final RestClient http = RestClient.builder()
            .baseUrl(BASE_URL)
            .defaultHeader("Accept", "application/json")
            .build();

    // ── helpers ──────────────────────────────────────────────────────────────

    private <T> List<T> getList(String uri, ParameterizedTypeReference<List<T>> ref) {
        try {
            List<T> result = http.get().uri(uri).retrieve().body(ref);
            return result != null ? result : List.of();
        } catch (RestClientException ex) {
            log.warn("OpenF1 call failed for {}: {}", uri, ex.getMessage());
            return List.of();
        }
    }

    /** Keep only the latest entry per driver (OpenF1 returns time-series, latest date wins). */
    private <T> Map<Integer, T> latestByDriver(List<T> list,
                                                java.util.function.Function<T, Integer> number,
                                                java.util.function.Function<T, String>  date) {
        return list.stream().collect(
                Collectors.toMap(
                        number,
                        t -> t,
                        (a, b) -> date.apply(a).compareTo(date.apply(b)) >= 0 ? a : b
                )
        );
    }

    private static String lapToDisplay(Double seconds) {
        if (seconds == null) return null;
        int mins = (int) (seconds / 60);
        double secs = seconds % 60;
        return mins > 0
                ? String.format("%d:%06.3f", mins, secs)
                : String.format("%.3f", secs);
    }

    private static String teamColourHex(String raw) {
        if (raw == null || raw.isBlank()) return "#FFFFFF";
        return raw.startsWith("#") ? raw : "#" + raw;
    }

    private static String sessionStatus(OpenF1SessionDto s) {
        if (s == null) return "Unknown";
        if (s.dateEnd() == null) return "Upcoming";
        return "Finished";
    }

    // ── public API ────────────────────────────────────────────────────────────

    /** Fetch the latest session info (most recent entry from OpenF1). */
    public Optional<OpenF1SessionDto> getLatestSession() {
        List<OpenF1SessionDto> list = getList(
                "/sessions?session_key=latest",
                new ParameterizedTypeReference<>() {});
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(list.size() - 1));
    }

    /**
     * Build the full aggregated live-timing payload for the latest session.
     * Flutter calls /f1/live/timing and gets everything it needs in one shot.
     */
    public LiveTimingDto buildLiveTiming() {
        // 1. Session
        Optional<OpenF1SessionDto> sessionOpt = getLatestSession();
        OpenF1SessionDto session = sessionOpt.orElse(null);
        Integer sessionKey = session != null ? session.sessionKey() : null;
        String keyParam = sessionKey != null ? String.valueOf(sessionKey) : "latest";

        // 2. Drivers
        List<OpenF1DriverInfoDto> drivers = getList(
                "/drivers?session_key=" + keyParam,
                new ParameterizedTypeReference<>() {});
        Map<Integer, OpenF1DriverInfoDto> driverMap = drivers.stream()
                .collect(Collectors.toMap(OpenF1DriverInfoDto::driverNumber, d -> d, (a, b) -> a));

        // 3. Latest position per driver
        List<OpenF1PositionDto> allPositions = getList(
                "/position?session_key=" + keyParam,
                new ParameterizedTypeReference<>() {});
        Map<Integer, OpenF1PositionDto> positions = latestByDriver(
                allPositions, OpenF1PositionDto::driverNumber, OpenF1PositionDto::date);

        // 4. Latest interval per driver
        List<OpenF1IntervalDto> allIntervals = getList(
                "/intervals?session_key=" + keyParam,
                new ParameterizedTypeReference<>() {});
        Map<Integer, OpenF1IntervalDto> intervals = latestByDriver(
                allIntervals, OpenF1IntervalDto::driverNumber, OpenF1IntervalDto::date);

        // 5. Latest lap per driver
        List<OpenF1LapDto> allLaps = getList(
                "/laps?session_key=" + keyParam,
                new ParameterizedTypeReference<>() {});
        Map<Integer, OpenF1LapDto> laps = latestByDriver(
                allLaps, OpenF1LapDto::driverNumber, l -> String.valueOf(l.lapNumber()));

        // 6. Race control (latest 15 messages, reversed so newest is first)
        List<OpenF1RaceControlDto> rc = getList(
                "/race_control?session_key=" + keyParam,
                new ParameterizedTypeReference<>() {});
        List<LiveTimingDto.RaceMessage> raceMessages = rc.stream()
                .filter(m -> m.message() != null && !m.message().isBlank())
                .sorted(Comparator.comparing(OpenF1RaceControlDto::date, Comparator.reverseOrder()))
                .limit(15)
                .map(m -> new LiveTimingDto.RaceMessage(m.category(), m.message(), m.flag(), m.lapNumber(), m.date()))
                .toList();

        // 7. Latest weather
        List<OpenF1WeatherDto> weatherList = getList(
                "/weather?session_key=" + keyParam,
                new ParameterizedTypeReference<>() {});
        LiveTimingDto.WeatherInfo weather = null;
        if (!weatherList.isEmpty()) {
            OpenF1WeatherDto w = weatherList.get(weatherList.size() - 1);
            weather = new LiveTimingDto.WeatherInfo(
                    w.airTemperature(), w.trackTemperature(),
                    w.humidity(), w.windSpeed(), w.rainfall());
        }

        // 8. Build timing list, sorted by position
        Set<Integer> allNumbers = new HashSet<>(driverMap.keySet());
        allNumbers.addAll(positions.keySet());

        List<LiveTimingDto.DriverTiming> timing = allNumbers.stream()
                .map(num -> {
                    OpenF1DriverInfoDto d = driverMap.get(num);
                    OpenF1PositionDto   p = positions.get(num);
                    OpenF1IntervalDto   iv = intervals.get(num);
                    OpenF1LapDto       lap = laps.get(num);

                    int pos = p != null ? p.position() : 99;
                    String gap      = iv != null && iv.gapToLeader() != null ? iv.gapToLeader() : (pos == 1 ? "LEADER" : "—");
                    String interval = iv != null && iv.interval()    != null ? iv.interval()    : (pos == 1 ? "LEADER" : "—");

                    return new LiveTimingDto.DriverTiming(
                            pos,
                            num,
                            d != null ? d.nameAcronym()  : "---",
                            d != null ? d.fullName()     : "Driver " + num,
                            d != null ? d.teamName()     : "Unknown",
                            d != null ? teamColourHex(d.teamColour()) : "#FFFFFF",
                            d != null ? d.headshotUrl()  : null,
                            interval,
                            gap,
                            lap != null ? lapToDisplay(lap.lapDuration()) : null,
                            lap != null ? lap.lapNumber() : null,
                            lap != null ? lap.isPitOutLap() : null
                    );
                })
                .sorted(Comparator.comparingInt(LiveTimingDto.DriverTiming::position))
                .toList();

        // 9. Session info record
        LiveTimingDto.SessionInfo sessionInfo = session != null
                ? new LiveTimingDto.SessionInfo(
                        session.sessionKey(),
                        session.sessionName(),
                        session.sessionType(),
                        session.circuitShortName(),
                        session.countryName(),
                        session.location(),
                        session.year() != null ? String.valueOf(session.year()) : "—",
                        sessionStatus(session))
                : new LiveTimingDto.SessionInfo(null, "—", "—", "—", "—", "—", "—", "Unknown");

        return new LiveTimingDto(sessionInfo, timing, raceMessages, weather);
    }
}
