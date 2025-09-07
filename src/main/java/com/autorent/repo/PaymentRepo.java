package com.autorent.repo;

import com.autorent.entity.Payment;
import org.hibernate.Session;
import org.hibernate.Transaction;
import com.autorent.util.HibernateUtil;

import java.util.List;

public class PaymentRepo {

    // Kemi shtimin e nje payment
    public void savePayment(Payment payment) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.save(payment);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        }
    }
// Merr gjithe Listen me payment
    public List<Payment> getAllPayments() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from Payment", Payment.class).list();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
//Marrim gjithe listen me Payment
    public List<Payment> getPaymentsByRental(Long rentalId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from Payment where rental.id = :rentalId", Payment.class)
                    .setParameter("rentalId", rentalId)
                    .list();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
