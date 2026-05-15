package com.timeletter.service;

import com.timeletter.entity.AppUser;
import com.timeletter.repository.AppUserRepository;
import com.timeletter.security.JwtService;
import com.timeletter.web.dto.LoginRequest;
import com.timeletter.web.dto.RegisterRequest;
import com.timeletter.web.error.BusinessException;
import java.time.Instant;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public Map<String, Object> register(RegisterRequest req) {
        if (appUserRepository.existsByPhone(req.phone())) {
            throw new BusinessException(409, "手机号已注册");
        }
        String encoded = passwordEncoder.encode(req.password());
        AppUser u =
                AppUser.builder()
                        .phone(req.phone())
                        .passwordHash(encoded)
                        // 兼容旧库 gesture_password 仍为 NOT NULL：写入同一密文，业务只使用 password_hash
                        .gesturePassword(encoded)
                        .createdAt(Instant.now())
                        .build();
        u = appUserRepository.save(u);
        return Map.of("userId", u.getId(), "message", "注册成功");
    }

    public Map<String, Object> login(LoginRequest req) {
        AppUser u =
                appUserRepository
                        .findByPhone(req.phone())
                        .orElseThrow(() -> new BusinessException(401, "用户不存在"));
        if (u.getPasswordHash() == null
                || !passwordEncoder.matches(req.password(), u.getPasswordHash())) {
            throw new BusinessException(401, "手机号或密码错误");
        }
        String token = jwtService.createToken(u.getId());
        return Map.of("token", token, "expiresInDays", 7);
    }
}
