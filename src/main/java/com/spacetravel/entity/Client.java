package com.spacetravel.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

/** Клієнт — покупець квитків. */
@Entity
@Table(name = "client")
public class Client {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Ім'я клієнта, 3..200 символів (довжину контролює CHECK у БД). */
    @Column(name = "name", nullable = false, length = 200)
    private String name;

    /** Квитки клієнта; стороною-власником зв'язку є Ticket.client, без cascade. */
    @OneToMany(mappedBy = "client")
    private List<Ticket> tickets = new ArrayList<>();

    /** Порожній конструктор потрібен Hibernate. */
    protected Client() {
    }

    public Client(String name) {
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<Ticket> getTickets() {
        return tickets;
    }

    @Override
    public String toString() {
        return "Client{id=" + id + ", name='" + name + "'}";
    }
}
