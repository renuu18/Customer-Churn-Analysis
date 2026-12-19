package com.churn.analysis.repository;

import com.churn.analysis.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Integer> {

    Optional<Customer> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByEmailAndCustomerIdNot(String email, Integer customerId);

    List<Customer> findByChurnStatusOrderByCustomerIdAsc(String churnStatus);

    List<Customer> findByContractTypeOrderByCustomerIdAsc(String contractType);

    // Dynamic search and filter
    @Query("SELECT c FROM Customer c WHERE " +
           "(:search IS NULL OR :search = '' OR LOWER(c.customerName) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(c.email) LIKE LOWER(CONCAT('%', :search, '%')) OR CAST(c.customerId as string) LIKE CONCAT('%', :search, '%')) " +
           "AND (:churnStatus IS NULL OR :churnStatus = '' OR c.churnStatus = :churnStatus) " +
           "AND (:contractType IS NULL OR :contractType = '' OR c.contractType = :contractType) " +
           "ORDER BY c.customerId ASC")
    List<Customer> searchAndFilter(
            @Param("search") String search,
            @Param("churnStatus") String churnStatus,
            @Param("contractType") String contractType);

    // High Risk Customers (Month-to-month, tenure <= 12, monthly charges >= 70, currently not churned)
    @Query("SELECT c FROM Customer c WHERE c.churnStatus = 'No' " +
           "AND c.contractType = 'Month-to-Month' " +
           "AND c.tenureMonths <= 12 " +
           "AND c.monthlyCharges >= 70.0 " +
           "ORDER BY c.monthlyCharges DESC")
    List<Customer> findHighRiskCustomers();

    // Query 7: Average monthly charges of churned customers
    @Query("SELECT COALESCE(AVG(c.monthlyCharges), 0.0) FROM Customer c WHERE c.churnStatus = 'Yes'")
    Double getAvgMonthlyChargesChurned();

    // Average monthly charges of retained customers
    @Query("SELECT COALESCE(AVG(c.monthlyCharges), 0.0) FROM Customer c WHERE c.churnStatus = 'No'")
    Double getAvgMonthlyChargesRetained();

    // Query 8: Average tenure of churned customers
    @Query("SELECT COALESCE(AVG(c.tenureMonths), 0.0) FROM Customer c WHERE c.churnStatus = 'Yes'")
    Double getAvgTenureChurned();

    // Average tenure of retained customers
    @Query("SELECT COALESCE(AVG(c.tenureMonths), 0.0) FROM Customer c WHERE c.churnStatus = 'No'")
    Double getAvgTenureRetained();

    // Counts
    long countByChurnStatus(String churnStatus);

    // Query 9 & 10: Churn by contract type [contract_type, total, churned]
    @Query(value = "SELECT contract_type, COUNT(*) AS total_count, " +
                   "SUM(CASE WHEN churn_status = 'Yes' THEN 1 ELSE 0 END) AS churned_count " +
                   "FROM customers GROUP BY contract_type ORDER BY churned_count DESC", 
           nativeQuery = true)
    List<Object[]> getChurnByContractType();

    // Query 11: Churn by payment method [payment_method, total, churned]
    @Query(value = "SELECT payment_method, COUNT(*) AS total_count, " +
                   "SUM(CASE WHEN churn_status = 'Yes' THEN 1 ELSE 0 END) AS churned_count " +
                   "FROM customers GROUP BY payment_method ORDER BY churned_count DESC", 
           nativeQuery = true)
    List<Object[]> getChurnByPaymentMethod();

    // Query 12: Churn by internet service [internet_service, total, churned]
    @Query(value = "SELECT internet_service, COUNT(*) AS total_count, " +
                   "SUM(CASE WHEN churn_status = 'Yes' THEN 1 ELSE 0 END) AS churned_count " +
                   "FROM customers GROUP BY internet_service ORDER BY churned_count DESC", 
           nativeQuery = true)
    List<Object[]> getChurnByInternetService();

    // Query 13: Customers with high monthly charges and low tenure
    @Query("SELECT c FROM Customer c WHERE c.monthlyCharges > (SELECT AVG(c2.monthlyCharges) FROM Customer c2) " +
           "AND c.tenureMonths <= 12 ORDER BY c.monthlyCharges DESC")
    List<Customer> findHighMonthlyChargesLowTenure();

    // Query 14: Customers with no technical support who churned
    @Query("SELECT c FROM Customer c WHERE c.techSupport = 'No' AND c.churnStatus = 'Yes' ORDER BY c.monthlyCharges DESC")
    List<Customer> findNoTechSupportChurned();

    // Query 15: Customers whose monthly charges are above average
    @Query("SELECT c FROM Customer c WHERE c.monthlyCharges > (SELECT AVG(c2.monthlyCharges) FROM Customer c2) ORDER BY c.monthlyCharges DESC")
    List<Customer> findMonthlyChargesAboveAverage();

    // Query 16: Customers whose total charges are above average
    @Query("SELECT c FROM Customer c WHERE c.totalCharges > (SELECT AVG(c2.totalCharges) FROM Customer c2) ORDER BY c.totalCharges DESC")
    List<Customer> findTotalChargesAboveAverage();

    // Query 17: Top 5 customers with highest monthly charges
    List<Customer> findTop5ByOrderByMonthlyChargesDesc();

    // Query 18: Customers with low satisfaction scores (JOIN with customer_feedback)
    @Query(value = "SELECT DISTINCT c.* FROM customers c " +
                   "INNER JOIN customer_feedback f ON c.customer_id = f.customer_id " +
                   "WHERE f.satisfaction_score <= 2 ORDER BY c.customer_id ASC", 
           nativeQuery = true)
    List<Customer> findCustomersWithLowSatisfaction();

    // Query 19: Customers who contacted support/complaint and still churned
    @Query(value = "SELECT DISTINCT c.* FROM customers c " +
                   "INNER JOIN customer_interactions i ON c.customer_id = i.customer_id " +
                   "WHERE i.interaction_type IN ('Technical Support', 'Complaint') " +
                   "AND c.churn_status = 'Yes' ORDER BY c.customer_id ASC", 
           nativeQuery = true)
    List<Customer> findContactedSupportAndChurned();

    // Query 20: Customers with multiple interactions (GROUP BY & HAVING)
    @Query(value = "SELECT c.* FROM customers c " +
                   "INNER JOIN customer_interactions i ON c.customer_id = i.customer_id " +
                   "GROUP BY c.customer_id " +
                   "HAVING COUNT(i.interaction_id) > 1 " +
                   "ORDER BY COUNT(i.interaction_id) DESC", 
           nativeQuery = true)
    List<Customer> findCustomersWithMultipleInteractions();
}
