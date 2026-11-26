package com.intellihire;

import com.intellihire.util.DatabaseConnectionManager;
import com.intellihire.view.LoginView;
import com.intellihire.view.common.UITheme;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;

import java.util.Optional;

/**
 * IntelliHire Platform JavaFX Desktop Application Entrypoint.
 * Validates MySQL JDBC connectivity, loads modern enterprise CSS theme,
 * and launches the LoginView stage.
 */
public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        // 1. Validate Database Connectivity
        boolean dbOk = DatabaseConnectionManager.testConnection();
        if (!dbOk) {
            System.err.println("[Main] Warning: Could not connect to MySQL database.");

            Alert alert = new Alert(
                Alert.AlertType.CONFIRMATION,
                "Could not establish a connection to MySQL database 'intellihire_db'.\n\n" +
                "Please ensure MySQL is running (e.g. run ./scripts/start_db.sh or brew services start mysql)\n" +
                "and database/schema.sql has been initialized.\n\n" +
                "Would you like to proceed anyway in offline preview mode?",
                ButtonType.YES, ButtonType.NO
            );
            alert.setTitle("Database Connection Notice");
            alert.setHeaderText("Database Offline Notice");

            Optional<ButtonType> res = alert.showAndWait();
            if (res.isEmpty() || res.get() != ButtonType.YES) {
                Platform.exit();
                System.exit(0);
                return;
            }
        }

        // 2. Launch Login View
        LoginView loginView = new LoginView(primaryStage);
        Scene scene = new Scene(loginView, 500, 620);
        UITheme.applyTheme(scene);

        primaryStage.setTitle("IntelliHire — Sign In");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(460);
        primaryStage.setMinHeight(560);
        primaryStage.centerOnScreen();
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
