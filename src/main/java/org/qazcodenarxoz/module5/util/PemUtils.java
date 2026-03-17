package org.qazcodenarxoz.module5.util;

import org.springframework.core.io.Resource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

public final class PemUtils {

    private PemUtils() {
    }

    public static RSAPrivateKey readRsaPrivateKey(Resource resource) {
        byte[] der = readPem(resource, "PRIVATE KEY");
        try {
            KeyFactory kf = KeyFactory.getInstance("RSA");
            return (RSAPrivateKey) kf.generatePrivate(new PKCS8EncodedKeySpec(der));
        } catch (Exception e) {
            throw new IllegalArgumentException("Failed to parse RSA private key: " + safeName(resource), e);
        }
    }

    public static RSAPublicKey readRsaPublicKey(Resource resource) {
        byte[] der = readPem(resource, "PUBLIC KEY");
        try {
            KeyFactory kf = KeyFactory.getInstance("RSA");
            return (RSAPublicKey) kf.generatePublic(new X509EncodedKeySpec(der));
        } catch (Exception e) {
            throw new IllegalArgumentException("Failed to parse RSA public key: " + safeName(resource), e);
        }
    }

    private static byte[] readPem(Resource resource, String type) {
        String pem;
        try {
            pem = new String(resource.getInputStream().readAllBytes(), StandardCharsets.US_ASCII);
        } catch (IOException e) {
            throw new IllegalArgumentException("Failed to read key: " + safeName(resource), e);
        }

        String begin = "-----BEGIN " + type + "-----";
        String end = "-----END " + type + "-----";
        int start = pem.indexOf(begin);
        int stop = pem.indexOf(end);
        if (start < 0 || stop < 0 || stop <= start) {
            throw new IllegalArgumentException("PEM does not contain " + begin + " ... " + end + ": " + safeName(resource));
        }

        String base64 = pem.substring(start + begin.length(), stop)
                .replace("\r", "")
                .replace("\n", "")
                .trim();
        return Base64.getDecoder().decode(base64);
    }

    private static String safeName(Resource resource) {
        try {
            return resource.getDescription();
        } catch (Exception ignored) {
            return "<resource>";
        }
    }
}

