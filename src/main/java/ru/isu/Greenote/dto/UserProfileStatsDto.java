package ru.isu.Greenote.dto;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserProfileStatsDto {
    private long completed;
    private long canceled;
    private long total;
}