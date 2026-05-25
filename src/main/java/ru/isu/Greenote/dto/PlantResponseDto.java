package ru.isu.Greenote.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlantResponseDto {
    private Integer id;
    private String name;
    private String speciesName;
    private String locationName;
    private LocalDate lastWateringDate;
    private Integer customWateringInterval;

    private Float currentHeight;
    private String healthStatus;
    private String currentImagePath;
    @JsonProperty("isActive")
    private boolean isActive;
    private List<CareLogDto> careHistory;
}