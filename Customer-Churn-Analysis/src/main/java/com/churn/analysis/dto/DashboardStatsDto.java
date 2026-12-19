package com.churn.analysis.dto;

import java.util.ArrayList;
import java.util.List;

public class DashboardStatsDto {

    private long totalCustomers;
    private long churnedCustomers;
    private long nonChurnedCustomers;
    private double churnPercentage;
    private long highRiskCustomers;
    private double avgMonthlyChargesChurned;
    private double avgMonthlyChargesRetained;
    private double avgTenureChurned;
    private double avgTenureRetained;

    private List<CategoryChurnDto> contractStats = new ArrayList<>();
    private List<CategoryChurnDto> paymentStats = new ArrayList<>();
    private List<CategoryChurnDto> internetStats = new ArrayList<>();

    public DashboardStatsDto() {
    }

    public long getTotalCustomers() {
        return totalCustomers;
    }

    public void setTotalCustomers(long totalCustomers) {
        this.totalCustomers = totalCustomers;
    }

    public long getChurnedCustomers() {
        return churnedCustomers;
    }

    public void setChurnedCustomers(long churnedCustomers) {
        this.churnedCustomers = churnedCustomers;
    }

    public long getNonChurnedCustomers() {
        return nonChurnedCustomers;
    }

    public void setNonChurnedCustomers(long nonChurnedCustomers) {
        this.nonChurnedCustomers = nonChurnedCustomers;
    }

    public double getChurnPercentage() {
        return churnPercentage;
    }

    public void setChurnPercentage(double churnPercentage) {
        this.churnPercentage = churnPercentage;
    }

    public long getHighRiskCustomers() {
        return highRiskCustomers;
    }

    public void setHighRiskCustomers(long highRiskCustomers) {
        this.highRiskCustomers = highRiskCustomers;
    }

    public double getAvgMonthlyChargesChurned() {
        return avgMonthlyChargesChurned;
    }

    public void setAvgMonthlyChargesChurned(double avgMonthlyChargesChurned) {
        this.avgMonthlyChargesChurned = avgMonthlyChargesChurned;
    }

    public double getAvgMonthlyChargesRetained() {
        return avgMonthlyChargesRetained;
    }

    public void setAvgMonthlyChargesRetained(double avgMonthlyChargesRetained) {
        this.avgMonthlyChargesRetained = avgMonthlyChargesRetained;
    }

    public double getAvgTenureChurned() {
        return avgTenureChurned;
    }

    public void setAvgTenureChurned(double avgTenureChurned) {
        this.avgTenureChurned = avgTenureChurned;
    }

    public double getAvgTenureRetained() {
        return avgTenureRetained;
    }

    public void setAvgTenureRetained(double avgTenureRetained) {
        this.avgTenureRetained = avgTenureRetained;
    }

    public List<CategoryChurnDto> getContractStats() {
        return contractStats;
    }

    public void setContractStats(List<CategoryChurnDto> contractStats) {
        this.contractStats = contractStats;
    }

    public List<CategoryChurnDto> getPaymentStats() {
        return paymentStats;
    }

    public void setPaymentStats(List<CategoryChurnDto> paymentStats) {
        this.paymentStats = paymentStats;
    }

    public List<CategoryChurnDto> getInternetStats() {
        return internetStats;
    }

    public void setInternetStats(List<CategoryChurnDto> internetStats) {
        this.internetStats = internetStats;
    }
}
