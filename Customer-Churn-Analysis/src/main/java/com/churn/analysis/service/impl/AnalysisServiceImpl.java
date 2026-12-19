package com.churn.analysis.service.impl;

import com.churn.analysis.dto.CategoryChurnDto;
import com.churn.analysis.dto.DashboardStatsDto;
import com.churn.analysis.entity.Customer;
import com.churn.analysis.repository.CustomerRepository;
import com.churn.analysis.service.AnalysisService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class AnalysisServiceImpl implements AnalysisService {

    private final CustomerRepository customerRepository;

    public AnalysisServiceImpl(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Override
    public DashboardStatsDto getDashboardStatistics() {
        DashboardStatsDto stats = new DashboardStatsDto();

        long total = customerRepository.count();
        long churned = customerRepository.countByChurnStatus("Yes");
        long retained = customerRepository.countByChurnStatus("No");
        double churnPct = total > 0 ? (double) churned * 100.0 / total : 0.0;

        stats.setTotalCustomers(total);
        stats.setChurnedCustomers(churned);
        stats.setNonChurnedCustomers(retained);
        stats.setChurnPercentage(BigDecimal.valueOf(churnPct).setScale(2, RoundingMode.HALF_UP).doubleValue());

        List<Customer> highRiskList = customerRepository.findHighRiskCustomers();
        stats.setHighRiskCustomers(highRiskList.size());

        Double avgMonthlyChurned = customerRepository.getAvgMonthlyChargesChurned();
        stats.setAvgMonthlyChargesChurned(avgMonthlyChurned != null ? BigDecimal.valueOf(avgMonthlyChurned).setScale(2, RoundingMode.HALF_UP).doubleValue() : 0.0);

        Double avgMonthlyRetained = customerRepository.getAvgMonthlyChargesRetained();
        stats.setAvgMonthlyChargesRetained(avgMonthlyRetained != null ? BigDecimal.valueOf(avgMonthlyRetained).setScale(2, RoundingMode.HALF_UP).doubleValue() : 0.0);

        Double avgTenureChurned = customerRepository.getAvgTenureChurned();
        stats.setAvgTenureChurned(avgTenureChurned != null ? BigDecimal.valueOf(avgTenureChurned).setScale(1, RoundingMode.HALF_UP).doubleValue() : 0.0);

        Double avgTenureRetained = customerRepository.getAvgTenureRetained();
        stats.setAvgTenureRetained(avgTenureRetained != null ? BigDecimal.valueOf(avgTenureRetained).setScale(1, RoundingMode.HALF_UP).doubleValue() : 0.0);

        // Contract Stats
        List<Object[]> contractRows = customerRepository.getChurnByContractType();
        stats.setContractStats(mapCategoryStats(contractRows));

        // Payment Method Stats
        List<Object[]> paymentRows = customerRepository.getChurnByPaymentMethod();
        stats.setPaymentStats(mapCategoryStats(paymentRows));

        // Internet Service Stats
        List<Object[]> internetRows = customerRepository.getChurnByInternetService();
        stats.setInternetStats(mapCategoryStats(internetRows));

        return stats;
    }

    private List<CategoryChurnDto> mapCategoryStats(List<Object[]> rows) {
        List<CategoryChurnDto> list = new ArrayList<>();
        if (rows != null) {
            for (Object[] row : rows) {
                String category = row[0] != null ? row[0].toString() : "Unknown";
                long totalCount = row[1] != null ? ((Number) row[1]).longValue() : 0L;
                long churnedCount = row[2] != null ? ((Number) row[2]).longValue() : 0L;
                list.add(new CategoryChurnDto(category, totalCount, churnedCount));
            }
        }
        return list;
    }

    @Override
    public List<Customer> getHighMonthlyChargesLowTenure() {
        return customerRepository.findHighMonthlyChargesLowTenure();
    }

    @Override
    public List<Customer> getNoTechSupportChurned() {
        return customerRepository.findNoTechSupportChurned();
    }

    @Override
    public List<Customer> getMonthlyChargesAboveAverage() {
        return customerRepository.findMonthlyChargesAboveAverage();
    }

    @Override
    public List<Customer> getTotalChargesAboveAverage() {
        return customerRepository.findTotalChargesAboveAverage();
    }

    @Override
    public List<Customer> getTop5HighestMonthlyCharges() {
        return customerRepository.findTop5ByOrderByMonthlyChargesDesc();
    }

    @Override
    public List<Customer> getLowSatisfactionCustomers() {
        return customerRepository.findCustomersWithLowSatisfaction();
    }

    @Override
    public List<Customer> getContactedSupportAndChurned() {
        return customerRepository.findContactedSupportAndChurned();
    }

    @Override
    public List<Customer> getCustomersWithMultipleInteractions() {
        return customerRepository.findCustomersWithMultipleInteractions();
    }
}
