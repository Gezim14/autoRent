package com.autorent.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "payments")
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "amount", nullable = false)
    private double amount;

    @Column(name = "payment_date", nullable = false)
    private LocalDateTime paymentDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false)
    private PaymentMethod paymentMethod;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private PaymentStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rental_id", nullable = false)
    private Rental rental;

    // Constructors
    public Payment() {}

    public Payment(double amount, PaymentMethod paymentMethod, Rental rental) {
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.rental = rental;
        this.paymentDate = LocalDateTime.now();
        this.status = PaymentStatus.COMPLETED;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public LocalDateTime getPaymentDate() { return paymentDate; }
    public void setPaymentDate(LocalDateTime paymentDate) { this.paymentDate = paymentDate; }

    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(PaymentMethod paymentMethod) { this.paymentMethod = paymentMethod; }

    public PaymentStatus getStatus() { return status; }
    public void setStatus(PaymentStatus status) { this.status = status; }

    public Rental getRental() { return rental; }
    public void setRental(Rental rental) { this.rental = rental; }

    @Override
    public String toString() {
        return "Payment [id=" + id + ", amount=" + amount + ", paymentDate=" + paymentDate +
                ", paymentMethod=" + paymentMethod + ", status=" + status + ", rental=" + rental.getId() + "]";
    }
}



