package com.airbnbmini.auth;

import com.airbnbmini.auth.dto.AuthResponse;
import com.airbnbmini.auth.dto.LoginRequest;
import com.airbnbmini.auth.dto.RegisterRequest;
import com.airbnbmini.auth.dto.UserDto;
import com.airbnbmini.common.ApiException;
import com.airbnbmini.config.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        String normalizedEmail = req.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ApiException(HttpStatus.CONFLICT, "Email này đã được sử dụng.");
        }

        Role targetRole = Role.GUEST;
        if (req.role() != null && !req.role().isBlank()) {
            String upper = req.role().trim().toUpperCase();
            if ("HOST".equals(upper)) {
                targetRole = Role.HOST;
            } else if (!"GUEST".equals(upper)) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Chỉ được đăng ký vai trò GUEST hoặc HOST.");
            }
        }

        User user = new User();
        user.setFullName(req.fullName().trim());
        user.setEmail(normalizedEmail);
        user.setPhone(req.phone().trim());
        user.setPasswordHash(passwordEncoder.encode(req.password()));
        user.setRole(targetRole);
        user.setActive(true);

        User saved = userRepository.save(user);
        String token = jwtService.generateToken(saved);
        return AuthResponse.of(token, jwtService.getExpirationMs(), UserDto.from(saved));
    }

    public AuthResponse login(LoginRequest req) {
        String normalizedEmail = req.email().trim().toLowerCase();
        User user = userRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Email hoặc mật khẩu không đúng."));

        if (!user.isActive()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Tài khoản của bạn đã bị quản trị viên khóa.");
        }

        if (!passwordEncoder.matches(req.password(), user.getPasswordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Email hoặc mật khẩu không đúng.");
        }

        String token = jwtService.generateToken(user);
        return AuthResponse.of(token, jwtService.getExpirationMs(), UserDto.from(user));
    }

    @Transactional
    public UserDto updateAvatar(Long userId, String avatarUrl) {
        if (avatarUrl == null || avatarUrl.isBlank() || avatarUrl.length() > 500) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Đường dẫn ảnh đại diện không hợp lệ.");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Không tìm thấy người dùng."));
        user.setAvatarUrl(avatarUrl.trim());
        return UserDto.from(userRepository.save(user));
    }
}
