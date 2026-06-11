package com.spacetravel.support;

import com.spacetravel.config.Database;
import com.spacetravel.config.HibernateUtil;
import org.hibernate.SessionFactory;

/** Піднімає окрему in-memory БД для тест-класу: міграції Flyway + SessionFactory. */
public final class TestDatabase {

    static {
        // jboss-logging сам не знаходить SLF4J 2.x — вказуємо провайдер до завантаження Hibernate
        System.setProperty("org.jboss.logging.provider", "slf4j");
    }

    private TestDatabase() {
    }

    /**
     * Унікальна назва БД на кожен тест-клас, щоб класи не ділили дані:
     * усі тести працюють в одній JVM, а DB_CLOSE_DELAY=-1 тримає БД живою до її завершення.
     */
    public static SessionFactory startFor(String dbName) {
        String url = "jdbc:h2:mem:" + dbName + ";DB_CLOSE_DELAY=-1";
        Database.migrate(url);
        return HibernateUtil.buildSessionFactory(url);
    }
}
