package org.example;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Ledger {
    private final List<Block> chain = new ArrayList<>();

    private final Map<String, String> lastHash = new HashMap<>();

    private final Map<String, java.security.PublicKey> usersPublicKeys;

    public Ledger(Map<String, java.security.PublicKey> usersPublicKeys) {
        this.usersPublicKeys = usersPublicKeys;
    }

    public synchronized boolean appendBlock(Block b) throws Exception {
        //существует ли автор
        if (!usersPublicKeys.containsKey(b.authorId)) {
            throw new SecurityException("Unknown author");
        }
        //проверка подписи блоков
        String sigPayload = b.paintingId + "|" + b.prevHash + "|" + b.contentHash + "|" + b.timestamp;
        boolean ok = HashUtil.verify(usersPublicKeys.get(b.authorId), sigPayload, b.signature);
        if (!ok) throw new SecurityException("Invalid signature");

        //сравниваем prevHash и lastHash
        String expectedPrev = lastHash.getOrDefault(b.paintingId, "GENESIS");
        if (!expectedPrev.equals(b.prevHash)) {
            throw new SecurityException("Prev hash mismatch — possible tampering or concurrent edit");
        }

        //добавление блока после всех проверок
        chain.add(b);
        lastHash.put(b.paintingId, b.contentHash);
        return true;
    }

    //проверка всей цепочки
    public synchronized boolean verifyWholeChain() {
        Map<String,String> computedLast = new HashMap<>();
        for (Block b : chain) {
            String prev = computedLast.getOrDefault(b.paintingId, "GENESIS");
            if (!prev.equals(b.prevHash)) return false;
            computedLast.put(b.paintingId, b.contentHash);
        }
        return true;
    }

    public String getLastHash(String paintingId) {
        return lastHash.getOrDefault(paintingId, "GENESIS");
    }
}
