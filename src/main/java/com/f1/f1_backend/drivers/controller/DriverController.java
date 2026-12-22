package com.f1.f1_backend.drivers.controller;

import com.f1.f1_backend.drivers.dto.DriverDto;
import com.f1.f1_backend.drivers.repository.DriverRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/f1/drivers")
@RequiredArgsConstructor
public class DriverController {

    private final DriverRepository driverRepo;

    /** GET /f1/drivers/season/{year} — all drivers for a specific season */
    @GetMapping("/season/{year}")
    public List<DriverDto> getDriversBySeason(@PathVariable Integer year) {
        return driverRepo.findBySeasonYear(year)
                .stream()
                .map(d -> DriverDto.from(d, year))
                .toList();
    }

    /** GET /f1/drivers/{id} — single driver */
    @GetMapping("/{id}")
    public ResponseEntity<DriverDto> getDriver(@PathVariable Long id,
                                               @RequestParam(defaultValue = "2025") Integer year) {
        return driverRepo.findById(id)
                .map(d -> DriverDto.from(d, year))
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /** GET /f1/drivers — all drivers (any season) */
    @GetMapping
    public List<DriverDto> getAllDrivers(@RequestParam(defaultValue = "2025") Integer year) {
        return getDriversBySeason(year);
    }
}
