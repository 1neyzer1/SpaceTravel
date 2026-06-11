package com.spacetravel.service;

import com.spacetravel.entity.Planet;
import com.spacetravel.exception.InvalidEntityException;
import com.spacetravel.exception.RecordNotFoundException;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

/** CRUD-операції над планетами з валідацією натурального ключа. */
public class PlanetCrudService {

    /** Формат id планети: великі латинські літери та цифри. */
    private static final Pattern ID_PATTERN = Pattern.compile("^[A-Z0-9]+$");
    private static final int MAX_ID_LENGTH = 32;

    private final SessionFactory sessionFactory;

    public PlanetCrudService(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public Planet create(Planet planet) {
        validate(planet);
        sessionFactory.inTransaction(session -> session.persist(planet));
        return planet;
    }

    public Optional<Planet> findById(String id) {
        if (id == null) {
            throw new InvalidEntityException("Id планети не може бути null");
        }
        return sessionFactory.fromTransaction(session ->
                Optional.ofNullable(session.find(Planet.class, id)));
    }

    public List<Planet> findAll() {
        return sessionFactory.fromTransaction(session ->
                session.createQuery("select p from Planet p order by p.id", Planet.class).list());
    }

    public Planet update(Planet planet) {
        validate(planet);
        return sessionFactory.fromTransaction(session -> {
            if (session.find(Planet.class, planet.getId()) == null) {
                throw new RecordNotFoundException("Планету з id=" + planet.getId() + " не знайдено");
            }
            return session.merge(planet);
        });
    }

    /** @return true, якщо запис існував і його видалено; false, якщо запису не було. */
    public boolean deleteById(String id) {
        if (id == null) {
            throw new InvalidEntityException("Id планети не може бути null");
        }
        return sessionFactory.fromTransaction(session -> {
            Planet planet = session.find(Planet.class, id);
            if (planet == null) {
                return false;
            }
            session.remove(planet);
            return true;
        });
    }

    /** null або id поза форматом ^[A-Z0-9]+$ (до 32 символів) → InvalidEntityException. */
    private static void validate(Planet planet) {
        if (planet == null || planet.getId() == null
                || planet.getId().length() > MAX_ID_LENGTH
                || !ID_PATTERN.matcher(planet.getId()).matches()) {
            throw new InvalidEntityException(
                    "Планета невалідна: потрібен id формату ^[A-Z0-9]+$ довжиною до 32 символів");
        }
    }
}
