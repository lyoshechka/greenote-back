package ru.isu.Greenote.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserCollectionSummaryDto {
    private Integer userId;
    private String login;
    private Long plantCount;
}
