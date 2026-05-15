package com.timeletter.web;

import com.timeletter.security.CurrentUserHolder;
import com.timeletter.service.GardenService;
import com.timeletter.web.dto.ApiResponse;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/garden")
@RequiredArgsConstructor
public class GardenApiController {

    private final GardenService gardenService;

    @GetMapping("/my-plants")
    public ApiResponse<List<Map<String, Object>>> myPlants() {
        return ApiResponse.ok(gardenService.myPlants(CurrentUserHolder.getUserId()));
    }

    @GetMapping("/plant-detail")
    public ApiResponse<Map<String, Object>> plantDetail(@RequestParam Long letterId) {
        return ApiResponse.ok(
                gardenService.plantDetail(letterId, CurrentUserHolder.getUserId()));
    }
}
