# Customer Churn Analysis & Retention Management System

A production-grade, enterprise-ready Java Full Stack Web Application designed to analyze, predict, and mitigate customer churn for subscription-based telecommunication providers. Built strictly with **Java 21 LTS**, **Spring Boot 3**, **Spring Data JPA**, **MySQL 8**, **HTML5**, **CSS3**, **JavaScript**, and **Thymeleaf**.

---

## Table of Contents
1. [Project Overview](#project-overview)
2. [Problem Statement](#problem-statement)
3. [Objectives](#objectives)
4. [Key Features](#key-features)
5. [Technologies & Tools Used](#technologies--tools-used)
6. [System Architecture & Design](#system-architecture--design)
7. [Database Schema & Constraints](#database-schema--constraints)
8. [Entity Relationship (ER) Model](#entity-relationship-er-model)
9. [SQL Concepts Demonstrated](#sql-concepts-demonstrated)
10. [The 20 Analytical SQL Queries](#the-20-analytical-sql-queries)
11. [Java & Spring Boot Concepts Demonstrated](#java--spring-boot-concepts-demonstrated)
12. [Complete Project Structure](#complete-project-structure)
13. [Setup & Installation Instructions](#setup--installation-instructions)
14. [How to Run the Application](#how-to-run-the-application)
15. [Application URLs & Navigation Map](#application-urls--navigation-map)
16. [Sample End-to-End User Workflow](#sample-end-to-end-user-workflow)
17. [College Viva Voce Questions & Answers](#college-viva-voce-questions--answers)
18. [Future Enhancements](#future-enhancements)

---

## Project Overview

In telecommunication, SaaS, and subscription business models, acquiring a new customer costs 5 to 7 times more than retaining an existing customer. **Customer Churn Analysis System** empowers business managers, customer relationship executives, and data analysts to track customer attrition metrics, uncover the root causes of churn (such as expensive short-term contracts, unbundled tech support, or high monthly fees), and proactively target high-risk accounts with targeted retention incentives.

The application adheres strictly to standard, clean layered architecture principles without over-engineering or third-party framework sprawl.

---

## Problem Statement

Telecommunication service providers face continuous attrition (churn) due to aggressive competitor offerings, billing surprises, network latency, and delayed resolution of technical complaints. Companies often lack an integrated tool that:
1. Maintains consolidated customer demographic, contractual, feedback, and support interaction records.
2. Dynamically calculates real-time churn metrics (churn rate, average tenure of churned customers, average billing disparities).
3. Automatically classifies active subscribers into **High Risk**, **Medium Risk**, and **Low Risk** categories using deterministic business logic and SQL CASE expressions.
4. Identifies early warning signs before a customer officially cancels their contract.

---

## Objectives

1. **Centralize Data Management**: Deliver full CRUD (Create, Read, Update, Delete) capability for subscriber accounts, customer feedback, and support tickets.
2. **Drive Data-Backed Insights**: Aggregate and display live churn statistics across contract types, payment methods, and internet services without hardcoding.
3. **Automate Risk Stratification**: Segment subscribers dynamically using SQL views and business logic into High, Medium, and Low Risk cohorts.
4. **Facilitate College Viva / Academic Demonstrations**: Demonstrate mastery of relational database design (DDL, DML, Constraints, Views, Stored Procedures, Triggers, Indexes) combined with modern Java Spring Boot full stack architecture.

---

## Key Features

- **Executive KPI Dashboard**: Live tiles displaying Total Subscribers, Churned Subscribers, Retained Subscribers, Global Churn Rate, and Active High-Risk Accounts.
- **Dynamic Chart Visualizations**: Interactive Chart.js graphs illustrating churn proportion, stacked retention by contract type, payment method churn rates, and internet service distributions.
- **Customer Lifecycle Management (CRUD)**:
  - Add new customer profiles with robust validation.
  - View paginated/searchable list of all customers.
  - Multi-criteria filtering by churn status and contract type.
  - Live customer search by name, email, or customer ID.
  - Edit customer profile and re-calculate financial aggregates.
  - Delete customer with cascading removal of related feedback and support interactions.
- **Comprehensive Customer Profile**:
  - Detailed diagnostic card displaying demographic data, subscription details, and calculated risk tier.
  - Historical customer satisfaction ratings (star ratings 1–5) and customer feedback notes.
  - Detailed interaction timeline showing technical support, complaints, and billing query resolutions.
  - Direct forms to append feedback reviews and log customer support encounters.
- **Deep Churn Analysis Suite**:
  - Breakdown of attrition by contract type, payment gateway, and internet medium.
  - Comparative analytics: Average monthly charges ($86.05 churned vs $67.72 retained) and average customer tenure (5.8 mos churned vs 39.5 mos retained).
  - Tabbed analytical SQL query inspect panel (Queries 13 to 20).
- **Proactive High-Risk Intervention Desk**: Dedicated view showing active customers at immediate risk of leaving, coupled with actionable retention playbooks (e.g. 1-year contract incentives, complimentary tech support bundle).

---

## Technologies & Tools Used

| Layer | Technology | Details |
| :--- | :--- | :--- |
| **Backend Language** | Java 21 LTS | Modern Java features, records, pattern matching, strong typing |
| **Framework** | Spring Boot 3.3.4 | Core framework, Auto-configuration, Dependency Injection |
| **MVC Web Layer** | Spring MVC | REST & View Controllers, Model attribute binding, Form validation |
| **Persistence / ORM** | Spring Data JPA / Hibernate 6 | Repository interfaces, JPQL, Native SQL queries, Transactions |
| **Relational Database** | MySQL 8.0 Community Server | InnoDB storage engine, Views, Stored Procedures, Triggers, Indexes |
| **Build & Dependency Tool** | Apache Maven 3.9+ | Standard dependency resolution and build packaging |
| **Server-Side Template Engine** | Thymeleaf 3 | Dynamic HTML rendering, layout fragments, conditional binding |
| **Frontend UI / Styling** | HTML5, CSS3, Bootstrap 5.3.3 | Responsive grid, modern card UI, Bootstrap Icons |
| **Client-Side Scripting & Charts** | JavaScript (ES6+), Chart.js 4.4 | Reactive DOM calculations, Doughnut and Bar charts |

---

## System Architecture & Design

The application follows the classic **Layered Architecture (Separation of Concerns)**:

```
[ Web Browser / Client ]
           │
           ▼
[ Spring MVC Controllers ]   <--- (CustomerController, DashboardController, AnalysisController)
           │
           ▼
[ Business Service Layer ]   <--- (CustomerService, AnalysisService)
           │
           ▼
[ Data Access Repositories ] <--- (CustomerRepository, FeedbackRepository, InteractionRepository)
           │
           ▼
[ Hibernate / JPA / JDBC ]
           │
           ▼
[ MySQL 8 Database ]         <--- (Tables, Constraints, Indexes, Views, Triggers, Stored Procedures)
```

1. **Controller Layer**: Handles HTTP requests, performs input validation via Jakarta Validation (`@Valid`), populates the Spring `Model`, and returns Thymeleaf template view names or redirects.
2. **Service Layer**: Contains business logic, DTO-to-Entity conversions, risk classification computations, and transactional boundaries (`@Transactional`).
3. **Repository Layer**: Extends `JpaRepository` providing out-of-the-box CRUD, derived queries, JPQL, and native MySQL queries for statistical grouping.
4. **Entity Layer**: JPA entities mapped to MySQL tables with relational cascade rules (`CascadeType.ALL`, `orphanRemoval = true`).
5. **DTO Layer**: Decouples UI forms and analytical payloads from the underlying persistent database model.
6. **Exception Layer**: Global exception interception using `@ControllerAdvice` providing graceful error redirection and field-level feedback.

---

## Database Schema & Constraints

The database is named `customer_churn_db` and contains 4 tables:

### 1. `customers` Table
- `customer_id`: INT AUTO_INCREMENT PRIMARY KEY
- `customer_name`: VARCHAR(100) NOT NULL
- `email`: VARCHAR(100) NOT NULL UNIQUE
- `gender`: VARCHAR(10) NOT NULL CHECK (gender IN ('Male', 'Female', 'Other'))
- `age`: INT NOT NULL CHECK (age >= 18 AND age <= 120)
- `tenure_months`: INT NOT NULL CHECK (tenure_months >= 0)
- `contract_type`: VARCHAR(30) NOT NULL CHECK (contract_type IN ('Month-to-Month', 'One-Year', 'Two-Year'))
- `monthly_charges`: DECIMAL(10,2) NOT NULL CHECK (monthly_charges >= 0)
- `total_charges`: DECIMAL(10,2) NOT NULL CHECK (total_charges >= 0)
- `payment_method`: VARCHAR(50) NOT NULL CHECK (payment_method IN ('Electronic Check', 'Mailed Check', 'Bank Transfer', 'Credit Card'))
- `internet_service`: VARCHAR(30) NOT NULL CHECK (internet_service IN ('Fiber Optic', 'DSL', 'No Internet'))
- `tech_support`: VARCHAR(15) NOT NULL CHECK (tech_support IN ('Yes', 'No', 'No Internet'))
- `online_security`: VARCHAR(15) NOT NULL CHECK (online_security IN ('Yes', 'No', 'No Internet'))
- `churn_status`: VARCHAR(10) NOT NULL CHECK (churn_status IN ('Yes', 'No'))
- `join_date`: DATE NOT NULL
- `created_at`: TIMESTAMP DEFAULT CURRENT_TIMESTAMP
- `updated_at`: TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP

### 2. `customer_feedback` Table
- `feedback_id`: INT AUTO_INCREMENT PRIMARY KEY
- `customer_id`: INT NOT NULL, FOREIGN KEY REFERENCES `customers(customer_id)` ON DELETE CASCADE
- `satisfaction_score`: INT NOT NULL CHECK (satisfaction_score BETWEEN 1 AND 5)
- `feedback_text`: TEXT
- `feedback_date`: DATE NOT NULL
- `created_at`: TIMESTAMP DEFAULT CURRENT_TIMESTAMP

### 3. `customer_interactions` Table
- `interaction_id`: INT AUTO_INCREMENT PRIMARY KEY
- `customer_id`: INT NOT NULL, FOREIGN KEY REFERENCES `customers(customer_id)` ON DELETE CASCADE
- `interaction_type`: VARCHAR(50) NOT NULL CHECK (interaction_type IN ('Technical Support', 'Billing Inquiry', 'Service Cancellation', 'Complaint', 'General Query'))
- `interaction_date`: DATE NOT NULL
- `resolution_status`: VARCHAR(30) NOT NULL CHECK (resolution_status IN ('Resolved', 'Pending', 'Escalated', 'Closed'))
- `notes`: VARCHAR(255)
- `created_at`: TIMESTAMP DEFAULT CURRENT_TIMESTAMP

### 4. `customer_churn_log` Table (Audit Trail for Triggers)
- `log_id`: INT AUTO_INCREMENT PRIMARY KEY
- `customer_id`: INT NOT NULL
- `customer_name`: VARCHAR(100)
- `old_churn_status`: VARCHAR(10)
- `new_churn_status`: VARCHAR(10)
- `change_reason`: VARCHAR(255)
- `logged_at`: TIMESTAMP DEFAULT CURRENT_TIMESTAMP

---

## Entity Relationship (ER) Model

```
 ┌─────────────────────────────────────────┐
 │               CUSTOMERS                 │
 ├─────────────────────────────────────────┤
 │ PK  customer_id                         │
 │     customer_name                       │
 │     email (UNIQUE)                      │
 │     gender, age                         │
 │     tenure_months                       │
 │     contract_type                       │
 │     monthly_charges                     │
 │     total_charges                       │
 │     payment_method                      │
 │     internet_service                    │
 │     tech_support                        │
 │     online_security                     │
 │     churn_status                        │
 │     join_date                           │
 └──────────────────┬──────────────────────┘
                    │ 1
                    │
         ┌──────────┴──────────┐
         │ 1:N                 │ 1:N
         ▼                     ▼
 ┌──────────────────────┐  ┌─────────────────────────┐
 │  CUSTOMER_FEEDBACK   │  │  CUSTOMER_INTERACTIONS  │
 ├──────────────────────┤  ├─────────────────────────┤
 │ PK feedback_id       │  │ PK interaction_id       │
 │ FK customer_id       │  │ FK customer_id          │
 │    satisfaction_score│  │    interaction_type     │
 │    feedback_text     │  │    interaction_date     │
 │    feedback_date     │  │    resolution_status    │
 └──────────────────────┘  │    notes                │
                           └─────────────────────────┘
```

---

## SQL Concepts Demonstrated

1. **CREATE DATABASE & DROP DATABASE**: Clean schema setup with `utf8mb4` character set.
2. **CREATE TABLE with Strict Constraints**: `PRIMARY KEY`, `FOREIGN KEY (ON DELETE CASCADE)`, `NOT NULL`, `UNIQUE`, `CHECK` constraints, and automatic `TIMESTAMP`.
3. **Data Manipulation (CRUD)**: `INSERT`, `UPDATE`, `DELETE`, and `SELECT`.
4. **Conditional Filtering**: `WHERE`, `AND`, `OR`, `IN`, `BETWEEN`, `LIKE`.
5. **Sorting & Pagination**: `ORDER BY ... ASC/DESC`, `LIMIT`.
6. **Aggregate Functions**: `COUNT()`, `SUM()`, `AVG()`, `ROUND()`, `COALESCE()`.
7. **Grouping & Post-Aggregation Filtering**: `GROUP BY` and `HAVING`.
8. **Relational Joins**: `INNER JOIN` across multiple related tables.
9. **Subqueries**: Scalar subqueries (`WHERE monthly_charges > (SELECT AVG(...))`) and subqueries in projections.
10. **CASE Expressions**:
    - Computing custom risk tiers (`High Risk`, `Medium Risk`, `Low Risk`).
    - Conditional counting (`SUM(CASE WHEN churn_status = 'Yes' THEN 1 ELSE 0 END)`).
11. **Database Views**:
    - `customer_churn_summary`: Summarizes customer profile with computed risk tier.
    - `churn_statistics`: Pre-computes aggregate metrics and percentages.
12. **Stored Procedures**:
    - `sp_get_customer_churn_details(IN p_customer_id INT)`
    - `sp_get_all_churned_customers()`
13. **Database Triggers**:
    - `trg_before_customer_insert`: Automatically calculates cumulative `total_charges = monthly_charges * tenure_months` if empty.
    - `trg_after_customer_churn_update`: Automatically audits churn status transitions into `customer_churn_log`.
14. **Database Indexes**: B-Tree indexes on `churn_status`, `contract_type`, `payment_method`, `monthly_charges`, and foreign keys.

---

## The 20 Analytical SQL Queries

All 20 queries are included in `database/customer_churn.sql`:

```sql
-- 1. Display all customers
SELECT * FROM customers ORDER BY customer_id ASC;

-- 2. Display only churned customers
SELECT * FROM customers WHERE churn_status = 'Yes' ORDER BY customer_id ASC;

-- 3. Count total customers
SELECT COUNT(*) AS total_customers FROM customers;

-- 4. Count churned customers
SELECT COUNT(*) AS churned_customers FROM customers WHERE churn_status = 'Yes';

-- 5. Count non-churned customers
SELECT COUNT(*) AS non_churned_customers FROM customers WHERE churn_status = 'No';

-- 6. Calculate churn percentage
SELECT ROUND((SUM(CASE WHEN churn_status = 'Yes' THEN 1.0 ELSE 0 END) / COUNT(*)) * 100, 2) AS churn_percentage FROM customers;

-- 7. Find average monthly charges of churned customers
SELECT ROUND(AVG(monthly_charges), 2) AS avg_monthly_charges_churned FROM customers WHERE churn_status = 'Yes';

-- 8. Find average tenure of churned customers
SELECT ROUND(AVG(tenure_months), 1) AS avg_tenure_churned FROM customers WHERE churn_status = 'Yes';

-- 9. Find churn count by contract type
SELECT contract_type, COUNT(*) AS total_customers, SUM(CASE WHEN churn_status = 'Yes' THEN 1 ELSE 0 END) AS churned_count FROM customers GROUP BY contract_type ORDER BY churned_count DESC;

-- 10. Find churn percentage by contract type
SELECT contract_type, COUNT(*) AS total_customers, SUM(CASE WHEN churn_status = 'Yes' THEN 1 ELSE 0 END) AS churned_count, ROUND((SUM(CASE WHEN churn_status = 'Yes' THEN 1.0 ELSE 0 END) / COUNT(*)) * 100, 2) AS churn_percentage FROM customers GROUP BY contract_type ORDER BY churn_percentage DESC;

-- 11. Find churn count by payment method
SELECT payment_method, COUNT(*) AS total_customers, SUM(CASE WHEN churn_status = 'Yes' THEN 1 ELSE 0 END) AS churned_count, ROUND((SUM(CASE WHEN churn_status = 'Yes' THEN 1.0 ELSE 0 END) / COUNT(*)) * 100, 2) AS churn_percentage FROM customers GROUP BY payment_method ORDER BY churned_count DESC;

-- 12. Find churn count by internet service
SELECT internet_service, COUNT(*) AS total_customers, SUM(CASE WHEN churn_status = 'Yes' THEN 1 ELSE 0 END) AS churned_count, ROUND((SUM(CASE WHEN churn_status = 'Yes' THEN 1.0 ELSE 0 END) / COUNT(*)) * 100, 2) AS churn_percentage FROM customers GROUP BY internet_service ORDER BY churned_count DESC;

-- 13. Find customers with high monthly charges and low tenure
SELECT customer_id, customer_name, tenure_months, monthly_charges, contract_type, churn_status FROM customers WHERE monthly_charges > (SELECT AVG(monthly_charges) FROM customers) AND tenure_months <= 12 ORDER BY monthly_charges DESC;

-- 14. Find customers with no technical support who churned
SELECT customer_id, customer_name, internet_service, tech_support, monthly_charges, churn_status FROM customers WHERE tech_support = 'No' AND churn_status = 'Yes' ORDER BY monthly_charges DESC;

-- 15. Find customers whose monthly charges are above average
SELECT customer_id, customer_name, monthly_charges, (SELECT ROUND(AVG(monthly_charges), 2) FROM customers) AS overall_avg FROM customers WHERE monthly_charges > (SELECT AVG(monthly_charges) FROM customers) ORDER BY monthly_charges DESC;

-- 16. Find customers whose total charges are above average
SELECT customer_id, customer_name, tenure_months, total_charges, (SELECT ROUND(AVG(total_charges), 2) FROM customers) AS overall_avg FROM customers WHERE total_charges > (SELECT AVG(total_charges) FROM customers) ORDER BY total_charges DESC;

-- 17. Find the top 5 customers with the highest monthly charges
SELECT customer_id, customer_name, monthly_charges, contract_type, internet_service, churn_status FROM customers ORDER BY monthly_charges DESC LIMIT 5;

-- 18. Find customers with low satisfaction scores (satisfaction <= 2) using JOIN
SELECT c.customer_id, c.customer_name, c.churn_status, f.satisfaction_score, f.feedback_text FROM customers c INNER JOIN customer_feedback f ON c.customer_id = f.customer_id WHERE f.satisfaction_score <= 2 ORDER BY f.satisfaction_score ASC;

-- 19. Find customers who contacted support and still churned using JOIN
SELECT DISTINCT c.customer_id, c.customer_name, c.contract_type, c.monthly_charges, i.interaction_type, i.resolution_status FROM customers c INNER JOIN customer_interactions i ON c.customer_id = i.customer_id WHERE i.interaction_type IN ('Technical Support', 'Complaint') AND c.churn_status = 'Yes';

-- 20. Find customers with multiple interactions using GROUP BY and HAVING
SELECT c.customer_id, c.customer_name, c.churn_status, COUNT(i.interaction_id) AS total_interactions FROM customers c INNER JOIN customer_interactions i ON c.customer_id = i.customer_id GROUP BY c.customer_id, c.customer_name, c.churn_status HAVING COUNT(i.interaction_id) > 1 ORDER BY total_interactions DESC;
```

---

## Java & Spring Boot Concepts Demonstrated

1. **Inversion of Control (IoC) & Dependency Injection (DI)**: Constructor-based injection used in all Controllers and Services.
2. **Spring MVC Architecture**: Controller endpoints (`@GetMapping`, `@PostMapping`), Model binding (`@ModelAttribute`), and URL Path Variables (`@PathVariable`).
3. **Bean Validation API (Jakarta Validation)**: `@NotBlank`, `@Size`, `@Email`, `@Min`, `@Max`, `@NotNull`, `@DecimalMin` validating incoming user inputs.
4. **Spring Data JPA & Hibernate**:
   - `JpaRepository<Customer, Integer>` providing built-in CRUD operations.
   - Relationship mappings: `@OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true)`.
   - Reverse mappings: `@ManyToOne(fetch = FetchType.LAZY)` with `@JoinColumn(name = "customer_id")`.
5. **Declarative Transaction Management**: `@Transactional` ensuring database ACID compliance for create, update, and cascading delete operations.
6. **Exception Handling**:
   - Custom unchecked exceptions (`ResourceNotFoundException`, `DuplicateEmailException`).
   - Centralized handler `@ControllerAdvice` managing redirects, error messages, and flash attributes (`RedirectAttributes`).
7. **Thymeleaf Template Engine**:
   - Reusable fragments: `th:replace="~{fragments/navbar :: navbar('dashboard')}"`.
   - Iteration: `th:each="cust : ${customers}"`.
   - Conditionals: `th:if`, `th:unless`, `th:classappend`.
   - Dynamic URLs: `th:href="@{'/customers/' + ${cust.customerId}}"`.
   - Inline JavaScript data injection for Chart.js: `/*[[${stats.churnedCustomers}]]*/`.

---

## Complete Project Structure

```
Customer-Churn-Analysis/
├── database/
│   └── customer_churn.sql             <-- Complete DDL, DML (30 records), Views, Stored Procs, Triggers, 20 Queries
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── churn/
│   │   │           └── analysis/
│   │   │               ├── CustomerChurnApplication.java  <-- Main Spring Boot Application Entry Point
│   │   │               ├── config/
│   │   │               │   └── WebConfig.java             <-- Resource handler & MVC web configuration
│   │   │               ├── controller/
│   │   │               │   ├── DashboardController.java   <-- Handles /, /dashboard
│   │   │               │   ├── CustomerController.java    <-- Handles CRUD, search, filter, details, feedback, interactions
│   │   │               │   └── AnalysisController.java    <-- Handles /analysis deep queries & reports
│   │   │               ├── dto/
│   │   │               │   ├── CustomerDto.java           <-- Form validation & binding DTO
│   │   │               │   ├── DashboardStatsDto.java     <-- KPI metrics & Chart container DTO
│   │   │               │   └── CategoryChurnDto.java      <-- Contract, payment, service breakdown DTO
│   │   │               ├── entity/
│   │   │               │   ├── Customer.java              <-- JPA entity for customers table
│   │   │               │   ├── CustomerFeedback.java      <-- JPA entity for customer_feedback table
│   │   │               │   └── CustomerInteraction.java   <-- JPA entity for customer_interactions table
│   │   │               ├── exception/
│   │   │               │   ├── ResourceNotFoundException.java
│   │   │               │   ├── DuplicateEmailException.java
│   │   │               │   └── GlobalExceptionHandler.java <-- @ControllerAdvice centralized exception handler
│   │   │               ├── repository/
│   │   │               │   ├── CustomerRepository.java    <-- JPA repo + Native SQL analytical queries
│   │   │               │   ├── CustomerFeedbackRepository.java
│   │   │               │   └── CustomerInteractionRepository.java
│   │   │               └── service/
│   │   │                   ├── CustomerService.java
│   │   │                   ├── AnalysisService.java
│   │   │                   └── impl/
│   │   │                       ├── CustomerServiceImpl.java
│   │   │                       └── AnalysisServiceImpl.java
│   │   └── resources/
│   │       ├── application.properties                     <-- MySQL 8 connection & JPA configuration
│   │       ├── static/
│   │       │   ├── css/
│   │       │   │   └── style.css                          <-- Clean, responsive custom styles
│   │       │   └── js/
│   │       │       └── app.js                            <-- Auto-calculation & Chart.js rendering
│   │       └── templates/
│   │           ├── fragments/
│   │           │   ├── head.html                          <-- Meta, Bootstrap 5 CDN, Icons, CSS
│   │           │   ├── navbar.html                        <-- Navigation bar
│   │           │   └── footer.html                        <-- Standardized footer
│   │           ├── dashboard.html                         <-- Executive KPI cards & Chart.js graphs
│   │           ├── customer-list.html                     <-- Filterable, searchable customer directory
│   │           ├── customer-form.html                     <-- Unified Add & Edit customer form with validation
│   │           ├── customer-details.html                  <-- Detailed profile, feedback list & interaction log
│   │           ├── churn-analysis.html                    <-- 20 SQL query analytical insight views
│   │           ├── high-risk.html                         <-- High risk customer retention workbench
│   │           └── error.html                             <-- Graceful error page
│   └── test/
│       └── java/
├── pom.xml                                                <-- Maven build configuration (Java 21, Spring Boot 3.3.4)
└── README.md                                              <-- Comprehensive documentation & viva guide
```

---

## Setup & Installation Instructions

### Prerequisites
- **Java Development Kit (JDK)**: Java 21 or Java 17 installed and configured on your `PATH`.
- **Apache Maven**: Version 3.8+ installed on `PATH`.
- **MySQL Server**: MySQL 8.0+ running on port `3306`.

### Step 1: Clone or Navigate to Project Directory
```powershell
cd "c:\Users\SDB LAPTOPS\Desktop\Customer-Churn-Analysis"
```

### Step 2: Set Up MySQL Database
Open MySQL Command Line Client or MySQL Workbench and execute the provided database script:
```powershell
& "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p customer_churn_db < database/customer_churn.sql
```
*Or execute `database/customer_churn.sql` inside MySQL Workbench.*

### Step 3: Configure Database Credentials
Verify or update `src/main/resources/application.properties` with your local MySQL password:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/customer_churn_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true&characterEncoding=UTF-8
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD
```

---

## How to Run the Application

### Option 1: Using Maven
Run the application directly via Spring Boot Maven plugin:
```powershell
mvn spring-boot:run
```

### Option 2: Build & Run Executable JAR
```powershell
mvn clean package -DskipTests
java -jar target/customer-churn-analysis-1.0.0.jar
```

The console will indicate that Tomcat has initialized:
```text
Tomcat started on port 8080 (http) with context path '/'
Started CustomerChurnApplication in 5.086 seconds
```

---

## Application URLs & Navigation Map

Open any modern browser and visit:

| Page Name | URL | Description |
| :--- | :--- | :--- |
| **Executive Dashboard** | `http://localhost:8080/` or `/dashboard` | KPI stat tiles, Chart.js graphs, quick-action tables |
| **Customer Directory** | `http://localhost:8080/customers` | Searchable & filterable customer records table |
| **Add New Customer** | `http://localhost:8080/customers/new` | Validated customer registration form |
| **Customer Profile** | `http://localhost:8080/customers/{id}` | Profile details, feedback history, support ticket log |
| **Edit Customer** | `http://localhost:8080/customers/edit/{id}` | Pre-populated form to modify subscriber details |
| **Churn Analysis Suite** | `http://localhost:8080/analysis` | Deep analytics, contract/payment metrics, 20 SQL queries |
| **High Risk Workbench** | `http://localhost:8080/customers/high-risk` | Active accounts matching high-risk criteria with retention actions |
| **Churned Customers** | `http://localhost:8080/customers/churned` | Filtered directory showing only unsubscribed accounts |

---

## Sample End-to-End User Workflow

1. **Analyze High-Level Attrition**: Visit `http://localhost:8080/`. Observe the live churn rate (43.33%), total customers (30), churned (13), and high risk (11).
2. **Discover Correlation**: Inspect the **Customer Retention by Contract Type** chart. Notice that **92.86%** of churned customers are on **Month-to-Month** contracts, while **One-Year** and **Two-Year** contracts experience zero churn.
3. **Inspect High-Risk Active Customers**: Click **High Risk** in the navbar (`/customers/high-risk`). View customers paying high monthly bills ($70+) on month-to-month terms who have been with the company for under 12 months.
4. **Register a New Subscriber**: Click **Add Customer** (`/customers/new`). Enter customer details:
   - Name: `Aditi Rao`
   - Email: `aditi.rao@example.com`
   - Gender: `Female`, Age: `28`
   - Contract: `Month-to-Month`, Tenure: `3`
   - Monthly Charges: `82.00` (Notice total charges auto-computes to `$246.00`).
   - Payment: `Electronic Check`, Internet: `Fiber Optic`.
   - Click **Save Customer**.
5. **View Customer Profile**: Click the view icon next to Aditi Rao (`/customers/31`). Notice the badge displays `High Risk` and `Active`.
6. **Log Customer Feedback & Support**: In the Customer Details page:
   - Open **Add Feedback**, submit a rating of `2/5` with text `"Fiber speeds drop during office hours"`.
   - Open **Log Interaction**, log a `Technical Support` query with status `Escalated`.
7. **Perform Retention Update**: The retention specialist offers Aditi a 1-year contract at a discounted rate of `$65.00/month`. Click **Edit Customer**, change contract to `One-Year`, and save. Observe the risk badge transition from `High Risk` to `Low Risk`!

---

## College Viva Voce Questions & Answers

### 1. What is customer churn and why is it important to analyze?
**Answer**: Customer churn (attrition) is the percentage of customers who stop subscribing to or purchasing a company's services over a given time frame. Analyzing churn helps organizations identify dissatisfaction drivers, improve retention strategies, and maintain revenue, since acquiring new customers is significantly more expensive than retaining existing ones.

### 2. What are the key predictors of churn in this project?
**Answer**:
- **Contract Type**: Month-to-month contracts have the highest churn rate (92.86% in our dataset), while long-term contracts (1-year and 2-year) show high stability.
- **Tenure**: Customers in their first 6 to 12 months are at greatest risk of leaving.
- **Monthly Charges**: Churned customers had an average monthly bill of $86.05 compared to $67.72 for retained customers.
- **Support Services**: Customers without Technical Support (`tech_support = 'No'`) churn at a significantly higher rate.
- **Payment Method**: Customers paying via Electronic Check show the highest propensity to churn.

### 3. How does the application implement the clean layered architecture?
**Answer**:
- **Controller**: Manages incoming HTTP requests, orchestrates model data, and returns Thymeleaf template names.
- **Service**: Encapsulates core business rules, transactional logic, and DTO/entity transformations.
- **Repository**: Handles database persistence through Spring Data JPA abstraction and native SQL execution.
- **Entity**: Represents tables and relational mappings using JPA annotations.
- **DTO**: Safely receives user inputs with validation rules and transfers UI-specific aggregated metrics.
- **Exception**: Centralizes error handling via `@ControllerAdvice`.

### 4. What is the difference between JPA and Hibernate?
**Answer**: JPA (Jakarta Persistence API) is a standard specification defining object-relational mapping rules in Java. Hibernate is the actual ORM framework that implements the JPA specification. In Spring Boot, `spring-boot-starter-data-jpa` uses Hibernate under the hood as its default JPA provider.

### 5. Why did you use Spring Data JPA instead of plain JDBC?
**Answer**: Spring Data JPA eliminates boilerplate code (such as opening connections, creating statements, handling `ResultSet` mapping, and closing resources). It provides built-in CRUD operations, dynamic finder methods (e.g. `findByChurnStatus`), declarative transaction management via `@Transactional`, and reduces SQL injection risk through prepared statements.

### 6. Explain how the database triggers work in your project.
**Answer**:
- `trg_before_customer_insert`: A `BEFORE INSERT` trigger that automatically calculates `total_charges = monthly_charges * GREATEST(tenure_months, 1)` if the user did not supply a value.
- `trg_after_customer_churn_update`: An `AFTER UPDATE` trigger that detects when `OLD.churn_status <> NEW.churn_status` and writes an audit record into `customer_churn_log` with the customer ID, old status, new status, and timestamp.

### 7. What is a Database View and why did you create `customer_churn_summary`?
**Answer**: A View is a virtual table defined by an underlying SQL query. We created `customer_churn_summary` to encapsulate the complex `CASE` logic that classifies each customer into High, Medium, or Low Risk. This centralizes the risk logic inside MySQL so any reporting tool or external service gets consistent risk classifications without duplicating SQL code.

### 8. What is the difference between `GROUP BY` and `HAVING` in SQL?
**Answer**: `WHERE` filters rows before any grouping occurs. `GROUP BY` aggregates individual rows into summary rows based on common values. `HAVING` filters aggregated groups after `GROUP BY` has executed (demonstrated in Query 20: `GROUP BY customer_id HAVING COUNT(interaction_id) > 1`).

### 9. What are Database Indexes and where are they used here?
**Answer**: Indexes are specialized data structures (typically B-Trees) that allow the database engine to locate records without performing a full table scan. In this system, indexes are created on `churn_status`, `contract_type`, `payment_method`, `monthly_charges`, and foreign keys (`customer_id` in feedback and interactions) to optimize query search performance.

### 10. How does Thymeleaf bind form data to Java objects?
**Answer**: Thymeleaf uses `th:object="${customer}"` on the HTML form and `th:field="*{fieldName}"` on individual input elements. When the form is submitted via POST, Spring MVC automatically maps the HTTP request parameters to the corresponding fields of the `CustomerDto` backing object and triggers Jakarta Bean Validation.

---

## Future Enhancements

1. **Machine Learning Churn Prediction**: Integrate a Python Flask/FastAPI microservice running an XGBoost or Random Forest model to predict probabilistic churn percentages (0–100%) in real time.
2. **Automated Retention Campaigns**: Integrate Spring Mail / SendGrid to automatically dispatch promotional retention emails to customers classified as High Risk.
3. **Role-Based Access Control (RBAC)**: Implement Spring Security with JWT or Session authentication to separate Customer Support, Data Analyst, and Administrator roles.
4. **PDF / Excel Exporting**: Implement Apache POI / iText to export executive churn reports and high-risk customer audit sheets.
