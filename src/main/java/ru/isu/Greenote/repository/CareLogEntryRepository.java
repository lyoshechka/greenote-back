package ru.isu.Greenote.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.isu.Greenote.entity.CareLogEntry;

@Repository
public interface CareLogEntryRepository extends JpaRepository<CareLogEntry, Integer> {

    Page<CareLogEntry> findByPlantIdOrderByTimestampDesc(Integer plantId, Pageable pageable);
}