package ru.isu.Greenote.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.isu.Greenote.entity.Location;
import ru.isu.Greenote.entity.Plant;
import ru.isu.Greenote.entity.Species;
import ru.isu.Greenote.repository.LocationRepository;
import ru.isu.Greenote.repository.PlantRepository;
import ru.isu.Greenote.repository.SpeciesRepository;
import ru.isu.Greenote.repository.PlantRepository;
import ru.isu.Greenote.service.CarePlanningServiceImpl;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class DictionaryController {

    private final SpeciesRepository speciesRepository;
    private final LocationRepository locationRepository;
    private final PlantRepository plantRepository;
    private final CarePlanningServiceImpl carePlanningServiceImpl;

    @PostMapping("/species")
    public ResponseEntity<Species> createSpecies(@RequestBody Species newSpecies) {
        newSpecies.setId(null);
        Species saved = speciesRepository.save(newSpecies);
        return ResponseEntity.ok(saved);
    }

    @GetMapping("/species")
    public ResponseEntity<List<Species>> getAllSpecies() {
        return ResponseEntity.ok(speciesRepository.findAll());
    }

    @GetMapping("/locations")
    public ResponseEntity<List<Location>> getAllLocations() {
        return ResponseEntity.ok(locationRepository.findAll());
    }

    @PutMapping("/species/{id}")
    public ResponseEntity<Species> updateSpecies(@PathVariable Integer id, @RequestBody Species updatedSpecies) {
        return speciesRepository.findById(id)
                .map(existingSpecies -> {
                    existingSpecies.setCommonName(updatedSpecies.getCommonName());
                    existingSpecies.setWateringInterval(updatedSpecies.getWateringInterval());
                    existingSpecies.setFeedingInterval(updatedSpecies.getFeedingInterval());

                    Species saved = speciesRepository.save(existingSpecies);

                    List<Plant> plants = plantRepository.findBySpecies(saved);
                    System.out.println(plants);
                     for (Plant plant : plants) {
                         carePlanningServiceImpl.generateInitialTasks(plant);
                     }

                    return ResponseEntity.ok(saved);
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}