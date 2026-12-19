package com.churn.analysis.service;

import com.churn.analysis.dto.CustomerDto;
import com.churn.analysis.entity.Customer;

import java.util.List;

public interface CustomerService {

    List<Customer> getAllCustomers();

    Customer getCustomerById(Integer id);

    CustomerDto getCustomerDtoById(Integer id);

    Customer saveCustomer(CustomerDto dto);

    Customer updateCustomer(Integer id, CustomerDto dto);

    void deleteCustomer(Integer id);

    List<Customer> searchAndFilter(String search, String churnStatus, String contractType);

    List<Customer> getChurnedCustomers();

    List<Customer> getHighRiskCustomers();

    void addFeedback(Integer customerId, Integer satisfactionScore, String feedbackText);

    void addInteraction(Integer customerId, String type, String status, String notes);
}
