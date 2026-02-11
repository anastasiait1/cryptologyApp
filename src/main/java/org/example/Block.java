package org.example;

public class Block {
    public String paintingId;
    public String prevHash;     // предыдущий хеш в цепочке (для этой картины или глобальный)
    public String contentHash;  // хеш контента после изменения
    public String authorId;     // кто изменил (user id)
    public String signature;    // подпись автора над (paintingId + contentHash + prevHash + timestamp)
    public long timestamp;

    public Block() {}

    public String computeBlockDigest() { //создание хэша блока
        return HashUtil.sha256(paintingId + "|" + prevHash + "|" + contentHash + "|" + authorId + "|" + timestamp);
    }
}
