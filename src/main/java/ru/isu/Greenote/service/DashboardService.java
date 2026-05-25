package ru.isu.Greenote.service;

import ru.isu.Greenote.dto.DashboardStatsDto;


public interface DashboardService {
    DashboardStatsDto getTasksForUser(Integer userId, String period);
}