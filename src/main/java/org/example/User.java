package org.example;

import java.security.KeyPair;
import java.security.PublicKey;

public class User {
    public final String id;
    private final KeyPair keyPair;
    public final String role; // "VIEWER", "EDITOR", "ADMIN"

    public User(String id, KeyPair kp, String role) {
        this.id = id;
        this.keyPair = kp;
        this.role = role;
    }
    public PublicKey getPublicKey() { return keyPair.getPublic(); }
    public java.security.PrivateKey getPrivateKey() { return keyPair.getPrivate(); }
}
