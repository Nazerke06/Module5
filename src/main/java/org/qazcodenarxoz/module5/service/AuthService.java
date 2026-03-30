package org.qazcodenarxoz.module5.service;

import org.qazcodenarxoz.module5.dto.ChangePasswordRequest;
import org.qazcodenarxoz.module5.dto.LoginRequest;
import org.qazcodenarxoz.module5.dto.RegisterRequest;

public interface AuthService {
    String login(LoginRequest request);

    void register(RegisterRequest request);

    void changePassword(ChangePasswordRequest request);
}