package org.qazcodenarxoz.module5.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nimbusds.jose.crypto.RSASSAVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.junit.jupiter.api.Test;
import org.qazcodenarxoz.module5.config.JwtKeyConfig;
import org.qazcodenarxoz.module5.entity.Role;
import org.qazcodenarxoz.module5.entity.User;
import org.qazcodenarxoz.module5.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper objectMapper;

    @Autowired
    JwtKeyConfig.RsaKeyProvider keys;

    @Autowired
    UserRepository userRepository;

    @Autowired
    PasswordEncoder passwordEncoder;

    @Test
    void login_success_returnsSignedJwtWithRequiredClaims() throws Exception {
        userRepository.deleteAll();
        User saved = userRepository.save(User.builder()
                .username("Nurtas")
                .password(passwordEncoder.encode("password"))
                .role(Role.USER)
                .build());

        String body = """
                {"username":"Nazerke","password":"password"}
                """;

        String json = mvc.perform(post("/api/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isString())
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode root = objectMapper.readTree(json);
        String token = root.get("token").asText();

        SignedJWT jwt = SignedJWT.parse(token);
        assertThat(jwt.verify(new RSASSAVerifier(keys.publicKey()))).isTrue();

        JWTClaimsSet claims = jwt.getJWTClaimsSet();
        assertThat(claims.getSubject()).isEqualTo("Nazerke");
        assertThat(claims.getLongClaim("userId")).isEqualTo(saved.getId());
        assertThat(claims.getStringClaim("role")).isEqualTo("USER");
        assertThat(claims.getIssueTime()).isNotNull();
        assertThat(claims.getExpirationTime()).isNotNull();
        assertThat(claims.getExpirationTime()).isAfter(claims.getIssueTime());
    }

    @Test
    void login_wrongPassword_returns401() throws Exception {
        userRepository.deleteAll();
        userRepository.save(User.builder()
                .username("Nazerke")
                .password(passwordEncoder.encode("password"))
                .role(Role.USER)
                .build());

        String body = """
                {"username":"Nazerke","password":"wrong"}
                """;

        mvc.perform(post("/api/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void login_unknownUser_returns401() throws Exception {
        userRepository.deleteAll();

        String body = """
                {"username":"NoSuchUser","password":"password"}
                """;

        mvc.perform(post("/api/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void register_success_returns201() throws Exception {
        userRepository.deleteAll();

        String body = """
            {"username":"NewUser","password":"password"}
            """;

        mvc.perform(post("/api/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated());

        assertThat(userRepository.findByUsername("NewUser")).isPresent();
    }

    @Test
    void register_duplicateUsername_returns409() throws Exception {
        userRepository.deleteAll();
        userRepository.save(User.builder()
                .username("Nurtas")
                .password(passwordEncoder.encode("password"))
                .role(Role.USER)
                .build());

        String body = """
            {"username":"Nurtas","password":"anotherPassword"}
            """;

        mvc.perform(post("/api/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict());
    }

    @Test
    void changePassword_success_returns204AndPasswordIsUpdated() throws Exception {
        userRepository.deleteAll();
        userRepository.save(User.builder()
                .username("Nurtas")
                .password(passwordEncoder.encode("oldPassword"))
                .role(Role.USER)
                .build());

        String body = """
            {"username":"Nurtas","oldPassword":"oldPassword","newPassword":"newPassword"}
            """;

        mvc.perform(post("/api/users/change-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNoContent());

        User updated = userRepository.findByUsername("Nurtas").orElseThrow();
        assertThat(passwordEncoder.matches("newPassword", updated.getPassword())).isTrue();
    }

    @Test
    void changePassword_wrongOldPassword_returns401() throws Exception {
        userRepository.deleteAll();
        userRepository.save(User.builder()
                .username("Nurtas")
                .password(passwordEncoder.encode("oldPassword"))
                .role(Role.USER)
                .build());

        String body = """
            {"username":"Nurtas","oldPassword":"wrong","newPassword":"newPassword"}
            """;

        mvc.perform(post("/api/users/change-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void changePassword_unknownUser_returns401() throws Exception {
        userRepository.deleteAll();

        String body = """
            {"username":"Ghost","oldPassword":"oldPassword","newPassword":"newPassword"}
            """;

        mvc.perform(post("/api/users/change-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized());
    }
}

