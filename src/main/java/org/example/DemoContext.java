package org.example;

import java.security.KeyPair;
import java.util.HashMap;
import java.util.Map;

public class DemoContext {
    public static Map<String, User> users = new HashMap<>();
    public static User admin;
    public static User editor;
    public static User currentUser;

    public static void init() throws Exception {
        KeyPair a = HashUtil.generateECKeyPair();
        KeyPair e = HashUtil.generateECKeyPair();

        admin = new User("admin", a, "ADMIN");
        editor = new User("editor", e, "EDITOR");

        users.put(admin.id, admin);
        users.put(editor.id, editor);

        currentUser = editor;
    }
}
