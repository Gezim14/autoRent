package com.autorent;

import com.autorent.entity.*;
import com.autorent.service.*;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {

        CustomerService customerService = new CustomerService();
        VehicleService vehicleService = new VehicleService();
        RentalService rentalService = new RentalService();
        PaymentService paymentService = new PaymentService();
        InventoryService inventoryService = new InventoryService();

        System.out.println("=== Menaxhimi Makinave ===");

        // Krijo customers
        Customer customer1 = new Customer("Gez", "Cako", "gez43@email.com");
        Customer customer2 = new Customer("Test", "Test2", "tes4@email.com");

        customerService.saveCustomer(customer1);
        customerService.saveCustomer(customer2);

        // Krijo vehicles
        Vehicle vehicle1 = new Vehicle("Toyota", "Corolla", 2022, "ABC123", VehicleStatus.AVAILABLE, 50.0);
        Vehicle vehicle2 = new Vehicle("Honda", "Civic", 2021, "DE@F456", VehicleStatus.AVAILABLE, 55.0);
        Vehicle vehicle3 = new Vehicle("Ford", "Focus", 2023, "GHI@789", VehicleStatus.AVAILABLE, 60.0);

        vehicleService.saveVehicle(vehicle1);
        vehicleService.saveVehicle(vehicle2);
        vehicleService.saveVehicle(vehicle3);

        // Shto inventory
        inventoryService.addInventory(vehicle1, 3);
        inventoryService.addInventory(vehicle2, 2);
        inventoryService.addInventory(vehicle3, 1);

        // Shfaq all customers
        System.out.println("\n--- Të gjithë klientet ---");
        customerService.getAllCustomers().forEach(System.out::println);

        // Shfaq all vehicles
        System.out.println("\n--- Të gjitha makinat ---");
        vehicleService.getAllVehicles().forEach(System.out::println);

        // Shfaq available vehicles
        System.out.println("\n--- Makinat e disponueshme ---");
        vehicleService.getAvailableVehicles().forEach(System.out::println);

        // Shfaq inventory
        System.out.println("\n--- Inventari ---");
        inventoryService.getAllInventory().forEach(System.out::println);

        // Rent a single vehicle
        System.out.println("\n--- Marrja me qira e një makine ---");
        List<Vehicle> singleVehicle = Arrays.asList(vehicle1);
        Rental rental1 = rentalService.rentVehicle(customer1, singleVehicle,
                LocalDate.now(), LocalDate.now().plusDays(5));

        if (rental1 != null) {
            System.out.println("Qira u krijua: " + rental1);

            // Make payment
            Payment payment1 = paymentService.makePayment(rental1, rental1.getTotalAmount(), PaymentMethod.CREDIT_CARD);
            System.out.println("Pagesa u krye: " + payment1);
        }

        // Rent multiple vehicles at the same time
        System.out.println("\n--- Marrja me qira e disa makinave ---");
        List<Vehicle> multipleVehicles = Arrays.asList(vehicle2, vehicle3);
        Rental rental2 = rentalService.rentVehicle(customer2, multipleVehicles,
                LocalDate.now().plusDays(1), LocalDate.now().plusDays(10));

        if (rental2 != null) {
            System.out.println("Qeraja u krijua: " + rental2);

            // Bej pagesa ku numri i diteve eshte me madhe se7 )
            Payment payment2 = paymentService.makePayment(rental2, rental2.getTotalAmount(), PaymentMethod.DEBIT_CARD);
            System.out.println("Pagesa u krye: " + payment2);
        }

        // Shfaq gjithe rentals
        System.out.println("\n--- Te gjitha Qerat ---");
        rentalService.getAllRentals().forEach(System.out::println);

        // Shfaq gjithe  payments
        System.out.println("\n--- Te gjitha pagesat ---");
        paymentService.getAllPayments().forEach(System.out::println);

        // Shfaq updated inventory
        System.out.println("\n--- Inventari i bere update ---");
        inventoryService.getAllInventory().forEach(System.out::println);

        // shfaq available vehicles after rentals
        System.out.println("\n--- Makinat e disponueshme pas qirave ---");
        vehicleService.getAvailableVehicles().forEach(System.out::println);

        // check vehicle return
        System.out.println("\n--- Kthimi i makines ---");
        boolean returnSuccess = rentalService.returnVehicle(rental1.getId(), vehicle1.getId());
        if (returnSuccess) {
            System.out.println("Makina " + vehicle1.getLicensePlate() + " u kthye me sukses!");
        } else {
            System.out.println("Kthimi i makines deshtoi!");
        }

        // shfaq  available vehicles after return
        System.out.println("\n--- Makinat e disponueshme pas kthimit ---");
        vehicleService.getAvailableVehicles().forEach(System.out::println);

        // Test qe te vedosim daten e mbarimit para fillimit
        System.out.println("\n--- Testimi i validimit (Periudha e pavlefshme) ---");
        Rental invalidRental = rentalService.rentVehicle(customer1, Arrays.asList(vehicle1),
                LocalDate.now().plusDays(5), LocalDate.now()); // Fund para fillimit
        if (invalidRental == null) {
            System.out.println("Validimi me sukses");
        }

        // Test validation - vehicle not available
        System.out.println("\n--- Testimi i validimit (Makina e padisponueshme) ---");
        Rental unavailableRental = rentalService.rentVehicle(customer1, Arrays.asList(vehicle2),
                LocalDate.now(), LocalDate.now().plusDays(3)); // vehicle2 eshte  me qira
        if (unavailableRental == null) {
            System.out.println("Validimi me sukses: Makina e padisponueshme u refuzua");
        }

        System.out.println("\n=== Kurs te mbare ===");
    }

}