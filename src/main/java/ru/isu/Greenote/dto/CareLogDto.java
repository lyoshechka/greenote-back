package ru.isu.Greenote.dto;

import lombok.*;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CareLogDto {
    private Integer id;
    private LocalDate actionDate;
    private String actionType;
    private String note;
    private Float plantHeight;
    private String healthStatus;
    private String imagePath;
}