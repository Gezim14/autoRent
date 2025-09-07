package com.autorent.service;

import com.autorent.entity.Customer;
import com.autorent.repo.CustomerRepo;

import java.util.List;

public class CustomerService {

    private CustomerRepo customerRepo = new CustomerRepo();

    public void saveCustomer(Customer customer) {
        customerRepo.saveCustomer(customer);
    }
    public List<Customer> getAllCustomers() {
        return customerRepo.getAllCustomers();
    }


    public void updateCustomer(Long id, Customer updatedData) {
        Customer customer = customerRepo.getCustomerById(id);
        if (customer != null) {
            if (updatedData.getFirstName() != null) {
                customer.setFirstName(updatedData.getFirstName());
            }
            if (updatedData.getLastName() != null) {
                customer.setLastName(updatedData.getLastName());
            }
            if (updatedData.getEmail() != null) {
                customer.setEmail(updatedData.getEmail());
            }
            customerRepo.updateCustomer(customer);
        }
    }

    public void deleteCustomer(Long id) {
        customerRepo.deleteCustomer(id);
    }
}
