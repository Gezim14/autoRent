package com.autorent.service;

import com.autorent.entity.Vehicle;
import com.autorent.entity.VehicleStatus;
import com.autorent.repo.VehicleRepo;

import java.util.List;

public class VehicleService {
    private VehicleRepo vehicleRepo = new VehicleRepo();

    public void saveVehicle(Vehicle vehicle) {
        vehicleRepo.saveVehicle(vehicle);
    }

    public List<Vehicle> getAllVehicles() {
        return vehicleRepo.getAllVehicles();
    }

    public void updateVehicleStatus(Long id, VehicleStatus status) {
        Vehicle vehicle = vehicleRepo.getVehicleById(id);
        if (vehicle != null) {
            vehicle.setStatus(status);
            vehicleRepo.updateVehicle(vehicle);
        }
    }

    public void deleteVehicle(Long id) {
        vehicleRepo.deleteVehicle(id);
    }

    public List<Vehicle> getAvailableVehicles() {
        return vehicleRepo.getAvailableVehicles();
    }
}
