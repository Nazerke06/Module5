package org.qazcodenarxoz.module5.controller;

import lombok.RequiredArgsConstructor;
import org.qazcodenarxoz.module5.dto.ChangePasswordRequest;
import org.qazcodenarxoz.module5.dto.LoginRequest;
import org.qazcodenarxoz.module5.dto.RegisterRequest;
import org.qazcodenarxoz.module5.dto.TokenResponse;
import org.qazcodenarxoz.module5.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public TokenResponse login(@RequestBody LoginRequest request) {
        String token = authService.login(request);
        return new TokenResponse(token);
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public void register(@RequestBody RegisterRequest request) {
        authService.register(request);
    }

    @PostMapping("/change-password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(@RequestBody ChangePasswordRequest request) {
        authService.changePassword(request);
    }
}
