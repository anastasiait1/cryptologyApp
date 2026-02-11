package org.example;

import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.Base64;

public class HashUtil {
    public static String sha256(String input) { //вычисление хэша картины
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] h = md.digest(input.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(h);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
    private static String bytesToHex(byte[] bytes) { //байты в читаемую строку
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) sb.append(String.format("%02x", b));
        return sb.toString();
    }

    // генерирует ключи (приватный и публичный) на алгоритме эллиптических кривых
    public static KeyPair generateECKeyPair() throws GeneralSecurityException {
        KeyPairGenerator kpg = KeyPairGenerator.getInstance("EC");
        kpg.initialize(256);
        return kpg.generateKeyPair();
    }

    public static String sign(PrivateKey pk, String data) throws Exception {  //создание цифровой подписи данных владельцем приватного ключа
        Signature sig = Signature.getInstance("SHA256withECDSA");
        sig.initSign(pk);
        sig.update(data.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(sig.sign());
    }

    public static boolean verify(PublicKey pub, String data, String signature) throws Exception { //проверка data и signature
        Signature sig = Signature.getInstance("SHA256withECDSA");
        sig.initVerify(pub);
        sig.update(data.getBytes(StandardCharsets.UTF_8));
        return sig.verify(Base64.getDecoder().decode(signature));
    }
}
