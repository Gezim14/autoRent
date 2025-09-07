package com.autorent.service;

import com.autorent.entity.*;
import com.autorent.repo.InventoryRepo;
import com.autorent.repo.RentalItemRepo;
import com.autorent.repo.RentalRepo;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.ArrayList;

public class RentalService {

    private RentalRepo rentalRepo = new RentalRepo();
    private RentalItemRepo rentalItemRepo = new RentalItemRepo();
    private InventoryRepo inventoryRepo = new InventoryRepo();
    private VehicleService vehicleService = new VehicleService();

    // Merr makina me qera
    public Rental rentVehicle(Customer customer, List<Vehicle> vehicles, LocalDate start, LocalDate end) {
        // Kontrollo daten
        if (start == null || end == null || start.isAfter(end) || start.isBefore(LocalDate.now())) {
            System.out.println("Data fillimit duhet te jete para dates se mbarimit !");
            return null;
        }

        // Kontrollo statusin e makines
        for (Vehicle vehicle : vehicles) {
            if (!isVehicleAvailable(vehicle.getId(), start, end)) {
                System.out.println("Makina " + vehicle.getLicensePlate() + " eshte e zene!");
                return null;
            }

            if (vehicle.getStatus() != VehicleStatus.AVAILABLE) {
                System.out.println("Makina " + vehicle.getLicensePlate() + " nuk eshte e disponueshme!");
                return null;
            }
        }

        // Llogarisim ditet
        int days = (int) ChronoUnit.DAYS.between(start, end);
        double totalAmount = calculateTotalAmount(vehicles, days);

        // Zbritje per qera me shume se 7 dit
        if (days > 7) {
            totalAmount = calculateDiscount(totalAmount, days);
        }

        // Krijo Rentalin
        Rental rental = new Rental(start, end, customer);
        rental.setTotalAmount(totalAmount);
        rental.setStatus(RentalStatus.ACTIVE);

        //  Ruaj Rentalin
        rentalRepo.saveRental(rental);

        // Shto makinat në qira
        for (Vehicle vehicle : vehicles) {
            double vehicleAmount = vehicle.getDailyRate() * days;
            RentalItem rentalItem = new RentalItem(days, vehicleAmount, rental, vehicle);

            // Tani ruaj RentalItem (pasi Rental është ruajtur)
            rentalItemRepo.saveRentalItem(rentalItem);

            // Ndrysho statusin e makines
            vehicleService.updateVehicleStatus(vehicle.getId(), VehicleStatus.RENTED);

            // Zbrit nga inventari
            updateInventory(vehicle.getId(), -1);
        }

        System.out.println("Qeraja u krijua me sukses! Totali: " + totalAmount);
        return rental;
    }

    // Kthe makinen  ( metoda qe ka dy pa rametra)
    public boolean returnVehicle(Long rentalId, Long vehicleId) {
        Rental rental = rentalRepo.getRentalById(rentalId);
        if (rental == null) {
            System.out.println("Qeraja nuk u gjet!");
            return false;
        }
        // Kontrollo statusin e qiras
        if (rental.getStatus() != RentalStatus.ACTIVE) {
            System.out.println("Qeraja nuk eshte aktive!");
            return false;
        }
        // Gjej rental item per makinen specifike
        RentalItem rentalItemToRemove = null;
        for (RentalItem rentalItem : rental.getRentalItems()) {
            if (rentalItem.getVehicle().getId().equals(vehicleId)) {
                rentalItemToRemove = rentalItem;
                break;
            }
        }
        if (rentalItemToRemove == null) {
            System.out.println("Makina nuk u gjet ne kete qera!");
            return false;
        }
        // Ndrysho statusin e makines
        vehicleService.updateVehicleStatus(vehicleId, VehicleStatus.AVAILABLE);
        // Shto ne invetar
        updateInventory(vehicleId, 1);
        // Llogarit vonnesen
        LocalDate returnDate = LocalDate.now();
        if (returnDate.isAfter(rental.getEndDate())) {
            int daysLate = (int) ChronoUnit.DAYS.between(rental.getEndDate(), returnDate);
            double lateFee = calculateLateFee(rental, returnDate);
            System.out.println("Makina u kthy me " + daysLate + " dite vonese. Gjoba eshte: " + lateFee);
            // Shto gjob
            rental.setTotalAmount(rental.getTotalAmount() + lateFee);
        }
        // Hiq makinen nga qiraja
        rental.getRentalItems().remove(rentalItemToRemove);
        rentalItemRepo.deleteRentalItem(rentalItemToRemove.getId());

        // Nqs nuk ka me makina ne qira, mbyll qiran
        if (rental.getRentalItems().isEmpty()) {
            rental.setStatus(RentalStatus.COMPLETED);
            System.out.println("Qiraja u mbyll me sukses! Totali i paguar: " + rental.getTotalAmount());
        } else {
            // Përditëso shumën totale
            double newTotal = rental.getTotalAmount() - rentalItemToRemove.getSubtotal();
            rental.setTotalAmount(newTotal);
            System.out.println("Makina u hoq nga qiraja. Shuma e re eshte : " + newTotal);
        }

        // Bej Update Rental ne database
        rentalRepo.updateRental(rental);

        return true;
    }

