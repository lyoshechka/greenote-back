package ru.isu.Greenote.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.isu.Greenote.entity.Species;

@Repository
public interface SpeciesRepository extends JpaRepository<Species, Integer> {
}