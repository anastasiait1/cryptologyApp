package org.example;


import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.HashMap;
import java.util.Map;

public class MainApp extends Application {
    private PaintingService service;
    private Map<String, Painting> paintings;
    private Ledger ledger;

    @Override
    public void start(Stage stage) throws Exception {
        initDemo(); //создание пользователей + картины+ блокчейн

        ListView<Painting> listView = new ListView<>();
        listView.setItems(FXCollections.observableArrayList(paintings.values()));
        listView.getSelectionModel().selectFirst();

        listView.setCellFactory(lv -> new ListCell<Painting>() {
            @Override
            protected void updateItem(Painting item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.title + " — " + item.author);
                }
            }
        });


        TextArea details = new TextArea();
        details.setEditable(false);
        details.setPrefRowCount(6);

        listView.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV != null) details.setText(formatDetails(newV));
        });
        details.setText(formatDetails(listView.getSelectionModel().getSelectedItem()));

        Button editBtn = new Button("Edit (signed)");
        editBtn.setOnAction(evt -> {
            Painting p = listView.getSelectionModel().getSelectedItem();
            if (p == null) return;
            TextInputDialog dialog = new TextInputDialog(p.title);
            dialog.setHeaderText("Edit title (authorized user)");
            dialog.setContentText("New title:");
            dialog.showAndWait().ifPresent(newTitle -> {
                try {
                    User currentUser = DemoContext.currentUser;
                    service.updatePainting(currentUser, p.id, painting -> painting.title = newTitle);
                    listView.refresh();
                    details.setText(formatDetails(p));
                    showInfo("Change accepted and signed.");
                } catch (Exception ex) {
                    showError("Change rejected: " + ex.getMessage());
                }
            });
        });

        Button tamperBtn = new Button("Tamper (simulate attacker)");
        tamperBtn.setOnAction(evt -> {
            Painting p = listView.getSelectionModel().getSelectedItem();
            if (p == null) return;
            // attacker directly mutates object bypassing ledger
            p.title = p.title + " (tampered)";
            listView.refresh();
            details.setText(formatDetails(p));
            showInfo("Local object tampered (bypassed ledger). Next legit edit will be rejected.");
        });

        Button tryLegitAfterTamperBtn = new Button("Try legit edit after tamper");
        tryLegitAfterTamperBtn.setOnAction(evt -> {
            Painting p = listView.getSelectionModel().getSelectedItem();
            if (p == null) return;
            try {
                User currentUser = DemoContext.currentUser;
                service.updatePainting(currentUser, p.id, painting -> painting.paints = painting.paints);
                showInfo("Unexpected: change accepted (shouldn't happen).");
            } catch (Exception ex) {
                showError("Tamper detected and rejected: " + ex.getMessage());
            }
        });

        HBox buttons = new HBox(10, editBtn, tamperBtn, tryLegitAfterTamperBtn);
        buttons.setPadding(new Insets(8));

        VBox root = new VBox(10, new Label("Paintings:"), listView, new Label("Details:"), details, buttons);
        root.setPadding(new Insets(12));

        Scene scene = new Scene(root, 700, 520);
        stage.setScene(scene);
        stage.setTitle("Museum Ledger Demo");
        stage.show();
    }

    private void initDemo() throws Exception {
        DemoContext.init();

        paintings = new HashMap<>();
        Map<String, java.security.PublicKey> pubkeys = new HashMap<>();
        for (User u : DemoContext.users.values()) pubkeys.put(u.id, u.getPublicKey());

        ledger = new Ledger(pubkeys);
        service = new PaintingService(ledger, paintings);

        //Список картин для добавления
        String[][] demoPaintings = {
                {"Sunset", "Ivanov", "Linen", "Oil"},
                {"The Sea", "Petrov", "Canvas", "Acrylic"},
                {"Forest Morning", "Sidorov", "Paper", "Watercolor"},
                {"Mountains", "Kuznetsova", "Silk", "Gouache"},
                {"Abstract Dream", "Smirnov", "Cotton", "Oil"}
        };

        //добавляем каждую картину в реестр блокчейн
        boolean isFirst = true;
        for (String[] info : demoPaintings) {
            Painting p = new Painting();
            p.id = java.util.UUID.randomUUID().toString();
            p.title = info[0];
            p.author = info[1];
            p.canvas = info[2];
            p.paints = info[3];
            paintings.put(p.id, p);

            Block b = new Block();
            b.paintingId = p.id;
            b.prevHash = isFirst ? "GENESIS" : ledger.getLastHash(p.id);
            b.contentHash = p.computeContentHash();
            b.authorId = DemoContext.admin.id;
            b.timestamp = System.currentTimeMillis();

            String payload = b.paintingId + "|" + b.prevHash + "|" + b.contentHash + "|" + b.timestamp;
            b.signature = HashUtil.sign(DemoContext.admin.getPrivateKey(), payload);

            ledger.appendBlock(b);
            isFirst = false;
        }
    }

    private String formatDetails(Painting p) {
        StringBuilder sb = new StringBuilder();
        sb.append("ID: ").append(p.id).append("\n");
        sb.append("Title: ").append(p.title).append("\n");
        sb.append("Author: ").append(p.author).append("\n");
        sb.append("Canvas: ").append(p.canvas).append("\n");
        sb.append("ContentHash: ").append(p.computeContentHash()).append("\n");
        sb.append("LedgerLastHash: ").append(ledger.getLastHash(p.id)).append("\n");
        return sb.toString();
    }

    private void showInfo(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        a.showAndWait();
    }

    private void showError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        a.showAndWait();
    }

    public static void main(String[] args) {
        launch();
    }
}
