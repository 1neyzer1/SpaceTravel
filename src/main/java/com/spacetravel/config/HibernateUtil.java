package com.spacetravel.config;

import com.spacetravel.entity.Client;
import com.spacetravel.entity.Planet;
import com.spacetravel.entity.Ticket;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

/** Програмна конфігурація Hibernate — без hibernate.cfg.xml. */
public final class HibernateUtil {

    private HibernateUtil() {
    }

    /** URL приймається параметром, щоб тести могли підняти власну окрему БД. */
    public static SessionFactory buildSessionFactory(String jdbcUrl) {
        Configuration configuration = new Configuration()
                .addAnnotatedClass(Client.class)
                .addAnnotatedClass(Planet.class)
                .addAnnotatedClass(Ticket.class);
        configuration.setProperty("hibernate.connection.driver_class", "org.h2.Driver");
        configuration.setProperty("hibernate.connection.url", jdbcUrl);
        configuration.setProperty("hibernate.connection.username", Database.USER);
        configuration.setProperty("hibernate.connection.password", Database.PASSWORD);
        configuration.setProperty("hibernate.dialect", "org.hibernate.dialect.H2Dialect");
        // Схему створює виключно Flyway — Hibernate лише мапить сутності
        configuration.setProperty("hibernate.hbm2ddl.auto", "none");
        // Усі TIMESTAMP читаються та пишуться в UTC
        configuration.setProperty("hibernate.jdbc.time_zone", "UTC");
        configuration.setProperty("hibernate.show_sql", "false");
        return configuration.buildSessionFactory();
    }
}
