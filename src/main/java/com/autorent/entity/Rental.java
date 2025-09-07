package com.autorent.entity;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "rentals")
public class Rental {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "total_amount")
    private double totalAmount;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private RentalStatus status;
// Lazy ngarkohet fillimisht vetem Entiteti pa lidhjet (Pra jo te gjitha te dhenat ngarkohen)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @OneToMany(mappedBy = "rental", cascade = CascadeType.ALL)
    private List<RentalItem> rentalItems = new ArrayList<>();

    @OneToMany(mappedBy = "rental", cascade = CascadeType.ALL)
    private List<Payment> payments = new ArrayList<>();

    // Constructor default
    public Rental() {}
   //  // Constructor with parameters
    public Rental(LocalDate startDate, LocalDate endDate, Customer customer) {
        this.startDate = startDate;
        this.endDate = endDate;
        this.customer = customer;
        this.status = RentalStatus.ACTIVE;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getStartDate() {
        return startDate;
    }
    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }
    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public double getTotalAmount() {
        return totalAmount;
    }
    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public RentalStatus getStatus() {
        return status;
    }
    public void setStatus(RentalStatus status) {
        this.status = status;
    }

    public Customer getCustomer() {
        return customer;
    }
    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public List<RentalItem> getRentalItems() {
        return rentalItems;
    }
    public void setRentalItems(List<RentalItem> rentalItems) {
        this.rentalItems = rentalItems;
    }

    public List<Payment> getPayments() {
        return payments;
    }
    public void setPayments(List<Payment> payments) {
        this.payments = payments;
    }

    @Override
    public String toString() {
        return "Rental [id=" + id + ", startDate=" + startDate + ", endDate=" + endDate +
                ", totalAmount=" + totalAmount + ", status=" + status + ", customer=" + customer.getId() + "]";
    }
}



