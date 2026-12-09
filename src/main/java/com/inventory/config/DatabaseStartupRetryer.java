package com.inventory.config;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Objects;
import java.util.function.LongConsumer;
import javax.sql.DataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Bounded startup retries for an initial JDBC connection.
 * Not wired into application startup yet — prepared for the live demo.
 */
public final class DatabaseStartupRetryer {

    private static final Logger log = LoggerFactory.getLogger(DatabaseStartupRetryer.class);

    private DatabaseStartupRetryer() {
    }

    public static void awaitConnection(DataSource dataSource, DatabaseRetryProperties properties) {
        awaitConnection(dataSource, properties, DatabaseStartupRetryer::sleepQuietly);
    }

    static void awaitConnection(
            DataSource dataSource, DatabaseRetryProperties properties, LongConsumer sleeper) {
        Objects.requireNonNull(dataSource, "dataSource");
        Objects.requireNonNull(properties, "properties");
        Objects.requireNonNull(sleeper, "sleeper");

        int maxAttempts = Math.max(1, properties.getMaxAttempts());
        long delayMs = Math.max(0L, properties.getDelayMs());

        SQLException lastFailure = null;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try (Connection connection = dataSource.getConnection()) {
                if (!connection.isValid(3)) {
                    throw new SQLException("Database connection validation failed");
                }
                log.info("Database connection established on attempt {}/{}", attempt, maxAttempts);
                return;
            } catch (SQLException ex) {
                lastFailure = ex;
                if (!TransientDatabaseExceptionClassifier.isTransient(ex)) {
                    log.error(
                            "Permanent database connection failure on attempt {}/{}: {}",
                            attempt,
                            maxAttempts,
                            ex.getMessage());
                    throw new IllegalStateException(
                            "Permanent database connection failure; not retrying", ex);
                }

                log.warn(
                        "Transient database connection failure on attempt {}/{}: {}",
                        attempt,
                        maxAttempts,
                        ex.getMessage());

                if (attempt == maxAttempts) {
                    break;
                }
                sleeper.accept(delayMs);
            }
        }

        throw new IllegalStateException(
                "Unable to connect to the database after " + maxAttempts + " attempts", lastFailure);
    }

    private static void sleepQuietly(long delayMs) {
        if (delayMs <= 0L) {
            return;
        }
        try {
            Thread.sleep(delayMs);
        } catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(
                    "Interrupted while waiting to retry database connection", interruptedException);
        }
    }
}
