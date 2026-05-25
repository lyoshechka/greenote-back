package ru.isu.Greenote.dto;

import lombok.*;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TaskResponseDto {
    private Integer id;
    private String taskType;
    private LocalDate scheduledDate;
    private String status;
    private String plantNickname;
    private Integer plantId;
}