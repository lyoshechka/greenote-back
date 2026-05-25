package ru.isu.Greenote.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ru.isu.Greenote.dto.*;
import ru.isu.Greenote.entity.CareLogEntry;
import ru.isu.Greenote.entity.Location;
import ru.isu.Greenote.entity.Plant;
import ru.isu.Greenote.entity.Species;
import ru.isu.Greenote.entity.User;
import ru.isu.Greenote.repository.LocationRepository;
import ru.isu.Greenote.repository.PlantRepository;
import ru.isu.Greenote.repository.SpeciesRepository;
import ru.isu.Greenote.repository.UserRepository;
import ru.isu.Greenote.service.CarePlanningService;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/plants")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class PlantController {

    private final PlantRepository plantRepository;
    private final UserRepository userRepository;
    private final SpeciesRepository speciesRepository;
    private final LocationRepository locationRepository;
    private final CarePlanningService carePlanningService;

    @PostMapping
    public ResponseEntity<PlantResponseDto> createPlant(@RequestBody PlantCreateDto dto) {
        User user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));

        Species species = speciesRepository.findById(dto.getSpeciesId())
                .orElseThrow(() -> new IllegalArgumentException("Вид растения не найден"));

        Location location = locationRepository.findById(dto.getLocationId())
                .orElseThrow(() -> new IllegalArgumentException("Локация не найдена"));

        Plant plant = Plant.builder()
                .nickname(dto.getName())
                .species(species)
                .location(location)
                .user(user)
                .customWateringInterval(dto.getCustomWateringInterval())
                .dateAdded(LocalDate.now())
                .isActive(true)
                .build();

        Plant savedPlant = plantRepository.save(plant);
        carePlanningService.generateInitialTasks(savedPlant);

        PlantResponseDto response = PlantResponseDto.builder()
                .id(savedPlant.getId())
                .name(savedPlant.getNickname())
                .speciesName(species.getCommonName())
                .locationName(location.getName())
                .customWateringInterval(savedPlant.getCustomWateringInterval())
                .isActive(savedPlant.getIsActive())
                .build();

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/tasks/{taskId}/complete")
    public ResponseEntity<Void> completeTask(
            @PathVariable Integer taskId,
            @RequestBody TaskCompleteRequestDto dto
    ) {
        carePlanningService.handleTaskCompletion(taskId, dto);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{plantId}")
    @Transactional(readOnly = true)
    public ResponseEntity<PlantResponseDto> getPlantDetails(@PathVariable Integer plantId) {

        Plant plant = plantRepository.findById(plantId)
                .orElseThrow(() -> new RuntimeException("Растение не найдено с id: " + plantId));

        List<CareLogEntry> sortedLogs = plant.getLogEntries().stream()
                .sorted(Comparator.comparing(CareLogEntry::getTimestamp).reversed())
                .toList();

        Float currentHeight = null;
        String healthStatus = "UNKNOWN";
        String currentImagePath = plant.getImagePath();

        if (!sortedLogs.isEmpty()) {
            CareLogEntry latestLog = sortedLogs.get(0);
            if (latestLog.getPlantHeight() != null) {
                currentHeight = latestLog.getPlantHeight();
            }
            if (latestLog.getHealthStatus() != null) {
                healthStatus = latestLog.getHealthStatus();
            }
            if (latestLog.getImagePath() != null) {
                currentImagePath = latestLog.getImagePath();
            }
        }

        LocalDate lastWatering = sortedLogs.isEmpty() ? null : sortedLogs.get(0).getTimestamp().toLocalDate();

        List<CareLogDto> careHistoryDto = sortedLogs.stream()
                .map(log -> {
                    String friendlyType = "Уход";
                    if ("WATERING".equals(log.getActionType())) {
                        friendlyType = "Полив 💧";
                    } else if ("FEEDING".equals(log.getActionType())) {
                        friendlyType = "Подкормка 🧪";
                    } else if (log.getActionType() != null) {
                        friendlyType = log.getActionType();
                    }

                    return CareLogDto.builder()
                            .id(log.getId())
                            .actionDate(log.getTimestamp() != null ? log.getTimestamp().toLocalDate() : null)
                            .actionType(friendlyType)
                            .note(log.getNote())
                            .plantHeight(log.getPlantHeight())
                            .healthStatus(log.getHealthStatus())
                            .imagePath(log.getImagePath())
                            .build();
                })
                .toList();

        PlantResponseDto response = PlantResponseDto.builder()
                .id(plant.getId())
                .name(plant.getNickname())
                .speciesName(plant.getSpecies() != null ? plant.getSpecies().getCommonName() : "Без вида")
                .locationName(plant.getLocation() != null ? plant.getLocation().getName() : "Без локации")
                .lastWateringDate(lastWatering)
                .customWateringInterval(plant.getCustomWateringInterval())
                .isActive(plant.getIsActive())
                .currentHeight(currentHeight)
                .healthStatus(healthStatus)
                .currentImagePath(currentImagePath)
                .careHistory(careHistoryDto)
                .build();

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{plantId}")
    @Transactional
    public ResponseEntity<PlantResponseDto> updatePlantInline(
            @PathVariable Integer plantId,
            @RequestBody PlantCreateDto dto
    ) {
        Plant plant = plantRepository.findById(plantId)
                .orElseThrow(() -> new RuntimeException("Растение не найдено с id: " + plantId));

        if (dto.getName() != null) {
            plant.setNickname(dto.getName());
        }
        plant.setCustomWateringInterval(dto.getCustomWateringInterval());

        if (dto.getLocationId() != null) {
            Location location = locationRepository.findById(dto.getLocationId())
                    .orElseThrow(() -> new IllegalArgumentException("Локация не найдена"));
            plant.setLocation(location);
        }

        if (dto.getSpeciesId() != null) {
            Species species = speciesRepository.findById(dto.getSpeciesId())
                    .orElseThrow(() -> new IllegalArgumentException("Вид растения не найден"));
            plant.setSpecies(species);
        }

        carePlanningService.generateInitialTasks(plant);

        Plant updatedPlant = plantRepository.saveAndFlush(plant);

        PlantResponseDto response = PlantResponseDto.builder()
                .id(updatedPlant.getId())
                .name(updatedPlant.getNickname())
                .speciesName(updatedPlant.getSpecies() != null ? updatedPlant.getSpecies().getCommonName() : "Без вида")
                .locationName(updatedPlant.getLocation() != null ? updatedPlant.getLocation().getName() : "Без локации")
                .customWateringInterval(updatedPlant.getCustomWateringInterval())
                .isActive(updatedPlant.getIsActive())
                .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/user/{userId}")
    @Transactional(readOnly = true)
    public ResponseEntity<List<PlantResponseDto>> getUserCollection(@PathVariable Integer userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден с id: " + userId));

        List<PlantResponseDto> collection = user.getPlants().stream()
                .map(plant -> PlantResponseDto.builder()
                        .id(plant.getId())
                        .name(plant.getNickname())
                        .speciesName(plant.getSpecies() != null ? plant.getSpecies().getCommonName() : "Без вида")
                        .currentImagePath(plant.getImagePath())
                        .isActive(plant.getIsActive())
                        .build())
                .toList();

        return ResponseEntity.ok(collection);
    }

    @PutMapping("/{plantId}/archive")
    public ResponseEntity<Void> archivePlant(@PathVariable Integer plantId) {
        carePlanningService.archivePlant(plantId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/upload-photo")
    public ResponseEntity<String> uploadPhoto(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body("Файл пуст");
        }

        try {
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename != null ? originalFilename.substring(originalFilename.lastIndexOf(".")) : ".jpg";
            String uniqueFilename = UUID.randomUUID().toString() + extension;

            String rootPath = System.getProperty("user.dir");
            String uploadDir = rootPath + File.separator + "uploads" + File.separator;

            File dir = new File(uploadDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            File destFile = new File(uploadDir + uniqueFilename);
            file.transferTo(destFile);

            return ResponseEntity.ok(uniqueFilename);
        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Ошибка при сохранении файла на сервере");
        }
    }

    @GetMapping("/collections")
    public ResponseEntity<List<UserCollectionSummaryDto>> getAllCollections() {
        List<UserCollectionSummaryDto> summaries = plantRepository.getUserCollectionsSummary();
        return ResponseEntity.ok(summaries);
    }
}