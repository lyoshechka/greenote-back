package ru.isu.Greenote.dto;

import lombok.*;
import java.util.Map;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardStatsDto {
    private Integer totalPlants;
    private Integer pendingTasksCount;
    private Integer overdueTasksCount;
    private Map<String, Integer> plantsByLocation;
    private List<TaskResponseDto> activeTasks;
}