package com.timeletter.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "garden_plant")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GardenPlant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "letter_id", nullable = false)
    private Long letterId;

    @Column(name = "plant_type", nullable = false, length = 20)
    @Builder.Default
    private String plantType = "seed";

    @Column(name = "growth_value", nullable = false)
    @Builder.Default
    private int growthValue = 0;

    @Column(name = "last_growth_time")
    private Instant lastGrowthTime;
}
