package ru.isu.Greenote.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.isu.Greenote.dto.DashboardStatsDto;
import ru.isu.Greenote.dto.TaskResponseDto;
import ru.isu.Greenote.entity.CareTask;
import ru.isu.Greenote.entity.Plant;
import ru.isu.Greenote.repository.CareTaskRepository;
import ru.isu.Greenote.repository.PlantRepository;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final PlantRepository plantRepository;
    private final CareTaskRepository careTaskRepository;

    @Override
    @Transactional(readOnly = true)
    public DashboardStatsDto getTasksForUser(Integer userId, String period) {
        List<Plant> allPlants = plantRepository.findByUserId(userId);
        Integer totalPlants = allPlants.size();

        LocalDate targetDate = LocalDate.now();
        if ("week".equals(period)) {
            targetDate = targetDate.plusDays(7);
        } else if ("month".equals(period)) {
            targetDate = targetDate.plusMonths(1);
        }

        List<CareTask> entities = careTaskRepository.findActualTasksForUser(userId, targetDate);
        Integer pendingTasks = entities.size();

        Integer overdueTasks = careTaskRepository.findActualTasksForUser(userId, LocalDate.now().minusDays(1)).size();

        List<TaskResponseDto> activeTasksDto = entities.stream()
                .map(task -> TaskResponseDto.builder()
                        .id(task.getId())
                        .taskType(task.getTaskType())
                        .scheduledDate(task.getScheduledDate())
                        .status(task.getStatus())
                        .plantNickname(task.getPlant() != null ? task.getPlant().getNickname() : "Неизвестно")
                        .plantId(task.getPlant() != null ? task.getPlant().getId() : null)
                        .build())
                .toList();

        Map<String, Integer> plantsByLocation = new HashMap<>();
        for (Plant plant : allPlants) {
            String locName = (plant.getLocation() != null) ? plant.getLocation().getName() : "Без локации";
            plantsByLocation.put(locName, plantsByLocation.getOrDefault((Object) locName, 0) + 1);
        }

        return DashboardStatsDto.builder()
                .totalPlants(totalPlants)
                .pendingTasksCount(pendingTasks)
                .overdueTasksCount(overdueTasks)
                .plantsByLocation(plantsByLocation)
                .activeTasks(activeTasksDto)
                .build();
    }
}