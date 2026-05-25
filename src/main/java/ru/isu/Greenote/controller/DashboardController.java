package ru.isu.Greenote.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.isu.Greenote.dto.DashboardStatsDto;
import ru.isu.Greenote.service.DashboardService;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/stats/{userId}")
    public ResponseEntity<DashboardStatsDto> getDashboardStats(
            @PathVariable Integer userId,
            @RequestParam(value = "period", defaultValue = "day") String period) {

        DashboardStatsDto stats = dashboardService.getTasksForUser(userId, period);
        return ResponseEntity.ok(stats);
    }
}