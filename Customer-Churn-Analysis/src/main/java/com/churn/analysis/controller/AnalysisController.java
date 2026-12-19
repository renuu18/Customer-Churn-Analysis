package com.churn.analysis.controller;

import com.churn.analysis.dto.DashboardStatsDto;
import com.churn.analysis.service.AnalysisService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AnalysisController {

    private final AnalysisService analysisService;

    public AnalysisController(AnalysisService analysisService) {
        this.analysisService = analysisService;
    }

    @GetMapping("/analysis")
    public String viewChurnAnalysis(Model model) {
        DashboardStatsDto stats = analysisService.getDashboardStatistics();

        model.addAttribute("stats", stats);
        model.addAttribute("highMonthlyLowTenure", analysisService.getHighMonthlyChargesLowTenure());
        model.addAttribute("noTechSupportChurned", analysisService.getNoTechSupportChurned());
        model.addAttribute("monthlyAboveAverage", analysisService.getMonthlyChargesAboveAverage());
        model.addAttribute("totalAboveAverage", analysisService.getTotalChargesAboveAverage());
        model.addAttribute("top5Charges", analysisService.getTop5HighestMonthlyCharges());
        model.addAttribute("lowSatisfaction", analysisService.getLowSatisfactionCustomers());
        model.addAttribute("supportContactedChurned", analysisService.getContactedSupportAndChurned());
        model.addAttribute("multipleInteractions", analysisService.getCustomersWithMultipleInteractions());
        model.addAttribute("activePage", "analysis");

        return "churn-analysis";
    }
}
