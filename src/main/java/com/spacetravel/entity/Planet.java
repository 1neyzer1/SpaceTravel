package com.spacetravel.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

/** Планета — пункт відправлення або прибуття перельоту. */
@Entity
@Table(name = "planet")
public class Planet {

    /** Натуральний ключ, до 32 символів, формат ^[A-Z0-9]+$ (валідують сервіс і CHECK у БД). */
    @Id
    @Column(name = "id", length = 32)
    private String id;

    @Column(name = "name", nullable = false, length = 500)
    private String name;

    /** Квитки, де планета — пункт відправлення; власник зв'язку — Ticket.fromPlanet. */
    @OneToMany(mappedBy = "fromPlanet")
    private List<Ticket> departures = new ArrayList<>();

    /** Квитки, де планета — пункт прибуття; власник зв'язку — Ticket.toPlanet. */
    @OneToMany(mappedBy = "toPlanet")
    private List<Ticket> arrivals = new ArrayList<>();

    /** Порожній конструктор потрібен Hibernate. */
    protected Planet() {
    }

    public Planet(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<Ticket> getDepartures() {
        return departures;
    }

    public List<Ticket> getArrivals() {
        return arrivals;
    }

    @Override
    public String toString() {
        return "Planet{id='" + id + "', name='" + name + "'}";
    }
}
