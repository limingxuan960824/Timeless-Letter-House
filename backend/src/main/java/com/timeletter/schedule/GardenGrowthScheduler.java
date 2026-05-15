package com.timeletter.schedule;

import com.timeletter.service.GardenService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j
public class GardenGrowthScheduler {

    private final GardenService gardenService;

    /** 每天 01:00 根据封存天数更新花园植物 */
    @Scheduled(cron = "0 0 1 * * ?")
    @Transactional
    public void updateGrowth() {
        gardenService.refreshAllPlants();
        log.info("Garden growth refresh completed");
    }
}
