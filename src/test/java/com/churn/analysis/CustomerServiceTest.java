package com.churn.analysis;

import com.churn.analysis.dto.CustomerDto;
import com.churn.analysis.entity.Customer;
import com.churn.analysis.exception.DuplicateEmailException;
import com.churn.analysis.exception.ResourceNotFoundException;
import com.churn.analysis.repository.CustomerFeedbackRepository;
import com.churn.analysis.repository.CustomerInteractionRepository;
import com.churn.analysis.repository.CustomerRepository;
import com.churn.analysis.service.CustomerService;
import com.churn.analysis.service.impl.CustomerServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private CustomerFeedbackRepository feedbackRepository;

    @Mock
    private CustomerInteractionRepository interactionRepository;

    @InjectMocks
    private CustomerServiceImpl customerService;

    private CustomerDto testDto;
    private Customer testCustomer;

    @BeforeEach
    void setUp() {
        testDto = new CustomerDto();
        testDto.setCustomerName("Rahul Sharma");
        testDto.setEmail("rahul.sharma@example.com");
        testDto.setGender("Male");
        testDto.setAge(32);
        testDto.setTenureMonths(6);
        testDto.setContractType("Month-to-Month");
        testDto.setMonthlyCharges(BigDecimal.valueOf(85.00));
        testDto.setTotalCharges(BigDecimal.valueOf(510.00));
        testDto.setPaymentMethod("Electronic Check");
        testDto.setInternetService("Fiber Optic");
        testDto.setTechSupport("No");
        testDto.setOnlineSecurity("No");
        testDto.setChurnStatus("No");
        testDto.setJoinDate(LocalDate.now().minusMonths(6));

        testCustomer = new Customer();
        testCustomer.setCustomerId(1);
        testCustomer.setCustomerName("Rahul Sharma");
        testCustomer.setEmail("rahul.sharma@example.com");
        testCustomer.setGender("Male");
        testCustomer.setAge(32);
        testCustomer.setTenureMonths(6);
        testCustomer.setContractType("Month-to-Month");
        testCustomer.setMonthlyCharges(BigDecimal.valueOf(85.00));
        testCustomer.setTotalCharges(BigDecimal.valueOf(510.00));
        testCustomer.setPaymentMethod("Electronic Check");
        testCustomer.setInternetService("Fiber Optic");
        testCustomer.setTechSupport("No");
        testCustomer.setOnlineSecurity("No");
        testCustomer.setChurnStatus("No");
        testCustomer.setJoinDate(LocalDate.now().minusMonths(6));
    }

    @Test
    @DisplayName("Should successfully save customer when email is unique")
    void testSaveCustomer_Success() {
        when(customerRepository.existsByEmail(testDto.getEmail())).thenReturn(false);
        when(customerRepository.save(any(Customer.class))).thenAnswer(invocation -> {
            Customer c = invocation.getArgument(0);
            c.setCustomerId(100);
            return c;
        });

        Customer saved = customerService.saveCustomer(testDto);

        assertNotNull(saved);
        assertEquals(100, saved.getCustomerId());
        assertEquals("Rahul Sharma", saved.getCustomerName());
        verify(customerRepository, times(1)).save(any(Customer.class));
    }

    @Test
    @DisplayName("Should auto-calculate total charges if zero or null during save")
    void testSaveCustomer_AutoCalculateTotalCharges() {
        testDto.setTotalCharges(BigDecimal.ZERO);
        when(customerRepository.existsByEmail(testDto.getEmail())).thenReturn(false);
        when(customerRepository.save(any(Customer.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Customer saved = customerService.saveCustomer(testDto);

        // 85.00 * 6 = 510.00
        assertEquals(new BigDecimal("510.00"), saved.getTotalCharges());
    }

    @Test
    @DisplayName("Should throw DuplicateEmailException when email already exists on save")
    void testSaveCustomer_DuplicateEmailThrowsException() {
        when(customerRepository.existsByEmail(testDto.getEmail())).thenReturn(true);

        assertThrows(DuplicateEmailException.class, () -> customerService.saveCustomer(testDto));
        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when customer ID does not exist")
    void testGetCustomerById_NotFound() {
        when(customerRepository.findById(999)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> customerService.getCustomerById(999));
    }

    @Test
    @DisplayName("Should calculate risk level correctly according to business rules")
    void testRiskLevelCalculation() {
        // High Risk: Month-to-Month, tenure <= 12, monthly charges >= 70, not churned
        assertEquals("High Risk", testCustomer.getRiskLevel());

        // Churned status takes priority
        testCustomer.setChurnStatus("Yes");
        assertEquals("Churned", testCustomer.getRiskLevel());

        // Long tenure + low charges + 2-year contract = Low Risk
        testCustomer.setChurnStatus("No");
        testCustomer.setContractType("Two-Year");
        testCustomer.setTenureMonths(36);
        testCustomer.setMonthlyCharges(BigDecimal.valueOf(45.00));
        testCustomer.setTechSupport("Yes");
        assertEquals("Low Risk", testCustomer.getRiskLevel());
    }
}
