package com.timeletter.repository;

import com.timeletter.entity.GardenPlant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GardenPlantRepository extends JpaRepository<GardenPlant, Long> {

    List<GardenPlant> findByUserIdOrderByIdDesc(Long userId);

    Optional<GardenPlant> findByLetterId(Long letterId);

    void deleteByLetterId(Long letterId);
}
