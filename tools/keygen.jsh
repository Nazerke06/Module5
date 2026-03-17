import java.nio.file.*;
import java.security.*;
import java.util.*;

KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA");
kpg.initialize(2048);
KeyPair kp = kpg.generateKeyPair();

byte[] priv = kp.getPrivate().getEncoded(); // PKCS#8
byte[] pub = kp.getPublic().getEncoded();   // X.509 SubjectPublicKeyInfo

String toPem(String label, byte[] der) {
  String b64 = Base64.getEncoder().encodeToString(der);
  StringBuilder sb = new StringBuilder();
  sb.append("-----BEGIN ").append(label).append("-----\n");
  for (int i = 0; i < b64.length(); i += 64) {
    sb.append(b64, i, Math.min(i + 64, b64.length())).append('\n');
  }
  sb.append("-----END ").append(label).append("-----\n");
  return sb.toString();
}

Path dir = Paths.get("src/main/resources/keys");
Files.createDirectories(dir);
Files.writeString(dir.resolve("private.pem"), toPem("PRIVATE KEY", priv));
Files.writeString(dir.resolve("public.pem"), toPem("PUBLIC KEY", pub));

System.out.println("Generated keys in " + dir.toAbsolutePath());

