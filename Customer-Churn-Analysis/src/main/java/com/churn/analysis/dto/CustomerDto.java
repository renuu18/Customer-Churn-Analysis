package com.churn.analysis.dto;

import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

public class CustomerDto {

    private Integer customerId;

    @NotBlank(message = "Customer name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String customerName;

    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email address (e.g., user@domain.com)")
    private String email;

    @NotBlank(message = "Please select a gender")
    private String gender;

    @NotNull(message = "Age is required")
    @Min(value = 18, message = "Age must be at least 18")
    @Max(value = 120, message = "Age cannot exceed 120")
    private Integer age;

    @NotNull(message = "Tenure in months is required")
    @Min(value = 0, message = "Tenure cannot be negative")
    private Integer tenureMonths;

    @NotBlank(message = "Please select a contract type")
    private String contractType;

    @NotNull(message = "Monthly charges are required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Monthly charges cannot be negative")
    private BigDecimal monthlyCharges;

    @DecimalMin(value = "0.0", inclusive = true, message = "Total charges cannot be negative")
    private BigDecimal totalCharges;

    @NotBlank(message = "Please select a payment method")
    private String paymentMethod;

    @NotBlank(message = "Please select an internet service")
    private String internetService;

    @NotBlank(message = "Please specify tech support")
    private String techSupport;

    @NotBlank(message = "Please specify online security")
    private String onlineSecurity;

    @NotBlank(message = "Please specify churn status")
    private String churnStatus;

    @NotNull(message = "Join date is required")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate joinDate;

    // Derived / Display helpers
    private String riskLevel;

    public CustomerDto() {
        this.joinDate = LocalDate.now();
        this.churnStatus = "No";
        this.contractType = "Month-to-Month";
        this.paymentMethod = "Electronic Check";
        this.internetService = "Fiber Optic";
        this.techSupport = "No";
        this.onlineSecurity = "No";
        this.gender = "Male";
    }

    public Integer getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Integer customerId) {
        this.customerId = customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public Integer getTenureMonths() {
        return tenureMonths;
    }

    public void setTenureMonths(Integer tenureMonths) {
        this.tenureMonths = tenureMonths;
    }

    public String getContractType() {
        return contractType;
    }

    public void setContractType(String contractType) {
        this.contractType = contractType;
    }

    public BigDecimal getMonthlyCharges() {
        return monthlyCharges;
    }

    public void setMonthlyCharges(BigDecimal monthlyCharges) {
        this.monthlyCharges = monthlyCharges;
    }

    public BigDecimal getTotalCharges() {
        return totalCharges;
    }

    public void setTotalCharges(BigDecimal totalCharges) {
        this.totalCharges = totalCharges;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getInternetService() {
        return internetService;
    }

    public void setInternetService(String internetService) {
        this.internetService = internetService;
    }

    public String getTechSupport() {
        return techSupport;
    }

    public void setTechSupport(String techSupport) {
        this.techSupport = techSupport;
    }

    public String getOnlineSecurity() {
        return onlineSecurity;
    }

    public void setOnlineSecurity(String onlineSecurity) {
        this.onlineSecurity = onlineSecurity;
    }

    public String getChurnStatus() {
        return churnStatus;
    }

    public void setChurnStatus(String churnStatus) {
        this.churnStatus = churnStatus;
    }

    public LocalDate getJoinDate() {
        return joinDate;
    }

    public void setJoinDate(LocalDate joinDate) {
        this.joinDate = joinDate;
    }

    public String getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(String riskLevel) {
        this.riskLevel = riskLevel;
    }
}
