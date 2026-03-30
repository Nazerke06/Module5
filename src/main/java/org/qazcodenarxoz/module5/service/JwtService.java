package org.qazcodenarxoz.module5.service;

import org.qazcodenarxoz.module5.entity.User;

public interface JwtService {
    String generateToken(User user);
}