package com.autorent.service;

import com.autorent.entity.Rental;
import com.autorent.entity.RentalItem;
import com.autorent.entity.Vehicle;
import com.autorent.repo.RentalItemRepo;

import java.util.List;

public class RentalItemService {
    private RentalItemRepo rentalItemDAO = new RentalItemRepo();

    public RentalItem createRentalItem(Rental rental, Vehicle vehicle, int days) {
        double subtotal = vehicle.getDailyRate() * days;
        RentalItem rentalItem = new RentalItem(days, subtotal, rental, vehicle);
        rentalItemDAO.saveRentalItem(rentalItem);
        return rentalItem;
    }

    public List<RentalItem> getRentalItemsByRental(Long rentalId) {
        return rentalItemDAO.getRentalItemsByRental(rentalId);
    }
}
