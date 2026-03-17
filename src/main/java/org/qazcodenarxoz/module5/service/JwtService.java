package org.qazcodenarxoz.module5.service;

import com.nimbusds.jose.JOSEObjectType;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.qazcodenarxoz.module5.config.JwtKeyConfig;
import org.qazcodenarxoz.module5.config.JwtProperties;
import org.qazcodenarxoz.module5.entity.User;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Date;

@Service
public class JwtService {

    private final JwtKeyConfig.RsaKeyProvider keys;
    private final JwtProperties props;

    public JwtService(JwtKeyConfig.RsaKeyProvider keys, JwtProperties props) {
        this.keys = keys;
        this.props = props;
    }

    public String generateToken(User user) {
        Instant now = Instant.now();
        Instant exp = now.plus(props.ttl());

        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .subject(user.getUsername())
                .claim("userId", user.getId())
                .claim("role", user.getRole().name())
                .issueTime(Date.from(now))
                .expirationTime(Date.from(exp))
                .build();

        SignedJWT signedJwt = new SignedJWT(
                new JWSHeader.Builder(JWSAlgorithm.RS256).type(JOSEObjectType.JWT).build(),
                claims
        );

        try {
            signedJwt.sign(new RSASSASigner(keys.privateKey()));
        } catch (Exception e) {
            throw new IllegalStateException("Failed to sign JWT", e);
        }

        return signedJwt.serialize();
    }
}

