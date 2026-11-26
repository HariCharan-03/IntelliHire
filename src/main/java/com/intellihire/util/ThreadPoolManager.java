package com.intellihire.util;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Manages a bounded ExecutorService thread pool for background tasks such as
 * resume text extraction, skill matching, report export, and notifications.
 * Ensures daemon threads and clean shutdown on JVM exit.
 */
public class ThreadPoolManager {
    private static final int POOL_SIZE = 4;
    private static final ExecutorService executorService = Executors.newFixedThreadPool(POOL_SIZE, new ThreadFactory() {
        private final AtomicInteger threadNumber = new AtomicInteger(1);
        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "IntelliHire-Worker-" + threadNumber.getAndIncrement());
            t.setDaemon(true);
            return t;
        }
    });

    static {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            shutdown();
        }, "IntelliHire-ShutdownHook"));
    }

    public static ExecutorService getExecutor() {
        return executorService;
    }

    public static void execute(Runnable task) {
        executorService.execute(task);
    }

    public static void shutdown() {
        if (!executorService.isShutdown()) {
            System.out.println("[ThreadPoolManager] Initiating graceful thread pool shutdown...");
            executorService.shutdown();
            try {
                if (!executorService.awaitTermination(3, TimeUnit.SECONDS)) {
                    executorService.shutdownNow();
                }
            } catch (InterruptedException e) {
                executorService.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }
}
