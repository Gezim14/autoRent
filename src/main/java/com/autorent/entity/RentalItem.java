package com.autorent.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "rental_items")
public class RentalItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "days", nullable = false)
    private int days;

    @Column(name = "subtotal", nullable = false)
    private double subtotal;
    // Lazy ngarkohet fillimisht vetem Entiteti pa lidhjet (Pra jo te gjitha te dhenat ngarkohen)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rental_id", nullable = false)
    private Rental rental;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    // Constructors default
    public RentalItem() {}
   // Constructori me vlera
    public RentalItem(int days, double subtotal, Rental rental, Vehicle vehicle) {
        this.days = days;
        this.subtotal = subtotal;
        this.rental = rental;
        this.vehicle = vehicle;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public int getDays() { return days; }
    public void setDays(int days) { this.days = days; }

    public double getSubtotal() { return subtotal; }
    public void setSubtotal(double subtotal) { this.subtotal = subtotal; }

    public Rental getRental() { return rental; }
    public void setRental(Rental rental) { this.rental = rental; }

    public Vehicle getVehicle() { return vehicle; }
    public void setVehicle(Vehicle vehicle) { this.vehicle = vehicle; }

    @Override
    public String toString() {
        return "RentalItem [id=" + id + ", days=" + days + ", subtotal=" + subtotal +
                ", rental=" + rental.getId() + ", vehicle=" + vehicle.getId() + "]";
    }
}
