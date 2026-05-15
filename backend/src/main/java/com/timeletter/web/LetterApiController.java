package com.timeletter.web;

import com.timeletter.security.CurrentUserHolder;
import com.timeletter.service.LetterService;
import com.timeletter.service.LetterService.MyLetterDto;
import com.timeletter.service.LetterService.UnsealResponse;
import com.timeletter.web.dto.ApiResponse;
import com.timeletter.web.dto.CreateLetterRequest;
import com.timeletter.web.dto.LetterIdRequest;
import com.timeletter.web.dto.RenewRequest;
import com.timeletter.web.dto.ResealRequest;
import com.timeletter.web.error.BusinessException;
import jakarta.validation.Valid;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/letter")
@RequiredArgsConstructor
public class LetterApiController {

    private final LetterService letterService;

    @PostMapping("/create")
    public ApiResponse<Map<String, Object>> create(@Valid @RequestBody CreateLetterRequest req) {
        return ApiResponse.ok(letterService.createLetter(req, CurrentUserHolder.getUserId()));
    }

    @GetMapping("/my-letters")
    public ApiResponse<List<MyLetterDto>> myLetters() {
        return ApiResponse.ok(letterService.myLetters(CurrentUserHolder.getUserId()));
    }

    /**
     * 使用 Map 解析请求体，兼容 letterId/letter_id、early/acknowledgeEarlyUnlock 等多种写法，避免 Record
     * 反序列化在部分环境下丢字段导致提前拆开确认恒为 false。
     */
    @PostMapping("/unseal")
    public ApiResponse<UnsealResponse> unseal(@RequestBody Map<String, Object> body) {
        long letterId = parseLetterId(body);
        boolean ack = parseEarlyAck(body);
        return ApiResponse.ok(letterService.unseal(letterId, CurrentUserHolder.getUserId(), ack));
    }

    private static long parseLetterId(Map<String, Object> body) {
        Object v = body.get("letterId");
        if (v == null) {
            v = body.get("letter_id");
        }
        if (v == null) {
            throw new BusinessException(400, "缺少 letterId");
        }
        if (v instanceof Number n) {
            return n.longValue();
        }
        try {
            return Long.parseLong(String.valueOf(v).trim());
        } catch (NumberFormatException e) {
            throw new BusinessException(400, "letterId 格式无效");
        }
    }

    private static boolean parseEarlyAck(Map<String, Object> body) {
        String[] keys = {
            "acknowledgeEarlyUnlock",
            "acknowledge_early_unlock",
            "early",
            "earlyUnlock",
            "early_unlock"
        };
        for (String k : keys) {
            if (truthy(body.get(k))) {
                return true;
            }
        }
        return false;
    }

    private static boolean truthy(Object v) {
        if (v == null) {
            return false;
        }
        if (Boolean.TRUE.equals(v)) {
            return true;
        }
        if (v instanceof String s) {
            return "true".equalsIgnoreCase(s.trim()) || "1".equals(s.trim());
        }
        if (v instanceof Number n) {
            return n.intValue() != 0;
        }
        return false;
    }

    @PostMapping("/destroy")
    public ApiResponse<Void> destroy(@Valid @RequestBody LetterIdRequest req) {
        letterService.destroy(req.letterId(), CurrentUserHolder.getUserId());
        return ApiResponse.okMsg("已销毁");
    }

    @PostMapping("/renew")
    public ApiResponse<Map<String, Object>> renew(@Valid @RequestBody RenewRequest req) {
        Instant newSeal =
                letterService.renew(
                        req.letterId(), req.additionalDays(), CurrentUserHolder.getUserId());
        return ApiResponse.ok(Map.of("newSealTime", newSeal.toString()));
    }

    @PostMapping("/reseal")
    public ApiResponse<Map<String, Object>> reseal(@Valid @RequestBody ResealRequest req) {
        return ApiResponse.ok(
                letterService.reseal(req.letterId(), req.sealTime(), CurrentUserHolder.getUserId()));
    }

    @GetMapping("/expiring-soon")
    public ApiResponse<List<MyLetterDto>> expiringSoon() {
        return ApiResponse.ok(letterService.expiringSoon(CurrentUserHolder.getUserId()));
    }
}
