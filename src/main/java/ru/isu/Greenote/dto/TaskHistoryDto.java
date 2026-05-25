package ru.isu.Greenote.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@Builder
public class TaskHistoryDto {private Integer id;
    private String plantNickname;
    private String taskType;
    private LocalDate scheduledDate;
    private String status;

}
