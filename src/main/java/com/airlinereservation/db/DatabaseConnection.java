package com.airlinereservation.db;

import com.airlinereservation.exception.DatabaseException;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

public final class DatabaseConnection {
    private static final String CONFIG_FILE = "db.properties";
    private static HikariDataSource dataSource;
    private static Properties properties;

    private DatabaseConnection() {
    }

    public static void initialize() {
        properties = loadProperties();
        HikariConfig config = new HikariConfig();
        config.setPoolName("AirlineReservationPool");
        config.setDriverClassName(properties.getProperty("jdbc.driver"));
        config.setJdbcUrl(properties.getProperty("jdbc.url"));
        config.setUsername(properties.getProperty("jdbc.username"));
        config.setPassword(properties.getProperty("jdbc.password"));
        config.setMaximumPoolSize(getIntProperty("pool.maxSize", 10));
        config.setMinimumIdle(getIntProperty("pool.minIdle", 2));
        config.setConnectionTimeout(getLongProperty("pool.connectionTimeoutMs", 30000));
        config.setIdleTimeout(getLongProperty("pool.idleTimeoutMs", 600000));
        config.setMaxLifetime(getLongProperty("pool.maxLifetimeMs", 1800000));
        config.addDataSourceProperty("cachePrepStmts", "true");
        config.addDataSourceProperty("prepStmtCacheSize", "250");
        config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
        dataSource = new HikariDataSource(config);
    }

    public static Connection getConnection() {
        if (dataSource == null) {
            initialize();
        }
        try {
            return dataSource.getConnection();
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to get connection from pool. Check MySQL server.", ex);
        }
    }

    public static String getProperty(String key, String defaultValue) {
        if (properties == null) {
            initialize();
        }
        return properties.getProperty(key, defaultValue);
    }

    public static void shutdown() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
        }
    }

    private static int getIntProperty(String key, int defaultValue) {
        String value = properties.getProperty(key);
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException ex) {
            return defaultValue;
        }
    }

    private static long getLongProperty(String key, long defaultValue) {
        String value = properties.getProperty(key);
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }
        try {
            return Long.parseLong(value.trim());
        } catch (NumberFormatException ex) {
            return defaultValue;
        }
    }

    private static Properties loadProperties() {
        Properties props = new Properties();
        Path externalConfig = Paths.get(CONFIG_FILE);

        try {
            if (Files.exists(externalConfig)) {
                try (InputStream input = Files.newInputStream(externalConfig)) {
                    props.load(input);
                    return props;
                }
            }

            try (InputStream input = DatabaseConnection.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
                if (input != null) {
                    props.load(input);
                    return props;
                }
            }

            throw new DatabaseException(
                    "db.properties not found. Copy db.properties.example to db.properties and set MySQL credentials."
            );
        } catch (IOException ex) {
            throw new DatabaseException("Unable to read db.properties", ex);
        }
    }
}
