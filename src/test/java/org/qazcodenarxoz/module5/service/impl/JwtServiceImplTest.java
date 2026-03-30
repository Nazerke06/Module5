package org.qazcodenarxoz.module5.service.impl;

import com.nimbusds.jose.crypto.RSASSAVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.qazcodenarxoz.module5.config.JwtKeyConfig;
import org.qazcodenarxoz.module5.config.JwtProperties;
import org.qazcodenarxoz.module5.entity.Role;
import org.qazcodenarxoz.module5.entity.User;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceImplTest {

    private JwtServiceImpl jwtService;
    private JwtKeyConfig.RsaKeyProvider keys;

    @BeforeEach
    void setUp() throws Exception {
        org.springframework.core.io.ClassPathResource privateResource =
                new org.springframework.core.io.ClassPathResource("keys/private.pem");
        org.springframework.core.io.ClassPathResource publicResource =
                new org.springframework.core.io.ClassPathResource("keys/public.pem");

        keys = new JwtKeyConfig.RsaKeyProvider(
                org.qazcodenarxoz.module5.util.PemUtils.readRsaPrivateKey(privateResource),
                org.qazcodenarxoz.module5.util.PemUtils.readRsaPublicKey(publicResource)
        );

        JwtProperties props = new JwtProperties(
                "classpath:keys/private.pem",
                "classpath:keys/public.pem",
                Duration.ofHours(1)
        );

        jwtService = new JwtServiceImpl(keys, props);
    }

    @Test
    void generateToken_producesValidRs256Signature() throws Exception {
        String token = jwtService.generateToken(buildUser(1L, "Nurtas", Role.USER));

        SignedJWT jwt = SignedJWT.parse(token);
        assertThat(jwt.verify(new RSASSAVerifier(keys.publicKey()))).isTrue();
    }

    @Test
    void generateToken_subjectIsUsername() throws Exception {
        String token = jwtService.generateToken(buildUser(1L, "Nurtas", Role.USER));

        JWTClaimsSet claims = SignedJWT.parse(token).getJWTClaimsSet();
        assertThat(claims.getSubject()).isEqualTo("Nurtas");
    }

    @Test
    void generateToken_userIdClaimMatchesEntityId() throws Exception {
        String token = jwtService.generateToken(buildUser(42L, "Nurtas", Role.USER));

        JWTClaimsSet claims = SignedJWT.parse(token).getJWTClaimsSet();
        assertThat(claims.getLongClaim("userId")).isEqualTo(42L);
    }

    @Test
    void generateToken_roleClaimMatchesEntityRole() throws Exception {
        String token = jwtService.generateToken(buildUser(1L, "Aidos", Role.MANAGER));

        JWTClaimsSet claims = SignedJWT.parse(token).getJWTClaimsSet();
        assertThat(claims.getStringClaim("role")).isEqualTo("MANAGER");
    }

    @Test
    void generateToken_issueTimeIsPresent() throws Exception {
        Date before = Date.from(Instant.now().truncatedTo(ChronoUnit.SECONDS));
        String token = jwtService.generateToken(buildUser(1L, "Nurtas", Role.USER));
        Date after = new Date();

        JWTClaimsSet claims = SignedJWT.parse(token).getJWTClaimsSet();
        assertThat(claims.getIssueTime()).isNotNull();
        assertThat(claims.getIssueTime()).isBetween(before, after);
    }

    @Test
    void generateToken_expirationIsAfterIssueTime() throws Exception {
        String token = jwtService.generateToken(buildUser(1L, "Nurtas", Role.USER));

        JWTClaimsSet claims = SignedJWT.parse(token).getJWTClaimsSet();
        assertThat(claims.getExpirationTime()).isAfter(claims.getIssueTime());
    }

    @Test
    void generateToken_expirationReflectsTtl() throws Exception {
        Duration ttl = Duration.ofHours(1);
        String token = jwtService.generateToken(buildUser(1L, "Nurtas", Role.USER));

        JWTClaimsSet claims = SignedJWT.parse(token).getJWTClaimsSet();
        long diffSeconds = (claims.getExpirationTime().getTime() - claims.getIssueTime().getTime()) / 1000;

        assertThat(diffSeconds).isBetween(ttl.toSeconds() - 2, ttl.toSeconds());
    }

    @Test
    void generateToken_shortTtlProducesEarlyExpiration() throws Exception {
        JwtProperties shortProps = new JwtProperties(
                "classpath:keys/private.pem",
                "classpath:keys/public.pem",
                Duration.ofSeconds(5)
        );
        JwtServiceImpl shortLivedService = new JwtServiceImpl(keys, shortProps);

        String token = shortLivedService.generateToken(buildUser(1L, "Nurtas", Role.USER));

        JWTClaimsSet claims = SignedJWT.parse(token).getJWTClaimsSet();
        long diffSeconds = (claims.getExpirationTime().getTime() - claims.getIssueTime().getTime()) / 1000;

        assertThat(diffSeconds).isBetween(3L, 5L);
    }

    private User buildUser(Long id, String username, Role role) {
        return User.builder()
                .id(id)
                .username(username)
                .role(role)
                .password("irrelevant")
                .build();
    }
}