package com.churn.analysis.repository;

import com.churn.analysis.entity.CustomerInteraction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CustomerInteractionRepository extends JpaRepository<CustomerInteraction, Integer> {

    List<CustomerInteraction> findByCustomer_CustomerIdOrderByInteractionDateDesc(Integer customerId);

    List<CustomerInteraction> findByInteractionTypeAndCustomer_ChurnStatus(String interactionType, String churnStatus);
}
