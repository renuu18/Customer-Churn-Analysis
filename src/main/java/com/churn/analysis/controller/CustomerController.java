package com.churn.analysis.controller;

import com.churn.analysis.dto.CustomerDto;
import com.churn.analysis.entity.Customer;
import com.churn.analysis.exception.DuplicateEmailException;
import com.churn.analysis.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping
    public String listCustomers(
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "churnStatus", required = false) String churnStatus,
            @RequestParam(value = "contractType", required = false) String contractType,
            Model model) {

        List<Customer> customers = customerService.searchAndFilter(search, churnStatus, contractType);

        model.addAttribute("customers", customers);
        model.addAttribute("search", search);
        model.addAttribute("churnStatus", churnStatus);
        model.addAttribute("contractType", contractType);
        model.addAttribute("totalCount", customers.size());
        model.addAttribute("activePage", "customers");

        return "customer-list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        if (!model.containsAttribute("customer")) {
            model.addAttribute("customer", new CustomerDto());
        }
        model.addAttribute("isEdit", false);
        model.addAttribute("activePage", "add-customer");
        return "customer-form";
    }

    @PostMapping
    public String saveCustomer(
            @Valid @ModelAttribute("customer") CustomerDto customerDto,
            BindingResult result,
            RedirectAttributes redirectAttributes,
            Model model) {

        if (result.hasErrors()) {
            model.addAttribute("isEdit", false);
            model.addAttribute("activePage", "add-customer");
            return "customer-form";
        }

        try {
            customerService.saveCustomer(customerDto);
            redirectAttributes.addFlashAttribute("successMessage", 
                    "Customer '" + customerDto.getCustomerName() + "' was successfully added!");
            return "redirect:/customers";
        } catch (DuplicateEmailException ex) {
            result.rejectValue("email", "error.customer", ex.getMessage());
            model.addAttribute("isEdit", false);
            model.addAttribute("activePage", "add-customer");
            return "customer-form";
        }
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable("id") Integer id, Model model) {
        CustomerDto dto = customerService.getCustomerDtoById(id);
        model.addAttribute("customer", dto);
        model.addAttribute("isEdit", true);
        model.addAttribute("activePage", "customers");
        return "customer-form";
    }

    @PostMapping("/{id}")
    public String updateCustomer(
            @PathVariable("id") Integer id,
            @Valid @ModelAttribute("customer") CustomerDto customerDto,
            BindingResult result,
            RedirectAttributes redirectAttributes,
            Model model) {

        if (result.hasErrors()) {
            model.addAttribute("isEdit", true);
            model.addAttribute("activePage", "customers");
            return "customer-form";
        }

        try {
            customerService.updateCustomer(id, customerDto);
            redirectAttributes.addFlashAttribute("successMessage", 
                    "Customer ID " + id + " was successfully updated!");
            return "redirect:/customers/" + id;
        } catch (DuplicateEmailException ex) {
            result.rejectValue("email", "error.customer", ex.getMessage());
            model.addAttribute("isEdit", true);
            model.addAttribute("activePage", "customers");
            return "customer-form";
        }
    }

    @GetMapping("/{id}")
    public String viewCustomerDetails(@PathVariable("id") Integer id, Model model) {
        Customer customer = customerService.getCustomerById(id);
        model.addAttribute("customer", customer);
        model.addAttribute("activePage", "customers");
        return "customer-details";
    }

    @GetMapping("/delete/{id}")
    public String deleteCustomer(@PathVariable("id") Integer id, RedirectAttributes redirectAttributes) {
        customerService.deleteCustomer(id);
        redirectAttributes.addFlashAttribute("successMessage", "Customer ID " + id + " was successfully deleted.");
        return "redirect:/customers";
    }

    @GetMapping("/churned")
    public String listChurnedCustomers(Model model) {
        List<Customer> churned = customerService.getChurnedCustomers();
        model.addAttribute("customers", churned);
        model.addAttribute("churnStatus", "Yes");
        model.addAttribute("totalCount", churned.size());
        model.addAttribute("pageTitle", "Churned Customers");
        model.addAttribute("activePage", "churned");
        return "customer-list";
    }

    @GetMapping("/high-risk")
    public String listHighRiskCustomers(Model model) {
        List<Customer> highRisk = customerService.getHighRiskCustomers();
        model.addAttribute("customers", highRisk);
        model.addAttribute("totalCount", highRisk.size());
        model.addAttribute("activePage", "high-risk");
        return "high-risk";
    }

    @PostMapping("/{id}/feedback")
    public String addCustomerFeedback(
            @PathVariable("id") Integer id,
            @RequestParam("satisfactionScore") Integer satisfactionScore,
            @RequestParam("feedbackText") String feedbackText,
            RedirectAttributes redirectAttributes) {

        customerService.addFeedback(id, satisfactionScore, feedbackText);
        redirectAttributes.addFlashAttribute("successMessage", "Feedback successfully recorded!");
        return "redirect:/customers/" + id;
    }

    @PostMapping("/{id}/interaction")
    public String addCustomerInteraction(
            @PathVariable("id") Integer id,
            @RequestParam("interactionType") String interactionType,
            @RequestParam("resolutionStatus") String resolutionStatus,
            @RequestParam("notes") String notes,
            RedirectAttributes redirectAttributes) {

        customerService.addInteraction(id, interactionType, resolutionStatus, notes);
        redirectAttributes.addFlashAttribute("successMessage", "Interaction log successfully added!");
        return "redirect:/customers/" + id;
    }
}
