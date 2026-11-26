package com.intellihire.view.common;

import com.intellihire.model.Notification;
import com.intellihire.service.NotificationService;
import com.intellihire.util.DateUtil;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.util.List;

/**
 * Modern JavaFX Modal Dialog displaying user notifications and unread updates.
 */
public class NotificationDialog extends Stage {

    private final NotificationService notificationService = new NotificationService();
    private final int userId;
    private final Runnable onUpdatedCallback;

    public NotificationDialog(Window owner, int userId, Runnable onUpdatedCallback) {
        this.userId = userId;
        this.onUpdatedCallback = onUpdatedCallback;

        initModality(Modality.APPLICATION_MODAL);
        initOwner(owner);
        setTitle("System Notifications — IntelliHire");

        initUI();
    }

    private void initUI() {
        BorderPane root = new BorderPane();
        root.setPrefSize(480, 520);
        root.getStyleClass().add("root");

        // Header
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(16, 20, 16, 20));
        header.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #E2E8F0; -fx-border-width: 0 0 1 0;");

        Label title = new Label("System Notifications");
        title.getStyleClass().add("title-medium");
        HBox.setHgrow(title, Priority.ALWAYS);

        Button btnMarkAll = UITheme.createSecondaryButton("Mark All as Read");
        btnMarkAll.setOnAction(e -> {
            notificationService.markAllAsRead(userId);
            if (onUpdatedCallback != null) onUpdatedCallback.run();
            close();
        });

        header.getChildren().addAll(title, btnMarkAll);
        root.setTop(header);

        // Content List
        VBox listContainer = new VBox(10);
        listContainer.setPadding(new Insets(16));
        listContainer.setStyle("-fx-background-color: #F8FAFC;");

        List<Notification> notifications = notificationService.getUserNotifications(userId);
        if (notifications.isEmpty()) {
            VBox emptyBox = new VBox(8);
            emptyBox.setAlignment(Pos.CENTER);
            emptyBox.setPadding(new Insets(60, 20, 60, 20));
            Label emptyLbl = new Label("No notifications at this time.");
            emptyLbl.getStyleClass().add("subtitle");
            emptyBox.getChildren().add(emptyLbl);
            listContainer.getChildren().add(emptyBox);
        } else {
            for (Notification n : notifications) {
                VBox card = new VBox(6);
                card.setPadding(new Insets(12, 16, 12, 16));
                card.getStyleClass().add("card");
                if (!n.isRead()) {
                    card.setStyle("-fx-background-color: #EFF6FF; -fx-border-color: #BFDBFE;");
                }

                HBox topRow = new HBox(8);
                topRow.setAlignment(Pos.CENTER_LEFT);

                if (!n.isRead()) {
                    Label newBadge = new Label("NEW");
                    newBadge.setStyle("-fx-background-color: #2563EB; -fx-text-fill: #FFFFFF; -fx-font-size: 9px; -fx-font-weight: bold; -fx-padding: 2 6; -fx-background-radius: 4;");
                    topRow.getChildren().add(newBadge);
                }

                Label notifTitle = new Label(n.getTitle());
                notifTitle.getStyleClass().add("title-small");
                HBox.setHgrow(notifTitle, Priority.ALWAYS);

                Label dateLbl = new Label(DateUtil.formatTimestamp(n.getCreatedAt()));
                dateLbl.getStyleClass().add("text-muted");

                topRow.getChildren().addAll(notifTitle, dateLbl);

                Label msgLbl = new Label(n.getMessage());
                msgLbl.setWrapText(true);
                msgLbl.getStyleClass().add("subtitle");

                card.getChildren().addAll(topRow, msgLbl);

                if (!n.isRead()) {
                    HBox readRow = new HBox();
                    readRow.setAlignment(Pos.CENTER_RIGHT);
                    Button btnMarkOne = new Button("Mark Read");
                    btnMarkOne.setStyle("-fx-background-color: transparent; -fx-text-fill: #2563EB; -fx-font-size: 11px; -fx-cursor: hand;");
                    btnMarkOne.setOnAction(ev -> {
                        notificationService.markAsRead(n.getNotificationId());
                        n.setRead(true);
                        card.setStyle("-fx-background-color: #FFFFFF;");
                        btnMarkOne.setVisible(false);
                        if (onUpdatedCallback != null) onUpdatedCallback.run();
                    });
                    readRow.getChildren().add(btnMarkOne);
                    card.getChildren().add(readRow);
                }

                listContainer.getChildren().add(card);
            }
        }

        ScrollPane scroll = new ScrollPane(listContainer);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        root.setCenter(scroll);

        // Footer
        HBox footer = new HBox();
        footer.setAlignment(Pos.CENTER_RIGHT);
        footer.setPadding(new Insets(12, 20, 12, 20));
        footer.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #E2E8F0; -fx-border-width: 1 0 0 0;");

        Button btnClose = UITheme.createSecondaryButton("Close");
        btnClose.setOnAction(e -> close());
        footer.getChildren().add(btnClose);
        root.setBottom(footer);

        Scene scene = new Scene(root);
        UITheme.applyTheme(scene);
        setScene(scene);
    }
}
