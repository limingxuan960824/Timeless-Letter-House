package com.timeletter.web;

import com.timeletter.service.AdminService;
import com.timeletter.web.dto.ApiResponse;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminApiController {

    private final AdminService adminService;

    @GetMapping("/users")
    public ApiResponse<List<Map<String, Object>>> users() {
        return ApiResponse.ok(adminService.listUsers());
    }

    @GetMapping("/letters-vault")
    public ApiResponse<List<Map<String, Object>>> vault() {
        return ApiResponse.ok(adminService.encryptedLetterVault());
    }

    @GetMapping("/expiring-panel")
    public ApiResponse<List<Map<String, Object>>> expiring() {
        return ApiResponse.ok(adminService.expiringOrdersNext7Days());
    }
}
