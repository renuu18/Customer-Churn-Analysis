package com.churn.analysis;

import com.churn.analysis.controller.CustomerController;
import com.churn.analysis.entity.Customer;
import com.churn.analysis.service.CustomerService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CustomerController.class)
class CustomerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CustomerService customerService;

    @Test
    @DisplayName("GET /customers should return customer-list view with model attributes")
    void testListCustomers() throws Exception {
        Customer c = new Customer();
        c.setCustomerId(1);
        c.setCustomerName("Pooja Sharma");
        c.setEmail("pooja@example.com");
        c.setGender("Female");
        c.setAge(28);
        c.setTenureMonths(12);
        c.setContractType("One-Year");
        c.setMonthlyCharges(BigDecimal.valueOf(65.00));
        c.setTotalCharges(BigDecimal.valueOf(780.00));
        c.setPaymentMethod("Credit Card");
        c.setInternetService("DSL");
        c.setTechSupport("Yes");
        c.setOnlineSecurity("Yes");
        c.setChurnStatus("No");
        c.setJoinDate(LocalDate.now());

        when(customerService.searchAndFilter(null, null, null)).thenReturn(List.of(c));

        mockMvc.perform(get("/customers"))
                .andExpect(status().isOk())
                .andExpect(view().name("customer-list"))
                .andExpect(model().attributeExists("customers"))
                .andExpect(model().attributeExists("totalCount"))
                .andExpect(model().attribute("activePage", "customers"));
    }

    @Test
    @DisplayName("GET /customers/new should return customer-form view with empty dto")
    void testShowCreateForm() throws Exception {
        mockMvc.perform(get("/customers/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("customer-form"))
                .andExpect(model().attributeExists("customer"))
                .andExpect(model().attribute("isEdit", false));
    }

    @Test
    @DisplayName("GET /customers/churned should return customer-list view with churned filter")
    void testListChurned() throws Exception {
        when(customerService.getChurnedCustomers()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/customers/churned"))
                .andExpect(status().isOk())
                .andExpect(view().name("customer-list"))
                .andExpect(model().attribute("churnStatus", "Yes"))
                .andExpect(model().attribute("activePage", "churned"));
    }

    @Test
    @DisplayName("GET /customers/high-risk should return high-risk view")
    void testListHighRisk() throws Exception {
        when(customerService.getHighRiskCustomers()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/customers/high-risk"))
                .andExpect(status().isOk())
                .andExpect(view().name("high-risk"))
                .andExpect(model().attribute("activePage", "high-risk"));
    }
}
