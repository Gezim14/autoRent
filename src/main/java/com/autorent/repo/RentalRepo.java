package com.autorent.repo;

import com.autorent.entity.Rental;
import org.hibernate.Session;
import org.hibernate.Transaction;
import com.autorent.util.HibernateUtil;

import java.time.LocalDate;
import java.util.List;

public class RentalRepo {
    // Bejm save ne database nje rental
    public void saveRental(Rental rental) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.save(rental);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        }
    }


// Bejm Editimin e njer Rental baazuar te Objekti
    public void updateRental(Rental rental) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.update(rental);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        }
    }

    public void deleteRental(Long id) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            Rental rental = session.get(Rental.class, id);
            if (rental != null) {
                session.delete(rental);
            }
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        }
    }

    public Rental getRentalById(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "SELECT r FROM Rental r " +
                                    "LEFT JOIN FETCH r.rentalItems ri " +
                                    "LEFT JOIN FETCH ri.vehicle " +
                                    "LEFT JOIN FETCH r.customer " +
                                    "WHERE r.id = :id", Rental.class)
                    .setParameter("id", id)
                    .uniqueResult();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    // Marrim listen e te gjithe rentals
    public List<Rental> getAllRentals() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "SELECT DISTINCT r FROM Rental r " +
                                    "LEFT JOIN FETCH r.rentalItems ri " +
                                    "LEFT JOIN FETCH ri.vehicle " +
                                    "LEFT JOIN FETCH r.customer", Rental.class)
                    .list();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
// Marrim listen e rental bazuar ne ID e customerit
    public List<Rental> getRentalsByCustomer(Long customerId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "SELECT DISTINCT r FROM Rental r " +
                                    "LEFT JOIN FETCH r.rentalItems ri " +
                                    "LEFT JOIN FETCH ri.vehicle " +
                                    "LEFT JOIN FETCH r.customer " +
                                    "WHERE r.customer.id = :customerId", Rental.class)
                    .setParameter("customerId", customerId)
                    .list();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

// Metode qe bejm check nese makina eshte avalilable apo jo duke marre ne konsiderat
    // Id e Vehicle
    // Datat (fillimit, mbarimit) duke perdorur Count si metod qe kthen numrin, edhe nese Count eshte 0, vlera eshte False,
    // nese eshte me e madhe se 0 vlera eshte true

        public boolean isVehicleAvailable(Long vehicleId, LocalDate start, LocalDate end) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Long count = session.createQuery(
                            "select count(r) from Rental r join r.rentalItems ri " +
                                    "where ri.vehicle.id = :vehicleId and " +
                                    "((r.startDate between :start and :end) or " +
                                    "(r.endDate between :start and :end) or " +
                                    "(:start between r.startDate and r.endDate) or " +
                                    "(:end between r.startDate and r.endDate))", Long.class)
                    .setParameter("vehicleId", vehicleId)
                    .setParameter("start", start)
                    .setParameter("end", end)
                    .uniqueResult();

            return count == 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
