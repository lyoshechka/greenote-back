package ru.isu.Greenote.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.isu.Greenote.dto.UserCollectionSummaryDto;
import ru.isu.Greenote.entity.Plant;
import ru.isu.Greenote.entity.Species;

import java.util.List;

@Repository
public interface PlantRepository extends JpaRepository<Plant, Integer> {

    @Query("select p from Plant p join fetch p.species where p.user.id = :userId and p.location.id = :locationId and p.isActive = true")
    List<Plant> findActivePlantsByUserAndLocation(@Param("userId") Integer userId, @Param("locationId") Integer locationId);

    @Query("SELECT new ru.isu.Greenote.dto.UserCollectionSummaryDto(p.user.id, p.user.login, COUNT(p)) " +
            "FROM Plant p " +
            "GROUP BY p.user.id, p.user.login")
    List<UserCollectionSummaryDto> getUserCollectionsSummary();

    List<Plant> findByUserId(Integer userId);

    @Query("SELECT p FROM Plant p JOIN FETCH p.species WHERE p.species = :species")
    List<Plant> findBySpecies(Species species);

}