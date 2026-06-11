package com.spacetravel;

import com.spacetravel.config.Database;
import com.spacetravel.config.HibernateUtil;
import com.spacetravel.entity.Client;
import com.spacetravel.entity.Planet;
import com.spacetravel.entity.Ticket;
import com.spacetravel.exception.InvalidEntityException;
import com.spacetravel.exception.RecordNotFoundException;
import com.spacetravel.service.ClientCrudService;
import com.spacetravel.service.PlanetCrudService;
import com.spacetravel.service.TicketCrudService;
import org.hibernate.SessionFactory;

/** Демонстрація CRUD-операцій по кожній сутності та валідації квитків. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        // jboss-logging сам не знаходить SLF4J 2.x — вказуємо провайдер до завантаження Hibernate,
        // щоб працювали рівні з simplelogger.properties (org.hibernate=warn)
        System.setProperty("org.jboss.logging.provider", "slf4j");
        // Спершу Flyway створює та наповнює схему, лише потім піднімаємо Hibernate
        Database.migrate(Database.DEFAULT_URL);
        try (SessionFactory sessionFactory = HibernateUtil.buildSessionFactory(Database.DEFAULT_URL)) {
            ClientCrudService clients = new ClientCrudService(sessionFactory);
            PlanetCrudService planets = new PlanetCrudService(sessionFactory);
            TicketCrudService tickets = new TicketCrudService(sessionFactory);

            demoClients(clients);
            demoPlanets(planets);
            demoTickets(tickets);
            runTicketValidationChecks(tickets, clients, planets);
        }
    }

    private static void demoClients(ClientCrudService clients) {
        System.out.println("=== CRUD: Client ===");
        Client created = clients.create(new Client("Demo Client"));
        System.out.println("create:   " + created);
        System.out.println("findById: " + clients.findById(created.getId()).orElseThrow());
        created.setName("Renamed Client");
        System.out.println("update:   " + clients.update(created));
        System.out.println("findAll:  " + clients.findAll().size() + " клієнтів");
        System.out.println("delete:   " + clients.deleteById(created.getId()));
    }

    private static void demoPlanets(PlanetCrudService planets) {
        System.out.println("=== CRUD: Planet ===");
        Planet created = planets.create(new Planet("PLUTO", "Pluto"));
        System.out.println("create:   " + created);
        System.out.println("findById: " + planets.findById("PLUTO").orElseThrow());
        created.setName("Pluto Dwarf");
        System.out.println("update:   " + planets.update(created));
        System.out.println("findAll:  " + planets.findAll().size() + " планет");
        System.out.println("delete:   " + planets.deleteById("PLUTO"));
    }

    private static void demoTickets(TicketCrudService tickets) {
        System.out.println("=== CRUD: Ticket ===");
        Ticket created = tickets.createByIds(1L, "EAR", "MARS");
        System.out.println("create:   " + created);
        System.out.println("findById: " + tickets.findById(created.getId()).orElseThrow());
        System.out.println("findAll:  " + tickets.findAll().size() + " квитків");
        System.out.println("delete:   " + tickets.deleteById(created.getId()));
    }

    private static void runTicketValidationChecks(TicketCrudService tickets,
                                                  ClientCrudService clients,
                                                  PlanetCrudService planets) {
        System.out.println("=== Валідація квитків ===");
        Client client = clients.findById(1L).orElseThrow();
        Planet earth = planets.findById("EAR").orElseThrow();
        Planet mars = planets.findById("MARS").orElseThrow();

        check("null клієнт -> InvalidEntityException",
                () -> tickets.create(null, earth, mars), InvalidEntityException.class);
        check("неіснуючий клієнт id=999999 -> RecordNotFoundException",
                () -> tickets.createByIds(999_999L, "EAR", "MARS"), RecordNotFoundException.class);
        check("null планета -> InvalidEntityException",
                () -> tickets.create(client, null, mars), InvalidEntityException.class);
        check("неіснуюча планета id=\"NOPE\" -> RecordNotFoundException",
                () -> tickets.createByIds(client.getId(), "NOPE", "MARS"), RecordNotFoundException.class);
    }

    /** Друкує [OK], якщо дія кинула очікуваний виняток, інакше [FAIL]. */
    private static void check(String description, Runnable action,
                              Class<? extends RuntimeException> expectedType) {
        try {
            action.run();
            System.out.println("[FAIL] " + description + " — виняток не кинуто");
        } catch (RuntimeException e) {
            if (expectedType.isInstance(e)) {
                System.out.println("[OK] " + description);
            } else {
                System.out.println("[FAIL] " + description + " — отримано " + e.getClass().getSimpleName());
            }
        }
    }
}
