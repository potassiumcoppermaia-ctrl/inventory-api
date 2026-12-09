package com.inventory.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.concurrent.atomic.AtomicInteger;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;

class DatabaseStartupRetryerTest {

    @Test
    void retriesTransientFailuresThenSucceeds() throws Exception {
        DataSource dataSource = mock(DataSource.class);
        Connection connection = mock(Connection.class);
        AtomicInteger sleeps = new AtomicInteger();

        when(dataSource.getConnection())
                .thenThrow(new SQLException(
                        "Connection refused", "08001", new java.net.ConnectException("Connection refused")))
                .thenThrow(new SQLException(
                        "Connection refused", "08001", new java.net.ConnectException("Connection refused")))
                .thenReturn(connection);
        when(connection.isValid(3)).thenReturn(true);

        DatabaseRetryProperties properties = new DatabaseRetryProperties();
        properties.setMaxAttempts(5);
        properties.setDelayMs(10L);

        DatabaseStartupRetryer.awaitConnection(dataSource, properties, delay -> sleeps.incrementAndGet());

        verify(dataSource, times(3)).getConnection();
        assertThat(sleeps.get()).isEqualTo(2);
    }

    @Test
    void doesNotRetryPermanentAuthenticationFailures() throws Exception {
        DataSource dataSource = mock(DataSource.class);
        when(dataSource.getConnection())
                .thenThrow(new SQLException(
                        "FATAL: password authentication failed for user \"inventory\"", "28P01"));

        DatabaseRetryProperties properties = new DatabaseRetryProperties();
        properties.setMaxAttempts(5);
        properties.setDelayMs(1L);

        assertThatThrownBy(
                        () -> DatabaseStartupRetryer.awaitConnection(dataSource, properties, delay -> {}))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Permanent database connection failure");

        verify(dataSource, times(1)).getConnection();
    }

    @Test
    void failsAfterExhaustingTransientAttempts() throws Exception {
        DataSource dataSource = mock(DataSource.class);
        when(dataSource.getConnection())
                .thenThrow(new SQLException(
                        "Connection refused", "08001", new java.net.ConnectException("Connection refused")));

        DatabaseRetryProperties properties = new DatabaseRetryProperties();
        properties.setMaxAttempts(3);
        properties.setDelayMs(1L);

        assertThatThrownBy(
                        () -> DatabaseStartupRetryer.awaitConnection(dataSource, properties, delay -> {}))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("after 3 attempts");

        verify(dataSource, times(3)).getConnection();
    }
}
