package com.spacetravel.service;

import com.spacetravel.entity.Client;
import com.spacetravel.exception.InvalidEntityException;
import com.spacetravel.support.TestDatabase;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ClientCrudServiceTest {

    private SessionFactory sessionFactory;
    private ClientCrudService service;

    @BeforeAll
    void setUp() {
        sessionFactory = TestDatabase.startFor("ClientCrudServiceTest");
        service = new ClientCrudService(sessionFactory);
    }

    @AfterAll
    void tearDown() {
        sessionFactory.close();
    }

    @Test
    void createShouldAssignIdAndPersist() {
        Client created = service.create(new Client("Test Client"));
        assertNotNull(created.getId());
        Optional<Client> reloaded = service.findById(created.getId());
        assertTrue(reloaded.isPresent());
        assertEquals("Test Client", reloaded.get().getName());
    }

    @Test
    void createNullShouldThrowInvalidEntity() {
        assertThrows(InvalidEntityException.class, () -> service.create(null));
    }

    @Test
    void findByIdShouldReturnSeededClient() {
        // V2 гарантує клієнтів з id 1..10
        assertTrue(service.findById(1L).isPresent());
    }

    @Test
    void findByIdMissingShouldReturnEmpty() {
        assertTrue(service.findById(999_999L).isEmpty());
    }

    @Test
    void findAllShouldContainSeedData() {
        // інші тести цього класу можуть додати власних клієнтів, тому >=
        assertTrue(service.findAll().size() >= 10);
    }

    @Test
    void updateShouldChangeName() {
        Client created = service.create(new Client("Before Update"));
        created.setName("After Update");
        service.update(created);
        assertEquals("After Update", service.findById(created.getId()).orElseThrow().getName());
    }

    @Test
    void deleteByIdShouldReturnTrueWhenExists() {
        Client created = service.create(new Client("To Delete"));
        assertTrue(service.deleteById(created.getId()));
        assertTrue(service.findById(created.getId()).isEmpty());
    }

    @Test
    void deleteByIdShouldReturnFalseWhenMissing() {
        assertFalse(service.deleteById(999_999L));
    }
}
