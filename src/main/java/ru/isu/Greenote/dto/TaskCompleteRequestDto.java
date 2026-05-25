package ru.isu.Greenote.dto;

import lombok.Data;

@Data
public class TaskCompleteRequestDto {
    private Float height;
    private String healthStatus;
    private String note;
    private String imagePath;
}