package org.com.probes;

import org.springframework.stereotype.Service;

@Service
public class DatabaseConnectionMock {

    private final long appStartTime;
    private final long startupDelayMs = 30_000;

    private int usageCount = 0;
    private final int freezeAfter = 25; 
    private boolean frozen = false;

    public DatabaseConnectionMock() {
        this.appStartTime = System.currentTimeMillis();
    }

    public boolean isStarted() {
        return System.currentTimeMillis() - appStartTime >= startupDelayMs;
    }

    public boolean isReady() {
        return isStarted() && !frozen;
    }

    public boolean isAlive() {
        return !frozen;
    }

    public synchronized String query() throws InterruptedException {
        usageCount++;

        if (!isStarted()) {
            Thread.sleep(3_000); 
            return "Database is still starting...";
        }

        if (frozen) {
            while (true) {
                Thread.sleep(1000);
            }
        }

        if (usageCount >= freezeAfter) {
            frozen = true;
            Thread.sleep(3000);
            while (true) {
                Thread.sleep(1000);
            }
        }

        if (usageCount % 10 == 0) {
            Thread.sleep(60_000);
            return "Slow database response after 60 seconds";
        }

        Thread.sleep(500);
        return "Query successful, usage count = " + usageCount;
    }

    public synchronized int getUsageCount() {
        return usageCount;
    }

    public synchronized boolean isFrozen() {
        return frozen;
    }
}