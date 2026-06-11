package com.spacetravel.service;

import com.spacetravel.entity.Client;
import com.spacetravel.entity.Planet;
import com.spacetravel.entity.Ticket;
import com.spacetravel.exception.InvalidEntityException;
import com.spacetravel.exception.RecordNotFoundException;
import com.spacetravel.support.TestDatabase;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class TicketCrudServiceTest {

    private SessionFactory sessionFactory;
    private TicketCrudService tickets;
    private ClientCrudService clients;
    private PlanetCrudService planets;

    @BeforeAll
    void setUp() {
        sessionFactory = TestDatabase.startFor("TicketCrudServiceTest");
        tickets = new TicketCrudService(sessionFactory);
        clients = new ClientCrudService(sessionFactory);
        planets = new PlanetCrudService(sessionFactory);
    }

    @AfterAll
    void tearDown() {
        sessionFactory.close();
    }

    @Test
    void createByIdsShouldPersistTicket() {
        Ticket created = tickets.createByIds(1L, "EAR", "MARS");
        assertNotNull(created.getId());
        assertNotNull(created.getCreatedAt());
        // точну рівність Instant не перевіряємо: H2 TIMESTAMP — мікросекунди, Instant.now() — нано
        assertFalse(created.getCreatedAt().isAfter(Instant.now()));
        Optional<Ticket> reloaded = tickets.findById(created.getId());
        assertTrue(reloaded.isPresent());
        // toString показує лише id зв'язаних — безпечно для detached LAZY-проксі
        assertTrue(reloaded.get().toString().contains("clientId=1"));
    }

    @Test
    void createWithEntitiesShouldDelegate() {
        Client client = clients.findById(2L).orElseThrow();
        Planet from = planets.findById("VEN").orElseThrow();
        Planet to = planets.findById("JUP").orElseThrow();
        Ticket created = tickets.create(client, from, to);
        assertNotNull(created.getId());
        assertTrue(tickets.findById(created.getId()).isPresent());
    }

    // ---- Чотири обов'язкові сценарії валідації ----

    @Test
    void createWithNullClientShouldThrowInvalidEntity() {
        Planet from = planets.findById("EAR").orElseThrow();
        Planet to = planets.findById("MARS").orElseThrow();
        assertThrows(InvalidEntityException.class, () -> tickets.create(null, from, to));
    }

    @Test
    void createByIdsWithUnknownClientShouldThrowRecordNotFound() {
        assertThrows(RecordNotFoundException.class,
                () -> tickets.createByIds(999_999L, "EAR", "MARS"));
    }

    @Test
    void createWithNullPlanetShouldThrowInvalidEntity() {
        Client client = clients.findById(1L).orElseThrow();
        Planet to = planets.findById("MARS").orElseThrow();
        assertThrows(InvalidEntityException.class, () -> tickets.create(client, null, to));
    }

    @Test
    void createByIdsWithUnknownPlanetShouldThrowRecordNotFound() {
        assertThrows(RecordNotFoundException.class,
                () -> tickets.createByIds(1L, "NOPE", "MARS"));
    }

    // ---- Решта CRUD ----

    @Test
    void findByIdShouldReturnSeededTicketWithUtcCreatedAt() {
        Ticket seeded = tickets.findById(1L).orElseThrow();
        // літерал з V2 має читатися як UTC — перевіряє hibernate.jdbc.time_zone=UTC
        assertEquals(Instant.parse("2026-01-05T08:30:00Z"), seeded.getCreatedAt());
    }

    @Test
    void findAllShouldContainSeedTickets() {
        assertTrue(tickets.findAll().size() >= 10);
    }

    @Test
    void deleteByIdShouldReturnTrueThenFalse() {
        Ticket created = tickets.createByIds(3L, "SAT", "EAR");
        assertTrue(tickets.deleteById(created.getId()));
        assertFalse(tickets.deleteById(created.getId()));
    }
}
