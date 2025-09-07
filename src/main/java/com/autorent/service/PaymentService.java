package com.autorent.service;

import com.autorent.entity.Payment;
import com.autorent.entity.PaymentMethod;
import com.autorent.entity.Rental;
import com.autorent.repo.PaymentRepo;

import java.util.List;

public class PaymentService {
    private PaymentRepo paymentRepo = new PaymentRepo();

    public Payment makePayment(Rental rental, double amount, PaymentMethod paymentMethod) {
        if (amount <= 0) {
            System.out.println("Pagesa duhet te jete pozitive");
            return null;
        }

        if (rental == null) {
            System.out.println("Rentali nuk mund te jete null, bosh");
            return null;
        }

        Payment payment = new Payment(amount, paymentMethod, rental);
        paymentRepo.savePayment(payment);
        return payment;
    }

    public List<Payment> getAllPayments() {
        return paymentRepo.getAllPayments();
    }

    public List<Payment> getPaymentsByRental(Long rentalId) {
        return paymentRepo.getPaymentsByRental(rentalId);
    }
}
