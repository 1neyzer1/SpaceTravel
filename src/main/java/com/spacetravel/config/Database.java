package com.spacetravel.config;

import org.flywaydb.core.Flyway;

/** Параметри підключення до H2 та програмний запуск міграцій Flyway. */
public final class Database {

    /** DB_CLOSE_DELAY=-1 — БД живе до завершення JVM, тому Flyway і Hibernate бачать одні дані. */
    public static final String DEFAULT_URL = "jdbc:h2:mem:spacetravel;DB_CLOSE_DELAY=-1";
    public static final String USER = "sa";
    public static final String PASSWORD = "";

    private Database() {
    }

    /** Накатує всі міграції з classpath:db/migration на вказану БД. */
    public static void migrate(String jdbcUrl) {
        Flyway.configure()
                .dataSource(jdbcUrl, USER, PASSWORD)
                .locations("classpath:db/migration")
                .load()
                .migrate();
    }
}
