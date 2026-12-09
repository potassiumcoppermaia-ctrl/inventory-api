package com.inventory.config;

import java.net.ConnectException;
import java.net.NoRouteToHostException;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.sql.SQLException;
import java.sql.SQLTransientConnectionException;
import java.util.Locale;

/**
 * Classifies database failures as transient (safe to retry) or permanent (fail fast).
 * Not wired into application startup yet — prepared for the live demo.
 */
public final class TransientDatabaseExceptionClassifier {

    private TransientDatabaseExceptionClassifier() {
    }

    public static boolean isTransient(Throwable throwable) {
        Throwable current = throwable;
        while (current != null) {
            if (isPermanentAuthFailure(current)) {
                return false;
            }
            if (isKnownTransient(current)) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }

    private static boolean isPermanentAuthFailure(Throwable throwable) {
        if (throwable instanceof SQLException sqlException) {
            String sqlState = sqlException.getSQLState();
            // Class 28: Invalid Authorization Specification
            if (sqlState != null && sqlState.startsWith("28")) {
                return true;
            }
        }

        String message = messageOf(throwable);
        return message.contains("password authentication failed")
                || message.contains("authentication failed for user");
    }

    private static boolean isKnownTransient(Throwable throwable) {
        if (throwable instanceof SQLTransientConnectionException
                || throwable instanceof ConnectException
                || throwable instanceof UnknownHostException
                || throwable instanceof SocketTimeoutException
                || throwable instanceof NoRouteToHostException
                || throwable instanceof SocketException) {
            return true;
        }

        if (throwable instanceof SQLException sqlException) {
            String sqlState = sqlException.getSQLState();
            if (sqlState != null) {
                // Class 08: Connection Exception; 57P03: cannot_connect_now (starting up)
                if (sqlState.startsWith("08") || "57P03".equals(sqlState) || "57P01".equals(sqlState)) {
                    return true;
                }
            }

            String message = messageOf(throwable);
            return message.contains("connection refused")
                    || message.contains("the database system is starting up")
                    || message.contains("the database system is not yet accepting connections")
                    || message.contains("connection reset")
                    || message.contains("i/o error")
                    || message.contains("broken pipe")
                    || message.contains("temporarily unavailable");
        }

        return false;
    }

    private static String messageOf(Throwable throwable) {
        String message = throwable.getMessage();
        return message == null ? "" : message.toLowerCase(Locale.ROOT);
    }
}
