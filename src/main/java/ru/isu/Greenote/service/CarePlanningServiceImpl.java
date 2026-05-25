package ru.isu.Greenote.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.isu.Greenote.dto.TaskCompleteRequestDto;
import ru.isu.Greenote.entity.CareLogEntry;
import ru.isu.Greenote.entity.CareTask;
import ru.isu.Greenote.entity.Plant;
import ru.isu.Greenote.entity.Species;
import ru.isu.Greenote.repository.CareLogEntryRepository;
import ru.isu.Greenote.repository.CareTaskRepository;
import ru.isu.Greenote.repository.PlantRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CarePlanningServiceImpl implements CarePlanningService {

    private final CareTaskRepository careTaskRepository;
    private final CareLogEntryRepository careLogEntryRepository;
    private final PlantRepository plantRepository;

    @Override
    @Transactional
    public void generateInitialTasks(Plant plant) {
        if (plant.getIsActive() != null && !plant.getIsActive()) {
            return;
        }
        Species species = plant.getSpecies();
        LocalDate today = LocalDate.now();

        int wateringInterval = getWateringInterval(plant, species);
        LocalDate targetWateringDate = today.plusDays(wateringInterval);
        LocalDate targetFeedingDate = today.plusDays(species.getFeedingInterval());

        List<CareTask> pendingTasks = careTaskRepository.findByPlantAndStatus(plant, "PENDING");

        if (pendingTasks.isEmpty()) {
            CareTask wateringTask = CareTask.builder()
                    .taskType("WATERING")
//                    .scheduledDate(targetWateringDate)
                    .scheduledDate(today)
                    .status("PENDING")
                    .plant(plant)
                    .build();

            CareTask feedingTask = CareTask.builder()
                    .taskType("FEEDING")
                    .scheduledDate(targetFeedingDate)
                    .status("PENDING")
                    .plant(plant)
                    .build();

            careTaskRepository.save(wateringTask);
            careTaskRepository.save(feedingTask);
        } else {
            boolean hasWatering = false;
            boolean hasFeeding = false;

            for (CareTask task : pendingTasks) {
                if ("WATERING".equals(task.getTaskType())) {
                    task.setScheduledDate(targetWateringDate);
                    hasWatering = true;
                } else if ("FEEDING".equals(task.getTaskType())) {
                    task.setScheduledDate(targetFeedingDate);
                    hasFeeding = true;
                }
            }

            if (!hasWatering) {
                pendingTasks.add(CareTask.builder()
                        .taskType("WATERING")
                        .scheduledDate(targetWateringDate)
                        .status("PENDING")
                        .plant(plant)
                        .build());
            }
            if (!hasFeeding) {
                pendingTasks.add(CareTask.builder()
                        .taskType("FEEDING")
                        .scheduledDate(targetFeedingDate)
                        .status("PENDING")
                        .plant(plant)
                        .build());
            }

            careTaskRepository.saveAll(pendingTasks);
        }
    }

    @Transactional
    @Override
    public void handleTaskCompletion(Integer taskId, TaskCompleteRequestDto dto) { // <-- ДОБАВИЛИ DTO В ПАРАМЕТРЫ
        CareTask task = careTaskRepository.findById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("Задача не найдена: " + taskId));

        task.setStatus("COMPLETED");
        careTaskRepository.save(task);

        Plant plant = task.getPlant();
        Species species = plant.getSpecies();
        LocalDate today = LocalDate.now();

        CareLogEntry logEntry = CareLogEntry.builder()
                .timestamp(LocalDateTime.now())
                .actionType(task.getTaskType())
                .note(dto.getNote())                    // Твоя заметка с фронта
                .plantHeight(dto.getHeight())           // Твой рост с фронта
                .healthStatus(dto.getHealthStatus())     // Твой статус здоровья с фронта
                .imagePath(dto.getImagePath())
                .plant(plant)
                .build();
        careLogEntryRepository.save(logEntry);

        if (dto.getImagePath() != null && !dto.getImagePath().trim().isEmpty()) {
            plant.setImagePath(dto.getImagePath());
        }

        plantRepository.save(plant);

        if (plant.getIsActive() != null && !plant.getIsActive()) {
            return;
        }

        LocalDate nextDate;
        if ("WATERING".equals(task.getTaskType())) {
            int interval = (plant.getCustomWateringInterval() != null)
                    ? plant.getCustomWateringInterval()
                    : species.getWateringInterval();
            nextDate = today.plusDays(interval);
        } else {
            nextDate = today.plusDays(species.getFeedingInterval());
        }

        boolean taskExists = careTaskRepository.existsByPlantAndTaskTypeAndStatusAndScheduledDate(
                plant,
                task.getTaskType(),
                "PENDING",
                nextDate
        );

        if (!taskExists) {
            CareTask nextTask = CareTask.builder()
                    .taskType(task.getTaskType())
                    .scheduledDate(nextDate)
                    .status("PENDING")
                    .plant(plant)
                    .build();
            careTaskRepository.save(nextTask);
        }
    }

    @Transactional
    @Override
    public void archivePlant(Integer plantId) {
        Plant plant = plantRepository.findById(plantId)
                .orElseThrow(() -> new IllegalArgumentException("Растение не найдено с id: " + plantId));

        plant.setIsActive(false);
        plantRepository.save(plant);

        List<CareTask> activeTasks = careTaskRepository.findByPlantAndStatus(plant, "PENDING");
        for (CareTask task : activeTasks) {
            task.setStatus("CANCELLED");
        }
        careTaskRepository.saveAll(activeTasks);
    }

    private int getWateringInterval(Plant plant, Species species) {
        return (plant.getCustomWateringInterval() != null)
                ? plant.getCustomWateringInterval()
                : species.getWateringInterval();
    }
}