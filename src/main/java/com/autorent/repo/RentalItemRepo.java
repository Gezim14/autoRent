package com.autorent.repo;

import com.autorent.entity.RentalItem;
import org.hibernate.Session;
import org.hibernate.Transaction;
import com.autorent.util.HibernateUtil;

import java.util.List;

public class RentalItemRepo {
    // Ruajm Rental Paymet
    public void saveRentalItem(RentalItem rentalItem) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.save(rentalItem);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        }
    }
// Marrim gjithe listen me rentaIltem bazuar ne ID e rental
    public List<RentalItem> getRentalItemsByRental(Long rentalId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from RentalItem where rental.id = :rentalId", RentalItem.class)
                    .setParameter("rentalId", rentalId)
                    .list();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public RentalItem getRentalItemById(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(RentalItem.class, id);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
// Bejm fshirjen nga database e nje rentalItem bazuar ne ID
    public void deleteRentalItem(Long id) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            RentalItem rentalItem = session.get(RentalItem.class, id);
            if (rentalItem != null) {
                session.delete(rentalItem);
            }
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        }
    }

    public void updateRentalItem(RentalItem rentalItem) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.update(rentalItem);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        }
    }
// Kthej gjithe listen e RentalItems
    public List<RentalItem> getAllRentalItems() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from RentalItem", RentalItem.class).list();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    // Me kthen gjithe listen e RentalItems bazur ne ID e Vehicle
    public List<RentalItem> getRentalItemsByVehicle(Long vehicleId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from RentalItem where vehicle.id = :vehicleId", RentalItem.class)
                    .setParameter("vehicleId", vehicleId)
                    .list();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

}
