package com.autorent.repo;

import com.autorent.entity.Vehicle;
import com.autorent.entity.VehicleStatus;
import org.hibernate.Session;
import org.hibernate.Transaction;
import com.autorent.util.HibernateUtil;

import java.time.LocalDate;
import java.util.List;

public class VehicleRepo {

    // Ruajm nje vehicle ne database
    public void saveVehicle(Vehicle vehicle) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.save(vehicle);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        }
    }
// Marrim Listen e te gjoithe makinave
    public List<Vehicle> getAllVehicles() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from Vehicle", Vehicle.class).list();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
// Bejm editimin e vehicle
    public void updateVehicle(Vehicle vehicle) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.update(vehicle);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        }
    }

    public void deleteVehicle(Long id) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            Vehicle vehicle = session.get(Vehicle.class, id);
            if (vehicle != null) {
                session.delete(vehicle);
            }
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        }
    }

    // Marrim vehicle bazur ne ID

    public Vehicle getVehicleById(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Vehicle.class, id);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
// Na kthen listen e te gjitha makinave qe jane available
    public List<Vehicle> getAvailableVehicles() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from Vehicle where status = :status", Vehicle.class)
                    .setParameter("status", VehicleStatus.AVAILABLE)
                    .list();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    // Bejm checkimin nese makina eshte available, bazuar te datat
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
