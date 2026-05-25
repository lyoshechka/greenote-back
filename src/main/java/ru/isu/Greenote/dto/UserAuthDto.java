package ru.isu.Greenote.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserAuthDto {
    private String login;
    private String password;
    private String email;
    private String role;
}