    // Kthe makinen
    public boolean returnVehicle(Long vehicleId) {
        // Gjej rental-in aktiv
        Rental activeRental = findActiveRentalByVehicleId(vehicleId);

        if (activeRental == null) {
            System.out.println("Nuk u gjet qira aktive per kete makin");
            return false;
        }

        // Therrasim metoden qe ka dy parametra
        return returnVehicle(activeRental.getId(), vehicleId);
    }

    // Bej check nese makina eshte e lire
    public boolean isVehicleAvailable(Long vehicleId, LocalDate start, LocalDate end) {
        if (start == null || end == null || start.isAfter(end)) {
            return false;
        }
        return rentalRepo.isVehicleAvailable(vehicleId, start, end);
    }

    // Afisho te gjitha qerat
    public List<Rental> getAllRentals() {
        return rentalRepo.getAllRentals();
    }

    // Shfaq gjithe qerat qe ka nje klient
    public List<Rental> getRentalsByCustomer(Long customerId) {
        return rentalRepo.getRentalsByCustomer(customerId);
    }

    // Gjej rental me ID
    public Rental getRentalById(Long rentalId) {
        return rentalRepo.getRentalById(rentalId);
    }

    // Fshi qira
    public boolean deleteRental(Long rentalId) {
        Rental rental = rentalRepo.getRentalById(rentalId);
        if (rental == null) {
            System.out.println("Qeraja nuk u gjet!");
            return false;
        }

        // Kthe te gjitha makinat nga kjo qira
        for (RentalItem item : rental.getRentalItems()) {
            returnVehicle(rentalId, item.getVehicle().getId());
        }

        // Tani fshi qiran
        rentalRepo.deleteRental(rentalId);
        System.out.println("Qeraja u fshi me sukses!");
        return true;
    }

    // Bej Update qeras
    public boolean updateRental(Long rentalId, LocalDate newStart, LocalDate newEnd) {
        Rental rental = rentalRepo.getRentalById(rentalId);
        if (rental == null) {
            System.out.println("Qeraja nuk u gjet!");
            return false;
        }

        // Kontrollo validitetin e datave të reja
        if (newStart == null || newEnd == null || newStart.isAfter(newEnd)) {
            System.out.println("Datat e reja jane te pavlefshme!");
            return false;
        }

        // Kontrollo nese makinat jane te disponueshme
        for (RentalItem item : rental.getRentalItems()) {
            if (!isVehicleAvailable(item.getVehicle().getId(), newStart, newEnd)) {
                System.out.println("Makina " + item.getVehicle().getLicensePlate() +
                        " nuk eshte e disponueshme !");
                return false;
            }
        }

        // Bej update datave
        rental.setStartDate(newStart);
        rental.setEndDate(newEnd);

        // llogarit shumen
        int days = (int) ChronoUnit.DAYS.between(newStart, newEnd);
        double newTotal = 0;

        for (RentalItem item : rental.getRentalItems()) {
            double itemAmount = item.getVehicle().getDailyRate() * days;
            item.setSubtotal(itemAmount);
            item.setDays(days);
            newTotal += itemAmount;

            // bej update Rental ITem
            rentalItemRepo.updateRentalItem(item);
        }

        // apliko nje zbritje nese ka me shume se 7 dite
        if (days > 7) {
            newTotal = calculateDiscount(newTotal, days);
        }

        rental.setTotalAmount(newTotal);

        // Bej Update Rental rental në database
        rentalRepo.updateRental(rental);

        System.out.println("Qiraja u be update me sukses! Shuma e re: " + newTotal);
        return true;
    }

    // Llogarit zbritjen per qira specifike
    public double calculateDiscount(Rental rental) {
        int days = (int) ChronoUnit.DAYS.between(rental.getStartDate(), rental.getEndDate());
        return calculateDiscount(rental.getTotalAmount(), days);
    }

    // Llogarit gjoben per vonesen
    public double calculateLateFee(Rental rental) {
        return calculateLateFee(rental, LocalDate.now());
    }

