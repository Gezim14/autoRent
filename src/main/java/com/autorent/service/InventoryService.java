package com.autorent.service;

import com.autorent.entity.Inventory;
import com.autorent.entity.Vehicle;
import com.autorent.repo.InventoryRepo;

import java.util.List;

public class InventoryService {
    private InventoryRepo inventoryRepo = new InventoryRepo();

    public void addInventory(Vehicle vehicle, int stock) {
        if (stock < 0) {
            System.out.println("Sktoku nuk mund te jete negativ");
            return;
        }

        Inventory inventory = new Inventory(stock, vehicle);
        inventoryRepo.saveInventory(inventory);
    }

    public List<Inventory> getAllInventory() {
        return inventoryRepo.getAllInventory();
    }

    public void updateStock(Long vehicleId, int change) {
        Inventory inventory = inventoryRepo.getInventoryByVehicleId(vehicleId);
        if (inventory != null) {
            int newStock = inventory.getStock() + change;
            if (newStock < 0) {
                System.out.println("Nuk ka stok mjaftueshem");
                return;
            }
            inventory.setStock(newStock);
            inventoryRepo.updateInventory(inventory);
        }
    }

    public void deleteInventory(Long vehicleId) {
        Inventory inventory = inventoryRepo.getInventoryByVehicleId(vehicleId);
        if (inventory != null) {
            inventoryRepo.deleteInventory(inventory.getId());
        }
    }
}
