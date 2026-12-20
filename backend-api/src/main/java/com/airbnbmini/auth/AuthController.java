package com.airbnbmini.auth;

import com.airbnbmini.auth.dto.AuthResponse;
import com.airbnbmini.auth.dto.LoginRequest;
import com.airbnbmini.auth.dto.RegisterRequest;
import com.airbnbmini.auth.dto.UserDto;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    public UserDto me(@AuthenticationPrincipal User currentUser) {
        return UserDto.from(currentUser);
    }

    @PatchMapping("/avatar")
    public UserDto updateAvatar(
            @AuthenticationPrincipal User currentUser,
            @RequestBody Map<String, String> body
    ) {
        String avatarUrl = body != null ? body.get("avatarUrl") : null;
        return authService.updateAvatar(currentUser.getId(), avatarUrl);
    }
}
