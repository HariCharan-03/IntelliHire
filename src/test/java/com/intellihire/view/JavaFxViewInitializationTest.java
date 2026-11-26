package com.intellihire.view;

import com.intellihire.model.RecruiterProfile;
import com.intellihire.model.StudentProfile;
import com.intellihire.model.User;
import com.intellihire.model.UserRole;
import com.intellihire.view.common.StatCard;
import com.intellihire.view.common.UITheme;
import javafx.application.Platform;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Validates JavaFX UI component creation and CSS theme resource resolution.
 */
public class JavaFxViewInitializationTest {

    private static final AtomicBoolean jfxStarted = new AtomicBoolean(false);

    @BeforeAll
    public static void initJavaFX() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        try {
            Platform.startup(() -> {
                jfxStarted.set(true);
                latch.countDown();
            });
        } catch (IllegalStateException e) {
            // Already initialized
            jfxStarted.set(true);
            latch.countDown();
        }
        latch.await(3, TimeUnit.SECONDS);
    }

    @Test
    @DisplayName("Verify JavaFX CSS theme exists on classpath")
    public void testCssThemeResourceAvailable() {
        assertNotNull(getClass().getResource("/css/style.css"), "JavaFX style.css must be available on classpath");
    }

    @Test
    @DisplayName("Verify StatCard instantiation on JavaFX thread")
    public void testStatCardInstantiation() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicBoolean success = new AtomicBoolean(false);

        Platform.runLater(() -> {
            try {
                StatCard card = new StatCard("TEST METRIC", "42", "Testing subtext", UITheme.PRIMARY_BLUE);
                assertNotNull(card);
                card.setValue(100);
                success.set(true);
            } finally {
                latch.countDown();
            }
        });

        assertTrue(latch.await(3, TimeUnit.SECONDS), "StatCard creation should finish within timeout");
        assertTrue(success.get(), "StatCard should instantiate without error");
    }
}