    // Printo raport
    public void printReport() {
        List<Vehicle> availableVehicles = vehicleService.getAvailableVehicles();
        List<Rental> activeRentals = getActiveRentals();
        double totalRevenue = calculateTotalRevenue();

        System.out.println("RAPORTI PER QERAT");
        System.out.println("Makinat e disponueshme: " + availableVehicles.size());
        System.out.println("Qirat aktive: " + activeRentals.size());
        System.out.println("Të ardhurat totale: " + totalRevenue);

        // Shfaq detajet e qirave aktive
        System.out.println("\n--- Qirat aktive ---");
        for (Rental rental : activeRentals) {
            System.out.println("Qira ID: " + rental.getId() +
                    ", Klienti: " + rental.getCustomer().getFirstName() +
                    " " + rental.getCustomer().getLastName() +
                    ", Totali: " + rental.getTotalAmount());
        }

        System.out.println("==========G=============");
    }

    // Gjej qirat aktive per nje makine
    public List<Rental> getActiveRentalsForVehicle(Long vehicleId) {
        List<Rental> allRentals = rentalRepo.getAllRentals();
        List<Rental> result = new ArrayList<>();

        for (Rental rental : allRentals) {
            if (rental.getStatus() == RentalStatus.ACTIVE) {
                for (RentalItem item : rental.getRentalItems()) {
                    if (item.getVehicle().getId().equals(vehicleId)) {
                        result.add(rental);
                        break;
                    }
                }
            }
        }
        return result;
    }

    // Ketu jane disa metoda qe na vijne ne ndihme edhe qe e bejne kodin me te paster e te lexueshem

    // llogarit shumen totale
    private double calculateTotalAmount(List<Vehicle> vehicles, int days) {
        double total = 0;
        for (Vehicle vehicle : vehicles) {
            total += vehicle.getDailyRate() * days;
        }
        return total;
    }

    // Metode qe aplikon gjobe nese nuk e kthen makinen ne daten e vendosur (llogaritet si 1. 5 dite)
    private double calculateLateFee(Rental rental, LocalDate returnDate) {
        if (returnDate.isAfter(rental.getEndDate())) {
            int daysLate = (int) ChronoUnit.DAYS.between(rental.getEndDate(), returnDate);
            double dailyRate = rental.getTotalAmount() /
                    (int) ChronoUnit.DAYS.between(rental.getStartDate(), rental.getEndDate());
            return daysLate * dailyRate * 1.5;

        }
        return 0;
    }

    // Metoda per ti bere update inventarit
    private void updateInventory(Long vehicleId, int change) {
        Inventory inventory = inventoryRepo.getInventoryByVehicleId(vehicleId);
        if (inventory != null) {
            int newStock = inventory.getStock() + change;
            if (newStock >= 0) {
                inventory.setStock(newStock);
                inventoryRepo.updateInventory(inventory);
            }
        }
    }

    // Metoda qe ka logjiken per te aplikuar uljet ne varesi te diteve
    private double calculateDiscount(double amount, int days) {
        double discountRate = 0;
        if (days > 7 && days <= 14) {
            discountRate = 0.05;
        } else if (days > 14 && days <= 30) {
            discountRate = 0.1;
        } else if (days > 30) {
            discountRate = 0.15;
        }
        return amount * (1 - discountRate);
    }

    // Metoda qe gjen nese Rental eshte aktiv bazur ne nje makine specifike
    private Rental findActiveRentalByVehicleId(Long vehicleId) {
        try {
            List<Rental> allRentals = rentalRepo.getAllRentals();

            for (Rental rental : allRentals) {
                if (rental.getStatus() == RentalStatus.ACTIVE) {
                    for (RentalItem item : rental.getRentalItems()) {
                        if (item.getVehicle().getId().equals(vehicleId)) {
                            return rental;
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    // Metoda qe na kthen qirat aktive
    private List<Rental> getActiveRentals() {
        try {
            List<Rental> allRentals = rentalRepo.getAllRentals();
            List<Rental> activeRentals = new ArrayList<>();

            for (Rental rental : allRentals) {
                if (rental.getStatus() == RentalStatus.ACTIVE) {
                    activeRentals.add(rental);
                }
            }
            return activeRentals;
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    // Metoda qe kthen totalin e te ardhurave
    private double calculateTotalRevenue() {
        try {
            List<Rental> allRentals = rentalRepo.getAllRentals();
            double total = 0;

            for (Rental rental : allRentals) {
                total += rental.getTotalAmount();
            }
            return total;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }


}