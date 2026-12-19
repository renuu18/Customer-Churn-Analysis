-- ============================================================================
-- DATABASE SCRIPT: CUSTOMER CHURN ANALYSIS SYSTEM
-- Database: customer_churn_db
-- Dialect: MySQL 8.0+
-- Author: Senior Java Full Stack Developer & Database Architect
-- ============================================================================

-- ----------------------------------------------------------------------------
-- 1. DATABASE CREATION AND INITIALIZATION
-- ----------------------------------------------------------------------------
DROP DATABASE IF EXISTS customer_churn_db;
CREATE DATABASE customer_churn_db 
    CHARACTER SET utf8mb4 
    COLLATE utf8mb4_unicode_ci;

USE customer_churn_db;

-- ----------------------------------------------------------------------------
-- 2. TABLE DEFINITIONS WITH CONSTRAINTS AND INDEXES
-- ----------------------------------------------------------------------------

-- Table 1: Customers
DROP TABLE IF EXISTS customer_feedback;
DROP TABLE IF EXISTS customer_interactions;
DROP TABLE IF EXISTS customer_churn_log;
DROP TABLE IF EXISTS customers;

CREATE TABLE customers (
    customer_id INT AUTO_INCREMENT PRIMARY KEY,
    customer_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    gender VARCHAR(10) NOT NULL,
    age INT NOT NULL,
    tenure_months INT NOT NULL,
    contract_type VARCHAR(30) NOT NULL,
    monthly_charges DECIMAL(10, 2) NOT NULL,
    total_charges DECIMAL(10, 2) NOT NULL,
    payment_method VARCHAR(50) NOT NULL,
    internet_service VARCHAR(30) NOT NULL,
    tech_support VARCHAR(15) NOT NULL,
    online_security VARCHAR(15) NOT NULL,
    churn_status VARCHAR(10) NOT NULL,
    join_date DATE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    -- CHECK Constraints for Data Integrity
    CONSTRAINT chk_gender CHECK (gender IN ('Male', 'Female', 'Other')),
    CONSTRAINT chk_age CHECK (age >= 18 AND age <= 120),
    CONSTRAINT chk_tenure CHECK (tenure_months >= 0),
    CONSTRAINT chk_contract CHECK (contract_type IN ('Month-to-Month', 'One-Year', 'Two-Year')),
    CONSTRAINT chk_monthly_charges CHECK (monthly_charges >= 0),
    CONSTRAINT chk_total_charges CHECK (total_charges >= 0),
    CONSTRAINT chk_payment_method CHECK (payment_method IN ('Electronic Check', 'Mailed Check', 'Bank Transfer', 'Credit Card')),
    CONSTRAINT chk_internet_service CHECK (internet_service IN ('Fiber Optic', 'DSL', 'No Internet')),
    CONSTRAINT chk_tech_support CHECK (tech_support IN ('Yes', 'No', 'No Internet')),
    CONSTRAINT chk_online_security CHECK (online_security IN ('Yes', 'No', 'No Internet')),
    CONSTRAINT chk_churn_status CHECK (churn_status IN ('Yes', 'No'))
);

-- Table 2: Customer Feedback
CREATE TABLE customer_feedback (
    feedback_id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT NOT NULL,
    satisfaction_score INT NOT NULL,
    feedback_text TEXT,
    feedback_date DATE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT chk_satisfaction_score CHECK (satisfaction_score BETWEEN 1 AND 5),
    CONSTRAINT fk_feedback_customer FOREIGN KEY (customer_id) 
        REFERENCES customers(customer_id) 
        ON DELETE CASCADE 
        ON UPDATE CASCADE
);

-- Table 3: Customer Interactions
CREATE TABLE customer_interactions (
    interaction_id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT NOT NULL,
    interaction_type VARCHAR(50) NOT NULL,
    interaction_date DATE NOT NULL,
    resolution_status VARCHAR(30) NOT NULL,
    notes VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT chk_interaction_type CHECK (interaction_type IN ('Technical Support', 'Billing Inquiry', 'Service Cancellation', 'Complaint', 'General Query')),
    CONSTRAINT chk_resolution_status CHECK (resolution_status IN ('Resolved', 'Pending', 'Escalated', 'Closed')),
    CONSTRAINT fk_interaction_customer FOREIGN KEY (customer_id) 
        REFERENCES customers(customer_id) 
        ON DELETE CASCADE 
        ON UPDATE CASCADE
);

