package com.churn.analysis.service.impl;

import com.churn.analysis.dto.CustomerDto;
import com.churn.analysis.entity.Customer;
import com.churn.analysis.entity.CustomerFeedback;
import com.churn.analysis.entity.CustomerInteraction;
import com.churn.analysis.exception.DuplicateEmailException;
import com.churn.analysis.exception.ResourceNotFoundException;
import com.churn.analysis.repository.CustomerFeedbackRepository;
import com.churn.analysis.repository.CustomerInteractionRepository;
import com.churn.analysis.repository.CustomerRepository;
import com.churn.analysis.service.CustomerService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerFeedbackRepository feedbackRepository;
    private final CustomerInteractionRepository interactionRepository;

    public CustomerServiceImpl(CustomerRepository customerRepository,
                               CustomerFeedbackRepository feedbackRepository,
                               CustomerInteractionRepository interactionRepository) {
        this.customerRepository = customerRepository;
        this.feedbackRepository = feedbackRepository;
        this.interactionRepository = interactionRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Customer getCustomerById(Integer id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer with ID " + id + " was not found."));
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerDto getCustomerDtoById(Integer id) {
        Customer c = getCustomerById(id);
        CustomerDto dto = new CustomerDto();
        dto.setCustomerId(c.getCustomerId());
        dto.setCustomerName(c.getCustomerName());
        dto.setEmail(c.getEmail());
        dto.setGender(c.getGender());
        dto.setAge(c.getAge());
        dto.setTenureMonths(c.getTenureMonths());
        dto.setContractType(c.getContractType());
        dto.setMonthlyCharges(c.getMonthlyCharges());
        dto.setTotalCharges(c.getTotalCharges());
        dto.setPaymentMethod(c.getPaymentMethod());
        dto.setInternetService(c.getInternetService());
        dto.setTechSupport(c.getTechSupport());
        dto.setOnlineSecurity(c.getOnlineSecurity());
        dto.setChurnStatus(c.getChurnStatus());
        dto.setJoinDate(c.getJoinDate());
        dto.setRiskLevel(c.getRiskLevel());
        return dto;
    }

    @Override
    public Customer saveCustomer(CustomerDto dto) {
        if (customerRepository.existsByEmail(dto.getEmail())) {
            throw new DuplicateEmailException("A customer with email '" + dto.getEmail() + "' already exists.");
        }

        Customer customer = new Customer();
        mapDtoToCustomer(dto, customer);

        // Auto-calculate total charges if empty or zero
        if (customer.getTotalCharges() == null || customer.getTotalCharges().compareTo(BigDecimal.ZERO) <= 0) {
            int effectiveTenure = Math.max(customer.getTenureMonths(), 1);
            customer.setTotalCharges(customer.getMonthlyCharges().multiply(BigDecimal.valueOf(effectiveTenure)).setScale(2, RoundingMode.HALF_UP));
        }

        return customerRepository.save(customer);
    }

    @Override
    public Customer updateCustomer(Integer id, CustomerDto dto) {
        Customer existing = getCustomerById(id);

        if (customerRepository.existsByEmailAndCustomerIdNot(dto.getEmail(), id)) {
            throw new DuplicateEmailException("Another customer already uses the email '" + dto.getEmail() + "'.");
        }

        mapDtoToCustomer(dto, existing);

        // If total charges was updated or recalculated
        if (dto.getTotalCharges() != null && dto.getTotalCharges().compareTo(BigDecimal.ZERO) > 0) {
            existing.setTotalCharges(dto.getTotalCharges());
        } else {
            int effectiveTenure = Math.max(existing.getTenureMonths(), 1);
            existing.setTotalCharges(existing.getMonthlyCharges().multiply(BigDecimal.valueOf(effectiveTenure)).setScale(2, RoundingMode.HALF_UP));
        }

        return customerRepository.save(existing);
    }

    @Override
    public void deleteCustomer(Integer id) {
        if (!customerRepository.existsById(id)) {
            throw new ResourceNotFoundException("Cannot delete: Customer with ID " + id + " does not exist.");
        }
        customerRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Customer> searchAndFilter(String search, String churnStatus, String contractType) {
        String cleanSearch = (search != null && !search.trim().isEmpty()) ? search.trim() : null;
        String cleanChurn = (churnStatus != null && !churnStatus.trim().isEmpty() && !churnStatus.equalsIgnoreCase("ALL")) ? churnStatus.trim() : null;
        String cleanContract = (contractType != null && !contractType.trim().isEmpty() && !contractType.equalsIgnoreCase("ALL")) ? contractType.trim() : null;

        return customerRepository.searchAndFilter(cleanSearch, cleanChurn, cleanContract);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Customer> getChurnedCustomers() {
        return customerRepository.findByChurnStatusOrderByCustomerIdAsc("Yes");
    }

    @Override
    @Transactional(readOnly = true)
    public List<Customer> getHighRiskCustomers() {
        return customerRepository.findHighRiskCustomers();
    }

    @Override
    public void addFeedback(Integer customerId, Integer satisfactionScore, String feedbackText) {
        Customer customer = getCustomerById(customerId);
        CustomerFeedback feedback = new CustomerFeedback(customer, satisfactionScore, feedbackText, LocalDate.now());
        feedbackRepository.save(feedback);
    }

    @Override
    public void addInteraction(Integer customerId, String type, String status, String notes) {
        Customer customer = getCustomerById(customerId);
        CustomerInteraction interaction = new CustomerInteraction(customer, type, LocalDate.now(), status, notes);
        interactionRepository.save(interaction);
    }

    private void mapDtoToCustomer(CustomerDto dto, Customer customer) {
        customer.setCustomerName(dto.getCustomerName().trim());
        customer.setEmail(dto.getEmail().trim());
        customer.setGender(dto.getGender());
        customer.setAge(dto.getAge());
        customer.setTenureMonths(dto.getTenureMonths());
        customer.setContractType(dto.getContractType());
        customer.setMonthlyCharges(dto.getMonthlyCharges());
        customer.setTotalCharges(dto.getTotalCharges());
        customer.setPaymentMethod(dto.getPaymentMethod());
        customer.setInternetService(dto.getInternetService());
        customer.setTechSupport(dto.getTechSupport());
        customer.setOnlineSecurity(dto.getOnlineSecurity());
        customer.setChurnStatus(dto.getChurnStatus());
        customer.setJoinDate(dto.getJoinDate());
    }
}
