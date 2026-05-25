package ru.isu.Greenote.service;

import org.springframework.transaction.annotation.Transactional;
import ru.isu.Greenote.dto.TaskCompleteRequestDto;
import ru.isu.Greenote.entity.Plant;

public interface CarePlanningService {
    void generateInitialTasks(Plant plant);

    @Transactional
    void handleTaskCompletion(Integer taskId, TaskCompleteRequestDto dto);

    @Transactional
    void archivePlant(Integer plantId);
}