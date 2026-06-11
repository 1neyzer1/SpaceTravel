package com.spacetravel.service;

import com.spacetravel.entity.Planet;
import com.spacetravel.exception.InvalidEntityException;
import com.spacetravel.support.TestDatabase;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class PlanetCrudServiceTest {

    private SessionFactory sessionFactory;
    private PlanetCrudService service;

    @BeforeAll
    void setUp() {
        sessionFactory = TestDatabase.startFor("PlanetCrudServiceTest");
        service = new PlanetCrudService(sessionFactory);
    }

    @AfterAll
    void tearDown() {
        sessionFactory.close();
    }

    @Test
    void createShouldPersistValidPlanet() {
        service.create(new Planet("PLUTO", "Pluto"));
        assertEquals("Pluto", service.findById("PLUTO").orElseThrow().getName());
    }

    @Test
    void createNullShouldThrowInvalidEntity() {
        assertThrows(InvalidEntityException.class, () -> service.create(null));
    }

    @Test
    void createWithNullIdShouldThrowInvalidEntity() {
        assertThrows(InvalidEntityException.class,
                () -> service.create(new Planet(null, "Nowhere")));
    }

    @Test
    void createWithLowercaseIdShouldThrowInvalidEntity() {
        assertThrows(InvalidEntityException.class,
                () -> service.create(new Planet("pluto", "Pluto")));
    }

    @Test
    void createWithInvalidCharactersShouldThrowInvalidEntity() {
        assertThrows(InvalidEntityException.class,
                () -> service.create(new Planet("PL-9", "Plan Nine")));
    }

    @Test
    void findByIdShouldReturnSeededPlanet() {
        // V2 гарантує планети EAR, MARS, VEN, JUP, SAT
        assertEquals("Mars", service.findById("MARS").orElseThrow().getName());
    }

    @Test
    void findByIdMissingShouldReturnEmpty() {
        assertTrue(service.findById("NOPE").isEmpty());
    }

    @Test
    void findAllShouldContainSeedPlanets() {
        assertTrue(service.findAll().size() >= 5);
    }

    @Test
    void updateShouldChangeName() {
        Planet created = service.create(new Planet("NEPT", "Neptun"));
        created.setName("Neptune");
        service.update(created);
        assertEquals("Neptune", service.findById("NEPT").orElseThrow().getName());
    }

    @Test
    void deleteByIdShouldReturnTrueThenFalse() {
        service.create(new Planet("CERES", "Ceres"));
        assertTrue(service.deleteById("CERES"));
        assertFalse(service.deleteById("CERES"));
    }
}
