package com.churn.analysis.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "customers")
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "customer_id")
    private Integer customerId;

    @Column(name = "customer_name", nullable = false, length = 100)
    private String customerName;

    @Column(name = "email", nullable = false, unique = true, length = 100)
    private String email;

    @Column(name = "gender", nullable = false, length = 10)
    private String gender;

    @Column(name = "age", nullable = false)
    private Integer age;

    @Column(name = "tenure_months", nullable = false)
    private Integer tenureMonths;

    @Column(name = "contract_type", nullable = false, length = 30)
    private String contractType;

    @Column(name = "monthly_charges", nullable = false, precision = 10, scale = 2)
    private BigDecimal monthlyCharges;

    @Column(name = "total_charges", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalCharges;

    @Column(name = "payment_method", nullable = false, length = 50)
    private String paymentMethod;

    @Column(name = "internet_service", nullable = false, length = 30)
    private String internetService;

    @Column(name = "tech_support", nullable = false, length = 15)
    private String techSupport;

    @Column(name = "online_security", nullable = false, length = 15)
    private String onlineSecurity;

    @Column(name = "churn_status", nullable = false, length = 10)
    private String churnStatus;

    @Column(name = "join_date", nullable = false)
    private LocalDate joinDate;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("feedbackDate DESC")
    private List<CustomerFeedback> feedbacks = new ArrayList<>();

    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("interactionDate DESC")
    private List<CustomerInteraction> interactions = new ArrayList<>();

    public Customer() {
    }

    public Customer(String customerName, String email, String gender, Integer age, Integer tenureMonths,
                    String contractType, BigDecimal monthlyCharges, BigDecimal totalCharges,
                    String paymentMethod, String internetService, String techSupport,
                    String onlineSecurity, String churnStatus, LocalDate joinDate) {
        this.customerName = customerName;
        this.email = email;
        this.gender = gender;
        this.age = age;
        this.tenureMonths = tenureMonths;
        this.contractType = contractType;
        this.monthlyCharges = monthlyCharges;
        this.totalCharges = totalCharges;
        this.paymentMethod = paymentMethod;
        this.internetService = internetService;
        this.techSupport = techSupport;
        this.onlineSecurity = onlineSecurity;
        this.churnStatus = churnStatus;
        this.joinDate = joinDate;
    }

    /**
     * Compute risk level based on contract type, tenure, monthly charges, and churn status.
     * Matches SQL CASE in view customer_churn_summary.
     */
    @Transient
    public String getRiskLevel() {
        if ("Yes".equalsIgnoreCase(this.churnStatus)) {
            return "Churned";
        }
        if ("Month-to-Month".equalsIgnoreCase(this.contractType) 
                && this.tenureMonths != null && this.tenureMonths <= 12 
                && this.monthlyCharges != null && this.monthlyCharges.doubleValue() >= 70.0) {
            return "High Risk";
        }
        if ("Month-to-Month".equalsIgnoreCase(this.contractType) 
                || (this.monthlyCharges != null && this.monthlyCharges.doubleValue() >= 75.0)
                || "No".equalsIgnoreCase(this.techSupport)) {
            return "Medium Risk";
        }
        return "Low Risk";
    }

    @Transient
    public boolean isChurned() {
        return "Yes".equalsIgnoreCase(this.churnStatus);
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public List<CustomerFeedback> getFeedbacks() {
        return feedbacks;
    }

    public void setFeedbacks(List<CustomerFeedback> feedbacks) {
        this.feedbacks = feedbacks;
    }

    public List<CustomerInteraction> getInteractions() {
        return interactions;
    }

    public void setInteractions(List<CustomerInteraction> interactions) {
        this.interactions = interactions;
    }
}
