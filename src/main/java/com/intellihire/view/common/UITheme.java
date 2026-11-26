package com.intellihire.view.common;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Window;

import java.util.Optional;

/**
 * Modern Design System and Helper Utilities for JavaFX IntelliHire.
 * Centralizes UI styling classes, dialog popups, and reusable component builders.
 */
public class UITheme {

    // Color Hex Constants matching style.css
    public static final String NAVY_DARK = "#0F172A";
    public static final String NAVY_SIDEBAR = "#1E293B";
    public static final String NAVY_HOVER = "#334155";
    public static final String PRIMARY_BLUE = "#2563EB";
    public static final String ACCENT_TEAL = "#0D9488";
    public static final String BG_LIGHT = "#F8FAFC";
    public static final String BORDER_COLOR = "#E2E8F0";

    public static final String TEXT_PRIMARY = "#0F172A";
    public static final String TEXT_SECONDARY = "#64748B";
    public static final String TEXT_MUTED = "#94A3B8";

    public static final String SUCCESS_GREEN = "#10B981";
    public static final String WARNING_AMBER = "#F59E0B";
    public static final String DANGER_RED = "#EF4444";

    /**
     * Creates a styled card container (VBox) with modern border and drop shadow.
     */
    public static VBox createCard() {
        VBox card = new VBox();
        card.getStyleClass().add("card");
        return card;
    }

    /**
     * Creates a styled card container with specified internal spacing.
     */
    public static VBox createCard(double spacing) {
        VBox card = new VBox(spacing);
        card.getStyleClass().add("card");
        return card;
    }

    /**
     * Creates a primary action button with deep blue accent.
     */
    public static Button createPrimaryButton(String text) {
        Button btn = new Button(text);
        btn.getStyleClass().add("btn-primary");
        return btn;
    }

    /**
     * Creates a secondary action button with subtle outline.
     */
    public static Button createSecondaryButton(String text) {
        Button btn = new Button(text);
        btn.getStyleClass().add("btn-secondary");
        return btn;
    }

    /**
     * Creates a teal action button.
     */
    public static Button createTealButton(String text) {
        Button btn = new Button(text);
        btn.getStyleClass().add("btn-teal");
        return btn;
    }

    /**
     * Creates a danger/destructive action button.
     */
    public static Button createDangerButton(String text) {
        Button btn = new Button(text);
        btn.getStyleClass().add("btn-danger");
        return btn;
    }

    /**
     * Creates a status pill / badge Label with specific styling class.
     */
    public static Label createBadge(String text, String badgeClass) {
        Label lbl = new Label(text);
        lbl.getStyleClass().addAll("badge", badgeClass);
        return lbl;
    }

    /**
     * Formats an ApplicationStatus to a corresponding CSS badge class.
     */
    public static Label createStatusBadge(String status) {
        String badgeClass = "badge-submitted";
        if (status == null) status = "SUBMITTED";

        switch (status.toUpperCase()) {
            case "SUBMITTED":
                badgeClass = "badge-submitted";
                break;
            case "UNDER_REVIEW":
                badgeClass = "badge-review";
                break;
            case "SHORTLISTED":
                badgeClass = "badge-shortlisted";
                break;
            case "INTERVIEW_SCHEDULED":
                badgeClass = "badge-interview";
                break;
            case "SELECTED":
                badgeClass = "badge-selected";
                break;
            case "REJECTED":
                badgeClass = "badge-rejected";
                break;
            case "ACTIVE":
                badgeClass = "badge-active";
                break;
            case "CLOSED":
            case "INACTIVE":
                badgeClass = "badge-closed";
                break;
        }

        return createBadge(status.replace("_", " "), badgeClass);
    }

    /**
     * Shows an Information message dialog.
     */
    public static void showInfoAlert(Window owner, String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.initOwner(owner);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Shows an Error message dialog.
     */
    public static void showErrorAlert(Window owner, String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.initOwner(owner);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message != null ? message : "An unexpected error occurred.");
        alert.showAndWait();
    }

    /**
     * Shows a Confirmation dialog and returns true if user confirmed OK/YES.
     */
    public static boolean showConfirmDialog(Window owner, String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.initOwner(owner);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    private static boolean darkMode = false;

    public static boolean isDarkMode() {
        return darkMode;
    }

    public static void setDarkMode(boolean dark) {
        darkMode = dark;
    }

    public static void toggleTheme(javafx.scene.Scene scene) {
        darkMode = !darkMode;
        applyCurrentTheme(scene);
    }

    public static void applyCurrentTheme(javafx.scene.Scene scene) {
        if (scene != null && scene.getRoot() != null) {
            if (darkMode) {
                if (!scene.getRoot().getStyleClass().contains("dark-theme")) {
                    scene.getRoot().getStyleClass().add("dark-theme");
                }
            } else {
                scene.getRoot().getStyleClass().remove("dark-theme");
            }
        }
    }

    /**
     * Helper to load stylesheet into a scene.
     */
    public static void applyTheme(javafx.scene.Scene scene) {
        try {
            String cssPath = UITheme.class.getResource("/css/style.css") != null ?
                    UITheme.class.getResource("/css/style.css").toExternalForm() : null;
            if (cssPath != null && !scene.getStylesheets().contains(cssPath)) {
                scene.getStylesheets().add(cssPath);
            }
            applyCurrentTheme(scene);
        } catch (Exception e) {
            System.err.println("[UITheme] Warning: Could not load /css/style.css: " + e.getMessage());
        }
    }
}
