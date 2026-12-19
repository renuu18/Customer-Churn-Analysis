package com.churn.analysis.controller;

import com.churn.analysis.dto.DashboardStatsDto;
import com.churn.analysis.entity.Customer;
import com.churn.analysis.service.AnalysisService;
import com.churn.analysis.service.CustomerService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class DashboardController {

    private final CustomerService customerService;
    private final AnalysisService analysisService;

    public DashboardController(CustomerService customerService, AnalysisService analysisService) {
        this.customerService = customerService;
        this.analysisService = analysisService;
    }

    @GetMapping({"/", "/dashboard"})
    public String viewDashboard(Model model) {
        DashboardStatsDto stats = analysisService.getDashboardStatistics();
        List<Customer> highRiskCustomers = customerService.getHighRiskCustomers();
        List<Customer> allCustomers = customerService.getAllCustomers();

        model.addAttribute("stats", stats);
        model.addAttribute("highRiskCustomers", highRiskCustomers);
        model.addAttribute("recentCustomers", allCustomers.size() > 8 ? allCustomers.subList(0, 8) : allCustomers);
        model.addAttribute("activePage", "dashboard");

        return "dashboard";
    }
}
