package com.intellihire.view.common;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Modern KPI StatCard for JavaFX dashboards.
 * Displays metric title, prominent numerical value, and explanatory subtext.
 */
public class StatCard extends VBox {

    private final Label lblTitle;
    private final Label lblValue;
    private final Label lblSubtitle;

    public StatCard(String title, String initialValue, String subtitle, String accentColorHex) {
        super(6);
        getStyleClass().add("stat-card");
        setPadding(new Insets(16));
        VBox.setVgrow(this, Priority.ALWAYS);

        // Optional left accent border indicator
        if (accentColorHex != null && !accentColorHex.isEmpty()) {
            setStyle("-fx-border-color: #E2E8F0 #E2E8F0 #E2E8F0 " + accentColorHex + "; -fx-border-width: 1 1 1 4;");
        }

        lblTitle = new Label(title.toUpperCase());
        lblTitle.getStyleClass().add("stat-title");

        lblValue = new Label(initialValue);
        lblValue.getStyleClass().add("stat-value");

        lblSubtitle = new Label(subtitle);
        lblSubtitle.getStyleClass().add("stat-subtitle");

        getChildren().addAll(lblTitle, lblValue, lblSubtitle);
    }

    public void setValue(String value) {
        lblValue.setText(value);
    }

    public void setValue(int count) {
        lblValue.setText(String.valueOf(count));
    }
}
