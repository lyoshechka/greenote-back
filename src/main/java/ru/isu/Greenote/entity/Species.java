package ru.isu.Greenote.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "species")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Species {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "common_name", nullable = false)
    private String commonName;

    @Column(name = "watering_interval", nullable = false)
    private Integer wateringInterval;

    @Column(name = "feeding_interval", nullable = false)
    private Integer feedingInterval;
}