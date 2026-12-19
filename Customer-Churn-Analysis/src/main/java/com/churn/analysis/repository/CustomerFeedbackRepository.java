package com.churn.analysis.repository;

import com.churn.analysis.entity.CustomerFeedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CustomerFeedbackRepository extends JpaRepository<CustomerFeedback, Integer> {

    List<CustomerFeedback> findByCustomer_CustomerIdOrderByFeedbackDateDesc(Integer customerId);

    List<CustomerFeedback> findBySatisfactionScoreLessThanEqualOrderBySatisfactionScoreAsc(Integer maxScore);
}
