package com.churn.analysis.config;

import com.churn.analysis.entity.Customer;
import com.churn.analysis.entity.CustomerFeedback;
import com.churn.analysis.entity.CustomerInteraction;
import com.churn.analysis.repository.CustomerFeedbackRepository;
import com.churn.analysis.repository.CustomerInteractionRepository;
import com.churn.analysis.repository.CustomerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Initializes realistic sample records on application startup if database is empty.
 * Ensures the system is instantly demonstrable out-of-the-box.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    private final CustomerRepository customerRepository;
    private final CustomerFeedbackRepository feedbackRepository;
    private final CustomerInteractionRepository interactionRepository;

    public DataInitializer(CustomerRepository customerRepository,
                           CustomerFeedbackRepository feedbackRepository,
                           CustomerInteractionRepository interactionRepository) {
        this.customerRepository = customerRepository;
        this.feedbackRepository = feedbackRepository;
        this.interactionRepository = interactionRepository;
    }

    @Override
    public void run(String... args) {
        if (customerRepository.count() > 0) {
            logger.info("Database already contains {} customer records. Skipping initial seeding.", customerRepository.count());
            return;
        }

        logger.info("Database is empty. Seeding 30 realistic customer records, feedback, and interactions...");

        List<Customer> customers = new ArrayList<>();
        customers.add(new Customer("Aarav Sharma", "aarav.sharma@example.com", "Male", 29, 4, "Month-to-Month", new BigDecimal("85.50"), new BigDecimal("342.00"), "Electronic Check", "Fiber Optic", "No", "No", "Yes", LocalDate.parse("2023-11-15")));
        customers.add(new Customer("Priya Patel", "priya.patel@example.com", "Female", 42, 36, "One-Year", new BigDecimal("64.20"), new BigDecimal("2311.20"), "Credit Card", "DSL", "Yes", "Yes", "No", LocalDate.parse("2021-03-10")));
        customers.add(new Customer("Rohan Verma", "rohan.verma@example.com", "Male", 31, 2, "Month-to-Month", new BigDecimal("94.80"), new BigDecimal("189.60"), "Electronic Check", "Fiber Optic", "No", "No", "Yes", LocalDate.parse("2024-01-20")));
        customers.add(new Customer("Ananya Iyer", "ananya.iyer@example.com", "Female", 58, 62, "Two-Year", new BigDecimal("105.40"), new BigDecimal("6534.80"), "Bank Transfer", "Fiber Optic", "Yes", "Yes", "No", LocalDate.parse("2019-01-14")));
        customers.add(new Customer("Vikram Malhotra", "vikram.m@example.com", "Male", 38, 8, "Month-to-Month", new BigDecimal("79.10"), new BigDecimal("632.80"), "Electronic Check", "Fiber Optic", "No", "Yes", "Yes", LocalDate.parse("2023-07-05")));
        customers.add(new Customer("Sneha Kulkarni", "sneha.k@example.com", "Female", 24, 18, "One-Year", new BigDecimal("45.30"), new BigDecimal("815.40"), "Mailed Check", "DSL", "Yes", "No", "No", LocalDate.parse("2022-09-18")));
        customers.add(new Customer("Aditya Joshi", "aditya.j@example.com", "Male", 45, 6, "Month-to-Month", new BigDecimal("89.90"), new BigDecimal("539.40"), "Electronic Check", "Fiber Optic", "No", "No", "Yes", LocalDate.parse("2023-09-12")));
        customers.add(new Customer("Kavita Nair", "kavita.nair@example.com", "Female", 36, 48, "Two-Year", new BigDecimal("59.80"), new BigDecimal("2870.40"), "Credit Card", "DSL", "Yes", "Yes", "No", LocalDate.parse("2020-04-22")));
        customers.add(new Customer("Rahul Deshmukh", "rahul.d@example.com", "Male", 52, 1, "Month-to-Month", new BigDecimal("70.50"), new BigDecimal("70.50"), "Electronic Check", "Fiber Optic", "No", "No", "Yes", LocalDate.parse("2024-02-01")));
        customers.add(new Customer("Pooja Bhatt", "pooja.b@example.com", "Female", 27, 24, "One-Year", new BigDecimal("92.40"), new BigDecimal("2217.60"), "Bank Transfer", "Fiber Optic", "Yes", "No", "No", LocalDate.parse("2022-04-11")));
        customers.add(new Customer("Kunal Kapoor", "kunal.k@example.com", "Male", 34, 5, "Month-to-Month", new BigDecimal("88.20"), new BigDecimal("441.00"), "Electronic Check", "Fiber Optic", "No", "No", "Yes", LocalDate.parse("2023-10-08")));
        customers.add(new Customer("Meera Sen", "meera.sen@example.com", "Female", 63, 70, "Two-Year", new BigDecimal("25.40"), new BigDecimal("1778.00"), "Bank Transfer", "No Internet", "No Internet", "No Internet", "No", LocalDate.parse("2018-05-19")));
        customers.add(new Customer("Siddharth Rao", "siddharth.r@example.com", "Male", 41, 14, "Month-to-Month", new BigDecimal("99.75"), new BigDecimal("1396.50"), "Credit Card", "Fiber Optic", "No", "Yes", "Yes", LocalDate.parse("2023-01-25")));
        customers.add(new Customer("Divya Menon", "divya.menon@example.com", "Female", 30, 28, "One-Year", new BigDecimal("74.60"), new BigDecimal("2088.80"), "Bank Transfer", "DSL", "Yes", "Yes", "No", LocalDate.parse("2021-11-03")));
        customers.add(new Customer("Gaurav Singhania", "gaurav.s@example.com", "Male", 49, 3, "Month-to-Month", new BigDecimal("82.00"), new BigDecimal("246.00"), "Electronic Check", "Fiber Optic", "No", "No", "Yes", LocalDate.parse("2023-12-10")));
        customers.add(new Customer("Ishita Roy", "ishita.roy@example.com", "Female", 22, 12, "Month-to-Month", new BigDecimal("68.30"), new BigDecimal("819.60"), "Credit Card", "DSL", "No", "No", "No", LocalDate.parse("2023-03-14")));
        customers.add(new Customer("Manish Tiwari", "manish.t@example.com", "Male", 55, 54, "Two-Year", new BigDecimal("110.20"), new BigDecimal("5950.80"), "Credit Card", "Fiber Optic", "Yes", "Yes", "No", LocalDate.parse("2019-09-01")));
        customers.add(new Customer("Neha Agarwal", "neha.a@example.com", "Female", 28, 7, "Month-to-Month", new BigDecimal("84.10"), new BigDecimal("588.70"), "Electronic Check", "Fiber Optic", "No", "No", "Yes", LocalDate.parse("2023-08-16")));
        customers.add(new Customer("Rajesh Khanna", "rajesh.k@example.com", "Male", 67, 45, "One-Year", new BigDecimal("20.10"), new BigDecimal("904.50"), "Mailed Check", "No Internet", "No Internet", "No Internet", "No", LocalDate.parse("2020-07-29")));
        customers.add(new Customer("Tanvi Saxena", "tanvi.s@example.com", "Female", 33, 9, "Month-to-Month", new BigDecimal("91.00"), new BigDecimal("819.00"), "Electronic Check", "Fiber Optic", "No", "Yes", "Yes", LocalDate.parse("2023-06-22")));
        customers.add(new Customer("Arjun Nambiar", "arjun.n@example.com", "Male", 37, 30, "One-Year", new BigDecimal("55.60"), new BigDecimal("1668.00"), "Bank Transfer", "DSL", "Yes", "No", "No", LocalDate.parse("2021-09-05")));
        customers.add(new Customer("Ritu Chauhan", "ritu.c@example.com", "Female", 26, 3, "Month-to-Month", new BigDecimal("76.40"), new BigDecimal("229.20"), "Electronic Check", "Fiber Optic", "No", "No", "Yes", LocalDate.parse("2024-01-05")));
        customers.add(new Customer("Deepak Chawla", "deepak.c@example.com", "Male", 46, 60, "Two-Year", new BigDecimal("102.50"), new BigDecimal("6150.00"), "Credit Card", "Fiber Optic", "Yes", "Yes", "No", LocalDate.parse("2019-03-30")));
        customers.add(new Customer("Swati Pandey", "swati.p@example.com", "Female", 35, 11, "Month-to-Month", new BigDecimal("87.30"), new BigDecimal("960.30"), "Electronic Check", "Fiber Optic", "No", "No", "Yes", LocalDate.parse("2023-04-18")));
        customers.add(new Customer("Karthik Raman", "karthik.r@example.com", "Male", 23, 16, "One-Year", new BigDecimal("48.70"), new BigDecimal("779.20"), "Mailed Check", "DSL", "Yes", "No", "No", LocalDate.parse("2022-11-20")));
        customers.add(new Customer("Shreya Ghosh", "shreya.g@example.com", "Female", 40, 50, "Two-Year", new BigDecimal("114.90"), new BigDecimal("5745.00"), "Credit Card", "Fiber Optic", "Yes", "Yes", "No", LocalDate.parse("2020-02-14")));
        customers.add(new Customer("Harish Pillai", "harish.p@example.com", "Male", 59, 21, "One-Year", new BigDecimal("62.80"), new BigDecimal("1318.80"), "Bank Transfer", "DSL", "No", "Yes", "No", LocalDate.parse("2022-07-09")));
        customers.add(new Customer("Alok Sinha", "alok.sinha@example.com", "Male", 32, 2, "Month-to-Month", new BigDecimal("90.15"), new BigDecimal("180.30"), "Electronic Check", "Fiber Optic", "No", "No", "Yes", LocalDate.parse("2024-01-28")));
        customers.add(new Customer("Sunita Yadav", "sunita.y@example.com", "Female", 48, 65, "Two-Year", new BigDecimal("19.80"), new BigDecimal("1287.00"), "Mailed Check", "No Internet", "No Internet", "No Internet", "No", LocalDate.parse("2018-10-12")));
        customers.add(new Customer("Naveen Bansal", "naveen.b@example.com", "Male", 39, 33, "One-Year", new BigDecimal("81.30"), new BigDecimal("2682.90"), "Credit Card", "DSL", "Yes", "Yes", "No", LocalDate.parse("2021-06-15")));

        List<Customer> savedCustomers = customerRepository.saveAll(customers);

        // Feedback sample seeding
        List<CustomerFeedback> feedbacks = new ArrayList<>();
        feedbacks.add(new CustomerFeedback(savedCustomers.get(0), 2, "Frequent fiber disconnections during working hours.", LocalDate.parse("2023-12-05")));
        feedbacks.add(new CustomerFeedback(savedCustomers.get(1), 4, "Service is reliable, support team responded quickly.", LocalDate.parse("2023-08-14")));
        feedbacks.add(new CustomerFeedback(savedCustomers.get(2), 1, "Extremely high monthly bill without prior notification.", LocalDate.parse("2024-02-02")));
        feedbacks.add(new CustomerFeedback(savedCustomers.get(3), 5, "Exceptional gigabit speed and wonderful tech support!", LocalDate.parse("2023-11-20")));
        feedbacks.add(new CustomerFeedback(savedCustomers.get(4), 2, "Billing charges were not clear and tech support was unavailable.", LocalDate.parse("2023-08-10")));
        feedbacks.add(new CustomerFeedback(savedCustomers.get(6), 1, "Long hold times on support calls and unresolved outage.", LocalDate.parse("2023-10-01")));
        feedbacks.add(new CustomerFeedback(savedCustomers.get(7), 5, "Consistently smooth connectivity for remote office.", LocalDate.parse("2023-09-17")));
        feedbacks.add(new CustomerFeedback(savedCustomers.get(8), 2, "Router setup took three visits, very disappointed.", LocalDate.parse("2024-02-10")));
        feedbacks.add(new CustomerFeedback(savedCustomers.get(10), 1, "Poor network latency for online gaming, unsubscribed.", LocalDate.parse("2023-11-01")));
        feedbacks.add(new CustomerFeedback(savedCustomers.get(14), 1, "Repeated drops in fiber connection, no resolution provided.", LocalDate.parse("2024-01-02")));
        feedbackRepository.saveAll(feedbacks);

        // Interactions sample seeding
        List<CustomerInteraction> interactions = new ArrayList<>();
        interactions.add(new CustomerInteraction(savedCustomers.get(0), "Technical Support", LocalDate.parse("2023-11-28"), "Escalated", "Customer reported fiber signal attenuation issue."));
        interactions.add(new CustomerInteraction(savedCustomers.get(0), "Service Cancellation", LocalDate.parse("2023-12-10"), "Closed", "Customer decided to churn due to recurring outages."));
        interactions.add(new CustomerInteraction(savedCustomers.get(1), "Billing Inquiry", LocalDate.parse("2023-08-10"), "Resolved", "Clarified annual discount renewal policy."));
        interactions.add(new CustomerInteraction(savedCustomers.get(2), "Billing Inquiry", LocalDate.parse("2024-01-25"), "Pending", "Customer disputed high data addon charges."));
        interactions.add(new CustomerInteraction(savedCustomers.get(2), "Service Cancellation", LocalDate.parse("2024-02-05"), "Closed", "Customer cancelled subscription due to pricing."));
        interactions.add(new CustomerInteraction(savedCustomers.get(4), "Technical Support", LocalDate.parse("2023-07-25"), "Pending", "Reported intermittent WiFi signal on ONT."));
        interactions.add(new CustomerInteraction(savedCustomers.get(4), "Service Cancellation", LocalDate.parse("2023-08-15"), "Closed", "Churned after unresolved WiFi equipment trouble."));
        interactions.add(new CustomerInteraction(savedCustomers.get(6), "Complaint", LocalDate.parse("2023-09-20"), "Escalated", "Customer lodged formal complaint on speed throttles."));
        interactions.add(new CustomerInteraction(savedCustomers.get(6), "Service Cancellation", LocalDate.parse("2023-10-05"), "Closed", "Customer ported connection to alternate provider."));
        interactions.add(new CustomerInteraction(savedCustomers.get(8), "Technical Support", LocalDate.parse("2024-02-05"), "Pending", "Reported red optical alarm light on modem."));
        interactions.add(new CustomerInteraction(savedCustomers.get(8), "Service Cancellation", LocalDate.parse("2024-02-12"), "Closed", "Customer churned within first month."));
        interactionRepository.saveAll(interactions);

        logger.info("Successfully seeded 30 customers with associated feedback and interaction records.");
    }
}