-- Table 4: Audit Log Table for Triggers
CREATE TABLE customer_churn_log (
    log_id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT NOT NULL,
    customer_name VARCHAR(100),
    old_churn_status VARCHAR(10),
    new_churn_status VARCHAR(10),
    change_reason VARCHAR(255),
    logged_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Performance Indexes
CREATE INDEX idx_customers_churn_status ON customers(churn_status);
CREATE INDEX idx_customers_contract_type ON customers(contract_type);
CREATE INDEX idx_customers_payment_method ON customers(payment_method);
CREATE INDEX idx_customers_monthly_charges ON customers(monthly_charges);
CREATE INDEX idx_customers_tenure ON customers(tenure_months);
CREATE INDEX idx_feedback_customer_id ON customer_feedback(customer_id);
CREATE INDEX idx_interactions_customer_id ON customer_interactions(customer_id);

-- ----------------------------------------------------------------------------
-- 3. TRIGGERS
-- ----------------------------------------------------------------------------

-- Trigger 1: Before Insert - Automatically Calculate Total Charges
DELIMITER $$
CREATE TRIGGER trg_before_customer_insert
BEFORE INSERT ON customers
FOR EACH ROW
BEGIN
    IF NEW.total_charges IS NULL OR NEW.total_charges = 0 THEN
        SET NEW.total_charges = ROUND(NEW.monthly_charges * GREATEST(NEW.tenure_months, 1), 2);
    END IF;
END$$

-- Trigger 2: After Update - Log Customer Churn Status Transition
CREATE TRIGGER trg_after_customer_churn_update
AFTER UPDATE ON customers
FOR EACH ROW
BEGIN
    IF OLD.churn_status <> NEW.churn_status THEN
        INSERT INTO customer_churn_log (customer_id, customer_name, old_churn_status, new_churn_status, change_reason)
        VALUES (
            NEW.customer_id, 
            NEW.customer_name, 
            OLD.churn_status, 
            NEW.churn_status, 
            CONCAT('Status changed from ', OLD.churn_status, ' to ', NEW.churn_status)
        );
    END IF;
END$$
DELIMITER ;

-- ----------------------------------------------------------------------------
-- 4. VIEWS
-- ----------------------------------------------------------------------------

-- View 1: Customer Churn Summary with Risk Level Classification (CASE)
CREATE OR REPLACE VIEW customer_churn_summary AS
SELECT 
    c.customer_id,
    c.customer_name,
    c.tenure_months,
    c.contract_type,
    c.monthly_charges,
    c.total_charges,
    c.payment_method,
    c.churn_status,
    CASE 
        WHEN c.churn_status = 'Yes' THEN 'Churned'
        WHEN c.contract_type = 'Month-to-Month' AND c.tenure_months <= 12 AND c.monthly_charges >= 70 THEN 'High Risk'
        WHEN c.contract_type = 'Month-to-Month' OR c.monthly_charges >= 75 OR c.tech_support = 'No' THEN 'Medium Risk'
        ELSE 'Low Risk'
    END AS risk_level
FROM customers c;

-- View 2: High-Level Churn Statistics
CREATE OR REPLACE VIEW churn_statistics AS
SELECT 
    COUNT(*) AS total_customers,
    SUM(CASE WHEN churn_status = 'Yes' THEN 1 ELSE 0 END) AS churned_customers,
    SUM(CASE WHEN churn_status = 'No' THEN 1 ELSE 0 END) AS non_churned_customers,
    ROUND((SUM(CASE WHEN churn_status = 'Yes' THEN 1.0 ELSE 0 END) / COUNT(*)) * 100, 2) AS churn_percentage,
    ROUND(AVG(CASE WHEN churn_status = 'Yes' THEN monthly_charges ELSE NULL END), 2) AS avg_churned_monthly_charges,
    ROUND(AVG(CASE WHEN churn_status = 'No' THEN monthly_charges ELSE NULL END), 2) AS avg_retained_monthly_charges,
    ROUND(AVG(CASE WHEN churn_status = 'Yes' THEN tenure_months ELSE NULL END), 1) AS avg_churned_tenure,
    ROUND(AVG(CASE WHEN churn_status = 'No' THEN tenure_months ELSE NULL END), 1) AS avg_retained_tenure
FROM customers;

-- ----------------------------------------------------------------------------
-- 5. STORED PROCEDURES
-- ----------------------------------------------------------------------------
DELIMITER $$

-- Stored Procedure 1: Get Customer Churn Details by ID
CREATE PROCEDURE sp_get_customer_churn_details(IN p_customer_id INT)
BEGIN
    SELECT 
        c.customer_id,
        c.customer_name,
        c.email,
        c.gender,
        c.age,
        c.tenure_months,
        c.contract_type,
        c.monthly_charges,
        c.total_charges,
        c.payment_method,
        c.internet_service,
        c.tech_support,
        c.online_security,
        c.churn_status,
        c.join_date,
        CASE 
            WHEN c.churn_status = 'Yes' THEN 'Churned'
            WHEN c.contract_type = 'Month-to-Month' AND c.tenure_months <= 12 AND c.monthly_charges >= 70 THEN 'High Risk'
            WHEN c.contract_type = 'Month-to-Month' OR c.monthly_charges >= 75 THEN 'Medium Risk'
            ELSE 'Low Risk'
        END AS risk_level,
        (SELECT AVG(f.satisfaction_score) FROM customer_feedback f WHERE f.customer_id = c.customer_id) AS avg_satisfaction,
        (SELECT COUNT(*) FROM customer_interactions i WHERE i.customer_id = c.customer_id) AS total_interactions
    FROM customers c
    WHERE c.customer_id = p_customer_id;
END$$

-- Stored Procedure 2: Get All Churned Customers with Tenure and Charges
CREATE PROCEDURE sp_get_all_churned_customers()
BEGIN
    SELECT 
        customer_id,
        customer_name,
        email,
        tenure_months,
        contract_type,
        monthly_charges,
        total_charges,
        payment_method,
        internet_service,
        tech_support,
        join_date
    FROM customers
    WHERE churn_status = 'Yes'
    ORDER BY monthly_charges DESC;
END$$

DELIMITER ;

-- ----------------------------------------------------------------------------
-- 6. REALISTIC SAMPLE DATA (30 Customer Records: Churned & Non-Churned)
-- ----------------------------------------------------------------------------

INSERT INTO customers (customer_id, customer_name, email, gender, age, tenure_months, contract_type, monthly_charges, total_charges, payment_method, internet_service, tech_support, online_security, churn_status, join_date) VALUES
(1, 'Aarav Sharma', 'aarav.sharma@example.com', 'Male', 29, 4, 'Month-to-Month', 85.50, 342.00, 'Electronic Check', 'Fiber Optic', 'No', 'No', 'Yes', '2023-11-15'),
(2, 'Priya Patel', 'priya.patel@example.com', 'Female', 42, 36, 'One-Year', 64.20, 2311.20, 'Credit Card', 'DSL', 'Yes', 'Yes', 'No', '2021-03-10'),
(3, 'Rohan Verma', 'rohan.verma@example.com', 'Male', 31, 2, 'Month-to-Month', 94.80, 189.60, 'Electronic Check', 'Fiber Optic', 'No', 'No', 'Yes', '2024-01-20'),
(4, 'Ananya Iyer', 'ananya.iyer@example.com', 'Female', 58, 62, 'Two-Year', 105.40, 6534.80, 'Bank Transfer', 'Fiber Optic', 'Yes', 'Yes', 'No', '2019-01-14'),
(5, 'Vikram Malhotra', 'vikram.m@example.com', 'Male', 38, 8, 'Month-to-Month', 79.10, 632.80, 'Electronic Check', 'Fiber Optic', 'No', 'Yes', 'Yes', '2023-07-05'),
(6, 'Sneha Kulkarni', 'sneha.k@example.com', 'Female', 24, 18, 'One-Year', 45.30, 815.40, 'Mailed Check', 'DSL', 'Yes', 'No', 'No', '2022-09-18'),
(7, 'Aditya Joshi', 'aditya.j@example.com', 'Male', 45, 6, 'Month-to-Month', 89.90, 539.40, 'Electronic Check', 'Fiber Optic', 'No', 'No', 'Yes', '2023-09-12'),
(8, 'Kavita Nair', 'kavita.nair@example.com', 'Female', 36, 48, 'Two-Year', 59.80, 2870.40, 'Credit Card', 'DSL', 'Yes', 'Yes', 'No', '2020-04-22'),
(9, 'Rahul Deshmukh', 'rahul.d@example.com', 'Male', 52, 1, 'Month-to-Month', 70.50, 70.50, 'Electronic Check', 'Fiber Optic', 'No', 'No', 'Yes', '2024-02-01'),
(10, 'Pooja Bhatt', 'pooja.b@example.com', 'Female', 27, 24, 'One-Year', 92.40, 2217.60, 'Bank Transfer', 'Fiber Optic', 'Yes', 'No', 'No', '2022-04-11'),
(11, 'Kunal Kapoor', 'kunal.k@example.com', 'Male', 34, 5, 'Month-to-Month', 88.20, 441.00, 'Electronic Check', 'Fiber Optic', 'No', 'No', 'Yes', '2023-10-08'),
(12, 'Meera Sen', 'meera.sen@example.com', 'Female', 63, 70, 'Two-Year', 25.40, 1778.00, 'Bank Transfer', 'No Internet', 'No Internet', 'No Internet', 'No', '2018-05-19'),
(13, 'Siddharth Rao', 'siddharth.r@example.com', 'Male', 41, 14, 'Month-to-Month', 99.75, 1396.50, 'Credit Card', 'Fiber Optic', 'No', 'Yes', 'Yes', '2023-01-25'),
(14, 'Divya Menon', 'divya.menon@example.com', 'Female', 30, 28, 'One-Year', 74.60, 2088.80, 'Bank Transfer', 'DSL', 'Yes', 'Yes', 'No', '2021-11-03'),
(15, 'Gaurav Singhania', 'gaurav.s@example.com', 'Male', 49, 3, 'Month-to-Month', 82.00, 246.00, 'Electronic Check', 'Fiber Optic', 'No', 'No', 'Yes', '2023-12-10'),
(16, 'Ishita Roy', 'ishita.roy@example.com', 'Female', 22, 12, 'Month-to-Month', 68.30, 819.60, 'Credit Card', 'DSL', 'No', 'No', 'No', '2023-03-14'),
(17, 'Manish Tiwari', 'manish.t@example.com', 'Male', 55, 54, 'Two-Year', 110.20, 5950.80, 'Credit Card', 'Fiber Optic', 'Yes', 'Yes', 'No', '2019-09-01'),
(18, 'Neha Agarwal', 'neha.a@example.com', 'Female', 28, 7, 'Month-to-Month', 84.10, 588.70, 'Electronic Check', 'Fiber Optic', 'No', 'No', 'Yes', '2023-08-16'),
(19, 'Rajesh Khanna', 'rajesh.k@example.com', 'Male', 67, 45, 'One-Year', 20.10, 904.50, 'Mailed Check', 'No Internet', 'No Internet', 'No Internet', 'No', '2020-07-29'),
(20, 'Tanvi Saxena', 'tanvi.s@example.com', 'Female', 33, 9, 'Month-to-Month', 91.00, 819.00, 'Electronic Check', 'Fiber Optic', 'No', 'Yes', 'Yes', '2023-06-22'),
(21, 'Arjun Nambiar', 'arjun.n@example.com', 'Male', 37, 30, 'One-Year', 55.60, 1668.00, 'Bank Transfer', 'DSL', 'Yes', 'No', 'No', '2021-09-05'),
(22, 'Ritu Chauhan', 'ritu.c@example.com', 'Female', 26, 3, 'Month-to-Month', 76.40, 229.20, 'Electronic Check', 'Fiber Optic', 'No', 'No', 'Yes', '2024-01-05'),
(23, 'Deepak Chawla', 'deepak.c@example.com', 'Male', 46, 60, 'Two-Year', 102.50, 6150.00, 'Credit Card', 'Fiber Optic', 'Yes', 'Yes', 'No', '2019-03-30'),
(24, 'Swati Pandey', 'swati.p@example.com', 'Female', 35, 11, 'Month-to-Month', 87.30, 960.30, 'Electronic Check', 'Fiber Optic', 'No', 'No', 'Yes', '2023-04-18'),
(25, 'Karthik Raman', 'karthik.r@example.com', 'Male', 23, 16, 'One-Year', 48.70, 779.20, 'Mailed Check', 'DSL', 'Yes', 'No', 'No', '2022-11-20'),
(26, 'Shreya Ghosh', 'shreya.g@example.com', 'Female', 40, 50, 'Two-Year', 114.90, 5745.00, 'Credit Card', 'Fiber Optic', 'Yes', 'Yes', 'No', '2020-02-14'),
(27, 'Harish Pillai', 'harish.p@example.com', 'Male', 59, 21, 'One-Year', 62.80, 1318.80, 'Bank Transfer', 'DSL', 'No', 'Yes', 'No', '2022-07-09'),
(28, 'Alok Sinha', 'alok.sinha@example.com', 'Male', 32, 2, 'Month-to-Month', 90.15, 180.30, 'Electronic Check', 'Fiber Optic', 'No', 'No', 'Yes', '2024-01-28'),
(29, 'Sunita Yadav', 'sunita.y@example.com', 'Female', 48, 65, 'Two-Year', 19.80, 1287.00, 'Mailed Check', 'No Internet', 'No Internet', 'No Internet', 'No', '2018-10-12'),
(30, 'Naveen Bansal', 'naveen.b@example.com', 'Male', 39, 33, 'One-Year', 81.30, 2682.90, 'Credit Card', 'DSL', 'Yes', 'Yes', 'No', '2021-06-15');

-- Insert Customer Feedback
INSERT INTO customer_feedback (feedback_id, customer_id, satisfaction_score, feedback_text, feedback_date) VALUES
(1, 1, 2, 'Frequent fiber disconnections during working hours.', '2023-12-05'),
(2, 2, 4, 'Service is reliable, support team responded quickly.', '2023-08-14'),
(3, 3, 1, 'Extremely high monthly bill without prior notification.', '2024-02-02'),
(4, 4, 5, 'Exceptional gigabit speed and wonderful tech support!', '2023-11-20'),
(5, 5, 2, 'Billing charges were not clear and tech support was unavailable.', '2023-08-10'),
(6, 6, 4, 'Affordable pricing for student needs, satisfied.', '2023-05-12'),
(7, 7, 1, 'Long hold times on support calls and unresolved outage.', '2023-10-01'),
(8, 8, 5, 'Consistently smooth connectivity for remote office.', '2023-09-17'),
(9, 9, 2, 'Router setup took three visits, very disappointed.', '2024-02-10'),
(10, 10, 4, 'Fast download speeds, satisfactory customer care.', '2023-07-22'),
(11, 11, 1, 'Poor network latency for online gaming, unsubscribed.', '2023-11-01'),
(12, 13, 2, 'Hidden fees added onto monthly invoice.', '2023-03-15'),
(13, 15, 1, 'Repeated drops in fiber connection, no resolution provided.', '2024-01-02'),
(14, 17, 5, 'Rock-solid network stability for 4 years.', '2023-10-11'),
(15, 18, 2, 'Customer care could not resolve DNS resolution errors.', '2023-09-02'),
(16, 20, 1, 'Very expensive compared to competing fiber ISPs.', '2023-07-15'),
(17, 22, 2, 'Installation was delayed and connection speed is poor.', '2024-01-19'),
(18, 24, 2, 'Customer service was unhelpful regarding refund.', '2023-05-30'),
(19, 26, 5, 'Top notch enterprise-grade performance and support.', '2023-12-01'),
(20, 28, 1, 'Disconnected within 2 months due to bad customer service.', '2024-02-15');

-- Insert Customer Interactions
INSERT INTO customer_interactions (interaction_id, customer_id, interaction_type, interaction_date, resolution_status, notes) VALUES
(1, 1, 'Technical Support', '2023-11-28', 'Escalated', 'Customer reported fiber signal attenuation issue.'),
(2, 1, 'Service Cancellation', '2023-12-10', 'Closed', 'Customer decided to churn due to recurring outages.'),
(3, 2, 'Billing Inquiry', '2023-08-10', 'Resolved', 'Clarified annual discount renewal policy.'),
(4, 3, 'Billing Inquiry', '2024-01-25', 'Pending', 'Customer disputed high data addon charges.'),
(5, 3, 'Service Cancellation', '2024-02-05', 'Closed', 'Customer cancelled subscription due to pricing.'),
(6, 4, 'General Query', '2023-06-15', 'Resolved', 'Inquired about complimentary static IP upgrade.'),
(7, 5, 'Technical Support', '2023-07-25', 'Pending', 'Reported intermittent WiFi signal on ONT.'),
(8, 5, 'Service Cancellation', '2023-08-15', 'Closed', 'Churned after unresolved WiFi equipment trouble.'),
(9, 7, 'Complaint', '2023-09-20', 'Escalated', 'Customer lodged formal complaint on speed throttles.'),
(10, 7, 'Service Cancellation', '2023-10-05', 'Closed', 'Customer ported connection to alternate provider.'),
(11, 9, 'Technical Support', '2024-02-05', 'Pending', 'Reported red optical alarm light on modem.'),
(12, 9, 'Service Cancellation', '2024-02-12', 'Closed', 'Customer churned within first month.'),
(13, 11, 'Technical Support', '2023-10-20', 'Pending', 'High ping reported on international servers.'),
(14, 11, 'Service Cancellation', '2023-11-05', 'Closed', 'Customer cancelled service.'),
(15, 13, 'Complaint', '2023-02-18', 'Escalated', 'Dispute over billing cycle changes.'),
(16, 15, 'Technical Support', '2023-12-20', 'Pending', 'Fiber cut in the neighborhood.'),
(17, 15, 'Service Cancellation', '2024-01-08', 'Closed', 'Customer churned due to restoration downtime.'),
(18, 16, 'General Query', '2023-05-10', 'Resolved', 'Inquired about router firmware update.'),
(19, 18, 'Technical Support', '2023-08-25', 'Pending', 'Customer faced packet loss in zoom calls.'),
(20, 18, 'Service Cancellation', '2023-09-10', 'Closed', 'Service terminated by customer.'),
(21, 20, 'Billing Inquiry', '2023-07-02', 'Resolved', 'Asked for fee breakdown.'),
(22, 22, 'Complaint', '2024-01-12', 'Pending', 'Slow technician dispatch complaint.'),
(23, 24, 'Billing Inquiry', '2023-05-15', 'Resolved', 'Requested automatic billing receipt.'),
(24, 28, 'Technical Support', '2024-02-05', 'Pending', 'Packet loss reported on streaming servers.'),
(25, 28, 'Service Cancellation', '2024-02-18', 'Closed', 'Customer cancelled connection.');

-- ----------------------------------------------------------------------------
-- 7. SQL ANALYSIS QUERIES (20 SPECIFIED QUERIES)
-- ----------------------------------------------------------------------------

-- Query 1: Display all customers
SELECT * FROM customers ORDER BY customer_id ASC;

-- Query 2: Display only churned customers
SELECT * FROM customers WHERE churn_status = 'Yes' ORDER BY customer_id ASC;

-- Query 3: Count total customers
SELECT COUNT(*) AS total_customers FROM customers;

-- Query 4: Count churned customers
SELECT COUNT(*) AS churned_customers FROM customers WHERE churn_status = 'Yes';

-- Query 5: Count non-churned customers
SELECT COUNT(*) AS non_churned_customers FROM customers WHERE churn_status = 'No';

-- Query 6: Calculate churn percentage
SELECT 
    ROUND((SUM(CASE WHEN churn_status = 'Yes' THEN 1.0 ELSE 0 END) / COUNT(*)) * 100, 2) AS churn_percentage
FROM customers;

-- Query 7: Find average monthly charges of churned customers
SELECT 
    ROUND(AVG(monthly_charges), 2) AS avg_monthly_charges_churned
FROM customers 
WHERE churn_status = 'Yes';

-- Query 8: Find average tenure of churned customers
SELECT 
    ROUND(AVG(tenure_months), 1) AS avg_tenure_churned
FROM customers 
WHERE churn_status = 'Yes';

-- Query 9: Find churn count by contract type
SELECT 
    contract_type,
    COUNT(*) AS total_customers,
    SUM(CASE WHEN churn_status = 'Yes' THEN 1 ELSE 0 END) AS churned_count
FROM customers
GROUP BY contract_type
ORDER BY churned_count DESC;

-- Query 10: Find churn percentage by contract type
SELECT 
    contract_type,
    COUNT(*) AS total_customers,
    SUM(CASE WHEN churn_status = 'Yes' THEN 1 ELSE 0 END) AS churned_count,
    ROUND((SUM(CASE WHEN churn_status = 'Yes' THEN 1.0 ELSE 0 END) / COUNT(*)) * 100, 2) AS churn_percentage
FROM customers
GROUP BY contract_type
ORDER BY churn_percentage DESC;

-- Query 11: Find churn count by payment method
SELECT 
    payment_method,
    COUNT(*) AS total_customers,
    SUM(CASE WHEN churn_status = 'Yes' THEN 1 ELSE 0 END) AS churned_count,
    ROUND((SUM(CASE WHEN churn_status = 'Yes' THEN 1.0 ELSE 0 END) / COUNT(*)) * 100, 2) AS churn_percentage
FROM customers
GROUP BY payment_method
ORDER BY churned_count DESC;

-- Query 12: Find churn count by internet service
SELECT 
    internet_service,
    COUNT(*) AS total_customers,
    SUM(CASE WHEN churn_status = 'Yes' THEN 1 ELSE 0 END) AS churned_count,
    ROUND((SUM(CASE WHEN churn_status = 'Yes' THEN 1.0 ELSE 0 END) / COUNT(*)) * 100, 2) AS churn_percentage
FROM customers
GROUP BY internet_service
ORDER BY churned_count DESC;

-- Query 13: Find customers with high monthly charges (above average) and low tenure (<= 12 months)
SELECT 
    customer_id,
    customer_name,
    tenure_months,
    monthly_charges,
    contract_type,
    churn_status
FROM customers
WHERE monthly_charges > (SELECT AVG(monthly_charges) FROM customers)
  AND tenure_months <= 12
ORDER BY monthly_charges DESC;

-- Query 14: Find customers with no technical support who churned
SELECT 
    customer_id,
    customer_name,
    internet_service,
    tech_support,
    monthly_charges,
    churn_status
FROM customers
WHERE tech_support = 'No' AND churn_status = 'Yes'
ORDER BY monthly_charges DESC;

-- Query 15: Find customers whose monthly charges are above the average
SELECT 
    customer_id,
    customer_name,
    monthly_charges,
    (SELECT ROUND(AVG(monthly_charges), 2) FROM customers) AS overall_avg_monthly_charges
FROM customers
WHERE monthly_charges > (SELECT AVG(monthly_charges) FROM customers)
ORDER BY monthly_charges DESC;

-- Query 16: Find customers whose total charges are above the average
SELECT 
    customer_id,
    customer_name,
    tenure_months,
    total_charges,
    (SELECT ROUND(AVG(total_charges), 2) FROM customers) AS overall_avg_total_charges
FROM customers
WHERE total_charges > (SELECT AVG(total_charges) FROM customers)
ORDER BY total_charges DESC;

-- Query 17: Find the top 5 customers with the highest monthly charges
SELECT 
    customer_id,
    customer_name,
    monthly_charges,
    contract_type,
    internet_service,
    churn_status
FROM customers
ORDER BY monthly_charges DESC
LIMIT 5;

-- Query 18: Find customers with low satisfaction scores (score <= 2) using JOIN
SELECT 
    c.customer_id,
    c.customer_name,
    c.churn_status,
    f.satisfaction_score,
    f.feedback_text,
    f.feedback_date
FROM customers c
INNER JOIN customer_feedback f ON c.customer_id = f.customer_id
WHERE f.satisfaction_score <= 2
ORDER BY f.satisfaction_score ASC, c.customer_id ASC;

-- Query 19: Find customers who contacted support and still churned using JOIN
SELECT DISTINCT
    c.customer_id,
    c.customer_name,
    c.contract_type,
    c.monthly_charges,
    i.interaction_type,
    i.resolution_status,
    i.interaction_date,
    c.churn_status
FROM customers c
INNER JOIN customer_interactions i ON c.customer_id = i.customer_id
WHERE i.interaction_type IN ('Technical Support', 'Complaint') 
  AND c.churn_status = 'Yes'
ORDER BY c.customer_id;

-- Query 20: Find customers with multiple interactions (GROUP BY & HAVING)
SELECT 
    c.customer_id,
    c.customer_name,
    c.churn_status,
    COUNT(i.interaction_id) AS total_interactions
FROM customers c
INNER JOIN customer_interactions i ON c.customer_id = i.customer_id
GROUP BY c.customer_id, c.customer_name, c.churn_status
HAVING COUNT(i.interaction_id) > 1
ORDER BY total_interactions DESC;

-- ----------------------------------------------------------------------------
-- 8. DEMONSTRATION OF VIEWS & STORED PROCEDURES EXECUTION
-- ----------------------------------------------------------------------------

-- Execute View 1: Customer Churn Summary with CASE-based Risk Classification
SELECT * FROM customer_churn_summary ORDER BY customer_id ASC;

-- Execute View 2: High-Level Churn Statistics Aggregate
SELECT * FROM churn_statistics;

-- Execute Stored Procedure 1: Detailed Customer Profile & Churn Analysis
CALL sp_get_customer_churn_details(1);

-- Execute Stored Procedure 2: All Churned Subscribers Sorted by Monthly Billing
CALL sp_get_all_churned_customers();

-- ----------------------------------------------------------------------------
-- 9. DEMONSTRATION OF DML: UPDATE & DELETE STATEMENTS AND TRIGGER AUDITING
-- ----------------------------------------------------------------------------

-- Concept Demonstration: UPDATE
-- 1. Upgrade customer subscription plan from Month-to-Month to One-Year
UPDATE customers 
SET contract_type = 'One-Year',
    monthly_charges = 79.99,
    total_charges = ROUND(79.99 * GREATEST(tenure_months, 1), 2)
WHERE customer_id = 1;

-- 2. Mark an active customer as churned (This activates Trigger: trg_after_customer_churn_update)
UPDATE customers 
SET churn_status = 'Yes' 
WHERE customer_id = 2;

-- 3. Verify that the Trigger fired automatically and inserted an audit trail entry
SELECT * FROM customer_churn_log ORDER BY log_id DESC;

-- Concept Demonstration: DELETE
-- 1. Insert a temporary demonstration customer record
INSERT INTO customers (
    customer_id, customer_name, email, gender, age, tenure_months, 
    contract_type, monthly_charges, total_charges, payment_method, 
    internet_service, tech_support, online_security, churn_status, join_date
) VALUES (
    999, 'Test Temporary User', 'temp.user@example.com', 'Male', 30, 1, 
    'Month-to-Month', 50.00, 50.00, 'Electronic Check', 
    'DSL', 'No', 'No', 'No', '2024-01-01'
);

-- Insert feedback for the temporary customer to demonstrate foreign key cascade delete
INSERT INTO customer_feedback (feedback_id, customer_id, satisfaction_score, feedback_text, feedback_date)
VALUES (999, 999, 3, 'Temporary account review', '2024-01-15');

-- 2. Delete the temporary customer record (Demonstrates DELETE statement and ON DELETE CASCADE)
DELETE FROM customers WHERE customer_id = 999;

-- 3. Verify deletion (Feedback record is automatically removed by FOREIGN KEY ON DELETE CASCADE)
SELECT * FROM customer_feedback WHERE customer_id = 999;

-- ============================================================================
-- SQL CONCEPTS DEMONSTRATION CHECKLIST (FOR COLLEGE VIVA / EXAM):
-- [✓] CREATE DATABASE      : Line 12
-- [✓] CREATE TABLE         : Lines 28, 62, 78, 96
-- [✓] PRIMARY KEY          : customer_id, feedback_id, interaction_id, log_id
-- [✓] FOREIGN KEY          : customer_feedback(customer_id), customer_interactions(customer_id)
-- [✓] NOT NULL & UNIQUE    : customer_name, email UNIQUE, contract_type, etc.
-- [✓] CHECK CONSTRAINTS    : chk_gender, chk_age, chk_contract, chk_satisfaction_score, etc.
-- [✓] INDEXES              : idx_customers_churn_status, idx_customers_monthly_charges, etc.
-- [✓] TRIGGERS             : trg_before_customer_insert, trg_after_customer_churn_update
-- [✓] VIEWS                : customer_churn_summary, churn_statistics
-- [✓] STORED PROCEDURES    : sp_get_customer_churn_details, sp_get_all_churned_customers
-- [✓] INSERT               : Sample dataset of 30 customer profiles + feedback + interactions
-- [✓] UPDATE               : Lines 530, 538
-- [✓] DELETE               : Line 562
-- [✓] SELECT & WHERE       : Queries 1, 2, 13, 14, etc.
-- [✓] ORDER BY             : Queries 1, 2, 7, 9, 13, 17, etc.
-- [✓] GROUP BY & HAVING    : Queries 9, 10, 11, 12, 20
-- [✓] LIMIT                : Query 17 (Top 5 highest charges)
-- [✓] AGGREGATE FUNCTIONS  : COUNT, SUM, AVG, ROUND, GREATEST
-- [✓] JOINS                : Queries 18, 19, 20 (INNER JOIN)
-- [✓] SUBQUERIES           : Queries 13, 15, 16, and inside Stored Procedure 1
-- [✓] CASE EXPRESSIONS     : View 1, View 2, Query 6, 9, 10, 11, 12, Stored Procedure 1
-- ============================================================================
