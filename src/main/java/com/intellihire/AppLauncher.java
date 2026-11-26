package com.intellihire;

import javafx.application.Application;

/**
 * Standard JavaFX Fat JAR Bootstrap Launcher.
 * Decouples the initial main method from extending Application to ensure
 * clean runtime initialization when executed via `java -jar`.
 */
public class AppLauncher {
    public static void main(String[] args) {
        Application.launch(Main.class, args);
    }
}
