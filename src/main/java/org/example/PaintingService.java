package org.example;

import java.time.Instant;
import java.util.Map;

public class PaintingService {
    private final Ledger ledger;
    private final Map<String, Painting> paintings; // in-memory store or backed by file/db

    public PaintingService(Ledger ledger, Map<String, Painting> paintings) {
        this.ledger = ledger;
        this.paintings = paintings;
    }

    // вызывается когда легитимный пользователь редактирует картину
    public void updatePainting(User user, String paintingId, java.util.function.Consumer<Painting> updater) throws Exception {
        if (!("EDITOR".equals(user.role) || "ADMIN".equals(user.role))) {
            throw new SecurityException("User not authorized to edit");
        }
        Painting p = paintings.get(paintingId);
        if (p == null) throw new IllegalArgumentException("No painting");

        // создаём копию, применяем изменения
        Painting newP = new Painting();
        updater.accept(p);

        String newContentHash = p.computeContentHash();
        String prevHash = ledger.getLastHash(paintingId);

        Block b = new Block();
        b.paintingId = paintingId;
        b.prevHash = prevHash;
        b.contentHash = newContentHash;
        b.authorId = user.id;
        b.timestamp = Instant.now().toEpochMilli();

        // подпись
        String payload = b.paintingId + "|" + b.prevHash + "|" + b.contentHash + "|" + b.timestamp;
        b.signature = HashUtil.sign(user.getPrivateKey(), payload);

        // пытаемся записать в ledger -если кто-то подправил данные не через ledger,то prevHash не совпадёт и запись будет отклонена
        ledger.appendBlock(b);
        // если appendBlock прошёл - изменения приняты (в нашем упрощении они уже в paintings)
    }
}
