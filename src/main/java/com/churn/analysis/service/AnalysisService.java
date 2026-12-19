package com.churn.analysis.service;

import com.churn.analysis.dto.DashboardStatsDto;
import com.churn.analysis.entity.Customer;

import java.util.List;

public interface AnalysisService {

    DashboardStatsDto getDashboardStatistics();

    List<Customer> getHighMonthlyChargesLowTenure();

    List<Customer> getNoTechSupportChurned();

    List<Customer> getMonthlyChargesAboveAverage();

    List<Customer> getTotalChargesAboveAverage();

    List<Customer> getTop5HighestMonthlyCharges();

    List<Customer> getLowSatisfactionCustomers();

    List<Customer> getContactedSupportAndChurned();

    List<Customer> getCustomersWithMultipleInteractions();
}
