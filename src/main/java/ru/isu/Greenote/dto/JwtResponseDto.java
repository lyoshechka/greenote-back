package ru.isu.Greenote.dto;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@Builder
public class JwtResponseDto {
    private String token;
    private Integer id;
    private String login;
    private String email;
    private String role;
}