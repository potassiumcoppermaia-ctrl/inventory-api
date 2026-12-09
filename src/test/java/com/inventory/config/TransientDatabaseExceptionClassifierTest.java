package com.inventory.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.ConnectException;
import java.sql.SQLException;
import org.junit.jupiter.api.Test;

class TransientDatabaseExceptionClassifierTest {

    @Test
    void connectionRefusedIsTransient() {
        SQLException exception = new SQLException(
                "Connection to postgres:5432 refused.",
                "08001",
                new ConnectException("Connection refused"));

        assertThat(TransientDatabaseExceptionClassifier.isTransient(exception)).isTrue();
    }

    @Test
    void databaseStartingUpIsTransient() {
        SQLException exception =
                new SQLException("FATAL: the database system is starting up", "57P03");

        assertThat(TransientDatabaseExceptionClassifier.isTransient(exception)).isTrue();
    }

    @Test
    void invalidPasswordIsPermanent() {
        SQLException exception = new SQLException(
                "FATAL: password authentication failed for user \"inventory\"", "28P01");

        assertThat(TransientDatabaseExceptionClassifier.isTransient(exception)).isFalse();
    }

    @Test
    void invalidAuthorizationSqlStateIsPermanent() {
        SQLException exception = new SQLException("FATAL: authentication failed", "28000");

        assertThat(TransientDatabaseExceptionClassifier.isTransient(exception)).isFalse();
    }
}
