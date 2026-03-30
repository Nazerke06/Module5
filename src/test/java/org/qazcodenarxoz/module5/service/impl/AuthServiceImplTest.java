package org.qazcodenarxoz.module5.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.qazcodenarxoz.module5.dto.ChangePasswordRequest;
import org.qazcodenarxoz.module5.dto.LoginRequest;
import org.qazcodenarxoz.module5.dto.RegisterRequest;
import org.qazcodenarxoz.module5.entity.Role;
import org.qazcodenarxoz.module5.entity.User;
import org.qazcodenarxoz.module5.repository.UserRepository;
import org.qazcodenarxoz.module5.service.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    UserRepository userRepository;

    @Mock
    JwtService jwtService;

    @Mock
    PasswordEncoder passwordEncoder;

    @InjectMocks
    AuthServiceImpl authService;

    @Test
    void login_success_returnsToken() {
        User user = buildUser("Nurtas", "hashed");
        when(userRepository.findByUsername("Nurtas")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password", "hashed")).thenReturn(true);
        when(jwtService.generateToken(user)).thenReturn("jwt-token");

        String token = authService.login(new LoginRequest("Nurtas", "password"));

        assertThat(token).isEqualTo("jwt-token");
    }

    @Test
    void login_unknownUser_throws401() {
        when(userRepository.findByUsername("Ghost")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(new LoginRequest("Ghost", "password")))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(ex -> assertThat(((ResponseStatusException) ex).getStatusCode())
                        .isEqualTo(HttpStatus.UNAUTHORIZED));
    }

    @Test
    void login_wrongPassword_throws401() {
        User user = buildUser("Nurtas", "hashed");
        when(userRepository.findByUsername("Nurtas")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "hashed")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(new LoginRequest("Nurtas", "wrong")))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(ex -> assertThat(((ResponseStatusException) ex).getStatusCode())
                        .isEqualTo(HttpStatus.UNAUTHORIZED));
    }

    @Test
    void register_success_savesEncodedUserWithRoleUser() {
        when(userRepository.findByUsername("Nazerke")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("password")).thenReturn("hashed");

        authService.register(new RegisterRequest("Nazerke", "password"));

        verify(userRepository).save(argThat(u ->
                u.getUsername().equals("Nazerke") &&
                        u.getPassword().equals("hashed") &&
                        u.getRole() == Role.USER
        ));
    }

    @Test
    void register_duplicateUsername_throws409() {
        when(userRepository.findByUsername("Nurtas")).thenReturn(Optional.of(buildUser("Nurtas", "hashed")));

        assertThatThrownBy(() -> authService.register(new RegisterRequest("Nurtas", "password")))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(ex -> assertThat(((ResponseStatusException) ex).getStatusCode())
                        .isEqualTo(HttpStatus.CONFLICT));

        verify(userRepository, never()).save(any());
    }

    @Test
    void changePassword_success_savesNewHashedPassword() {
        User user = buildUser("Nurtas", "oldHashed");
        when(userRepository.findByUsername("Nurtas")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("oldPass", "oldHashed")).thenReturn(true);
        when(passwordEncoder.encode("newPass")).thenReturn("newHashed");

        authService.changePassword(new ChangePasswordRequest("Nurtas", "oldPass", "newPass"));

        verify(userRepository).save(argThat(u -> u.getPassword().equals("newHashed")));
    }

    @Test
    void changePassword_unknownUser_throws401() {
        when(userRepository.findByUsername("Ghost")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.changePassword(
                new ChangePasswordRequest("Ghost", "oldPass", "newPass")))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(ex -> assertThat(((ResponseStatusException) ex).getStatusCode())
                        .isEqualTo(HttpStatus.UNAUTHORIZED));
    }

    @Test
    void changePassword_wrongOldPassword_throws401() {
        User user = buildUser("Nurtas", "oldHashed");
        when(userRepository.findByUsername("Nurtas")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "oldHashed")).thenReturn(false);

        assertThatThrownBy(() -> authService.changePassword(
                new ChangePasswordRequest("Nurtas", "wrong", "newPass")))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(ex -> assertThat(((ResponseStatusException) ex).getStatusCode())
                        .isEqualTo(HttpStatus.UNAUTHORIZED));

        verify(userRepository, never()).save(any());
    }

    private User buildUser(String username, String password) {
        return User.builder()
                .username(username)
                .password(password)
                .role(Role.USER)
                .build();
    }
}