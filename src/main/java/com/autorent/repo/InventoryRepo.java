package com.autorent.repo;

import com.autorent.entity.Inventory;
import org.hibernate.Session;
import org.hibernate.Transaction;
import com.autorent.util.HibernateUtil;

import java.util.List;

public class InventoryRepo {
    // Save per nje invetar te ri edhe shtimi ne daatabase
    public void saveInventory(Inventory inventory) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.save(inventory);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        }
    }
// Merr gjithe inventaret
    public List<Inventory> getAllInventory() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from Inventory", Inventory.class).list();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
// Editimi per nje inventar ekszistues
    public void updateInventory(Inventory inventory) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.update(inventory);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        }
    }
// Behet fshirja e nje invetari specifik
    public void deleteInventory(Long id) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            Inventory inventory = session.get(Inventory.class, id);
            if (inventory != null) {
                session.delete(inventory);
            }
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        }
    }
// Marrim invetarin ne baze te Id se Vehicle
    public Inventory getInventoryByVehicleId(Long vehicleId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from Inventory where vehicle.id = :vehicleId", Inventory.class)
                    .setParameter("vehicleId", vehicleId)
                    .uniqueResult();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
