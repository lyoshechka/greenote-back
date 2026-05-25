package ru.isu.Greenote.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.isu.Greenote.entity.CareTask;
import ru.isu.Greenote.entity.Plant;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface CareTaskRepository extends JpaRepository<CareTask, Integer> {

    @Query("select t from CareTask t join fetch t.plant p where p.user.id = :userId and t.status = 'PENDING' and t.scheduledDate <= :targetDate order by t.scheduledDate asc")
    List<CareTask> findActualTasksForUser(@Param("userId") Integer userId, @Param("targetDate") LocalDate targetDate);

    @Query("SELECT t FROM CareTask t WHERE t.plant = :plant AND t.status = :status")
    List<CareTask> findByPlantAndStatus(@Param("plant") Plant plant, @Param("status") String status);

    @Query("select t from CareTask t join fetch t.plant p where p.user.id = :userId and t.status <> 'PENDING'")
    List<CareTask> profileTasks(@Param("userId") Integer userId);

    boolean existsByPlantAndTaskTypeAndStatusAndScheduledDate(
            Plant plant,
            String taskType,
            String status,
            LocalDate scheduledDate
    );

}