package com.spacetravel.service;

import com.spacetravel.entity.Client;
import com.spacetravel.exception.InvalidEntityException;
import com.spacetravel.exception.RecordNotFoundException;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Optional;

/** CRUD-операції над клієнтами. */
public class ClientCrudService {

    private final SessionFactory sessionFactory;

    public ClientCrudService(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public Client create(Client client) {
        if (client == null) {
            throw new InvalidEntityException("Клієнт не може бути null");
        }
        sessionFactory.inTransaction(session -> session.persist(client));
        return client;
    }

    public Optional<Client> findById(Long id) {
        if (id == null) {
            throw new InvalidEntityException("Id клієнта не може бути null");
        }
        return sessionFactory.fromTransaction(session ->
                Optional.ofNullable(session.find(Client.class, id)));
    }

    public List<Client> findAll() {
        return sessionFactory.fromTransaction(session ->
                session.createQuery("select c from Client c order by c.id", Client.class).list());
    }

    public Client update(Client client) {
        if (client == null || client.getId() == null) {
            throw new InvalidEntityException("Для оновлення потрібен збережений клієнт з id");
        }
        return sessionFactory.fromTransaction(session -> {
            if (session.find(Client.class, client.getId()) == null) {
                // merge неіснуючого id мовчки вставив би новий рядок — забороняємо
                throw new RecordNotFoundException("Клієнта з id=" + client.getId() + " не знайдено");
            }
            return session.merge(client);
        });
    }

    /** @return true, якщо запис існував і його видалено; false, якщо запису не було. */
    public boolean deleteById(Long id) {
        if (id == null) {
            throw new InvalidEntityException("Id клієнта не може бути null");
        }
        return sessionFactory.fromTransaction(session -> {
            Client client = session.find(Client.class, id);
            if (client == null) {
                return false;
            }
            session.remove(client);
            return true;
        });
    }
}
