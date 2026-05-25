package ru.isu.Greenote.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlantCreateDto {
    @NotBlank(message = "Имя растения не может быть пустым")
    private String name;

    @NotNull(message = "ID вида обязательно")
    private Integer speciesId;

    @NotNull(message = "ID локации обязательно")
    private Integer locationId;

    @NotNull(message = "ID пользователя обязательно")
    private Integer userId;

    @Min(value = 1, message = "Интервал полива должен быть не менее 1 дня")
    private Integer customWateringInterval;
}