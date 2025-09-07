package com.autorent.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "inventory")
public class Inventory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "stock", nullable = false)
    private int stock;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id", nullable = false, unique = true)
    private Vehicle vehicle;

    // Constructors default
    public Inventory() {}
    // Constructors me parametra
    public Inventory(int stock, Vehicle vehicle) {
        this.stock = stock;
        this.vehicle = vehicle;
    }

    // Getters and Setters(Mund ti bejm auto Generate)
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    public Vehicle getVehicle() { return vehicle; }
    public void setVehicle(Vehicle vehicle) { this.vehicle = vehicle; }

    @Override
    public String toString() {
        return "Inventory [id=" + id + ", stock=" + stock + ", vehicle=" + vehicle.getId() + "]";
    }
}
