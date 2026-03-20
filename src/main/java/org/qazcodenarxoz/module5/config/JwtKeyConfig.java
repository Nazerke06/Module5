package org.qazcodenarxoz.module5.config;

import org.qazcodenarxoz.module5.util.PemUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;

import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;

@Configuration
public class JwtKeyConfig {

    @Bean
    public RsaKeyProvider rsaKeyProvider(JwtProperties props, ResourceLoader resourceLoader) {
        Resource privateKeyResource = resourceLoader.getResource(props.privateKeyLocation());
        Resource publicKeyResource = resourceLoader.getResource(props.publicKeyLocation());

        RSAPrivateKey privateKey = PemUtils.readRsaPrivateKey(privateKeyResource);
        RSAPublicKey publicKey = PemUtils.readRsaPublicKey(publicKeyResource);

        return new RsaKeyProvider(privateKey, publicKey);
    }

    public record RsaKeyProvider(RSAPrivateKey privateKey, RSAPublicKey publicKey) {
    }
}

