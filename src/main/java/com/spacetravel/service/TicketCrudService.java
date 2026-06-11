package com.spacetravel.service;

import com.spacetravel.entity.Client;
import com.spacetravel.entity.Planet;
import com.spacetravel.entity.Ticket;
import com.spacetravel.exception.InvalidEntityException;
import com.spacetravel.exception.RecordNotFoundException;
import org.hibernate.SessionFactory;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/** CRUD-операції над квитками з валідацією обов'язкових зв'язків. */
public class TicketCrudService {

    private final SessionFactory sessionFactory;

    public TicketCrudService(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    /** Усі сутності мають бути вже збережені (мати id); інакше InvalidEntityException. */
    public Ticket create(Client client, Planet fromPlanet, Planet toPlanet) {
        if (client == null || client.getId() == null) {
            throw new InvalidEntityException("Клієнт відсутній або ще не збережений");
        }
        if (fromPlanet == null || fromPlanet.getId() == null) {
            throw new InvalidEntityException("Планета відправлення відсутня або ще не збережена");
        }
        if (toPlanet == null || toPlanet.getId() == null) {
            throw new InvalidEntityException("Планета прибуття відсутня або ще не збережена");
        }
        return createByIds(client.getId(), fromPlanet.getId(), toPlanet.getId());
    }

    /** Шукає всі три сутності в БД; відсутність будь-якої → RecordNotFoundException. */
    public Ticket createByIds(Long clientId, String fromPlanetId, String toPlanetId) {
        if (clientId == null || fromPlanetId == null || toPlanetId == null) {
            throw new InvalidEntityException("Id клієнта та обох планет обов'язкові");
        }
        return sessionFactory.fromTransaction(session -> {
            Client client = session.find(Client.class, clientId);
            if (client == null) {
                throw new RecordNotFoundException("Клієнта з id=" + clientId + " не знайдено");
            }
            Planet fromPlanet = session.find(Planet.class, fromPlanetId);
            if (fromPlanet == null) {
                throw new RecordNotFoundException("Планету з id=" + fromPlanetId + " не знайдено");
            }
            Planet toPlanet = session.find(Planet.class, toPlanetId);
            if (toPlanet == null) {
                throw new RecordNotFoundException("Планету з id=" + toPlanetId + " не знайдено");
            }
            Ticket ticket = new Ticket(Instant.now(), client, fromPlanet, toPlanet);
            session.persist(ticket);
            return ticket;
        });
    }

    public Optional<Ticket> findById(Long id) {
        if (id == null) {
            throw new InvalidEntityException("Id квитка не може бути null");
        }
        return sessionFactory.fromTransaction(session ->
                Optional.ofNullable(session.find(Ticket.class, id)));
    }

    public List<Ticket> findAll() {
        return sessionFactory.fromTransaction(session ->
                session.createQuery("select t from Ticket t order by t.id", Ticket.class).list());
    }

    /** @return true, якщо запис існував і його видалено; false, якщо запису не було. */
    public boolean deleteById(Long id) {
        if (id == null) {
            throw new InvalidEntityException("Id квитка не може бути null");
        }
        return sessionFactory.fromTransaction(session -> {
            Ticket ticket = session.find(Ticket.class, id);
            if (ticket == null) {
                return false;
            }
            session.remove(ticket);
            return true;
        });
    }
}
