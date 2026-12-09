# Pharmacy Management System

##  Project Overview

The **Pharmacy Management System** is a desktop application developed using JavaFX and Oracle Database. It is designed to manage the daily operations of a pharmacy, including medicines, categories, suppliers, customers, employees, purchases, and sales.

The system provides an organized way to store, retrieve, update, and delete pharmacy records while maintaining relationships between database tables.

##  Project Objectives

- Manage medicine information and available quantities.
- Organize medicines into categories.
- Store supplier and customer information.
- Manage employee records.
- Record purchases and purchase details.
- Record sales and sale details.
- Generate sales and purchase reports.
- Maintain data consistency using primary keys and foreign keys.

##  Technologies Used

- **Java** – Application programming language.
- **JavaFX** – Graphical User Interface (GUI).
- **Oracle Database** – Database management system.
- **SQL** – Database creation and data manipulation.
- **JDBC** – Connecting Java to Oracle Database.
- **Maven** – Project dependency management and build tool.

##  Database Structure

The database consists of nine main tables:

| Table | Description |
|---|---|
| CATEGORY | Stores medicine categories. |
| SUPPLIER | Stores supplier information. |
| EMPLOYEE | Stores employee information. |
| CUSTOMER | Stores customer information. |
| MEDICINE | Stores medicine details, prices, quantities, expiry dates, and categories. |
| PURCHASE | Stores purchase transaction information. |
| PURCHASE_DETAILS | Stores the medicines and quantities included in each purchase. |
| SALE | Stores sales transaction information. |
| SALE_DETAILS | Stores the medicines and quantities included in each sale. |

##  Database Design & Documentation

The following diagrams and documents illustrate the database design and normalization process of the Pharmacy Management System.

### 1. Entity Relationship Diagram (ERD)
- **ERD Diagram:**  see [docs/Pharmacy_ERD.drawio](https://viewer.diagrams.net/?tags=%7B%7D&lightbox=1&viewer-ui=modern&highlight=0000ff&edit=_blank&layers=1&nav=1&title=pharmacy.drawio&dark=auto#Uhttps%3A%2F%2Fdrive.google.com%2Fuc%3Fid%3D10Pzeclw3askxvjWt_XtDpxtHVnEyXN0t%26export%3Ddownload)
### 2. Database Normalization
- **Normalization Document / Diagram:** see [docs/Pharmacy_Normalization.drawio](https://app.diagrams.net/?tags=%7B%7D&lightbox=1&viewer-ui=modern&highlight=0000ff&edit=_blank&layers=1&nav=1&page-id=AXaDolZhdy9p9o-NNdDe&dark=auto#HMariam-Kamal2006%2FPharmacy-db-project%2Fmain%2FNormalizationDiagram.drawio.png)

### Database Relationships

- Each medicine belongs to one category.
- Each purchase is associated with one supplier.
- Each purchase can contain multiple purchase details.
- Each purchase detail references one medicine.
- Each sale is associated with one customer and one employee.
- Each sale can contain multiple sale details.
- Each sale detail references one medicine.

##  Main Features

- Add, view, update, and delete records.
- Manage medicines and their expiry dates.
- Manage categories, suppliers, customers, and employees.
- Record purchase transactions.
- Record sales transactions.
- Navigate between database records.
- Generate sales and purchase reports.

##  Installation and Setup

### 1. Prerequisites

Make sure you have installed:

- JDK 21 or a compatible Java version.
- JavaFX 21.
- Oracle Database.
- Maven.
- An IDE such as IntelliJ IDEA, NetBeans, or VS Code.

### 2. Create the Database

1. Open Oracle SQL Developer.
2. Connect to your Oracle database.
3. Execute the project's SQL script to create the nine tables.
4. Make sure the tables are created successfully.

### 3. Configure Database Connection

Update the database connection settings in `DBConnection.java`:

```java
String url = "jdbc:oracle:thin:@//localhost:1521/XEPDB1";
String username = "YOUR_USERNAME";
String password = "YOUR_PASSWORD";
```

Replace the username and password with your Oracle database credentials.

Make sure the connection URL matches your Oracle database service name and port.

### 4. Run the Application

Open the project in your IDE and run it using Maven:

```bash
mvn clean javafx:run
```

Alternatively, run the main JavaFX application class from your IDE.

## 📂 Project Structure

```text
PharmacyManagementSystem/
│
├── src/
│   └── main/
│       ├── java/
│       │   └── ...
│       └── resources/
│           └── ...
│
├── pom.xml
├── README.md
└── database/
│    └── create_tables.sql
│
└──diagrams
│    ├──NormalizationDiagram.drawio.png
│    └── pharmacy-ERD.drawio.png
└── README.md
```
*The structure above is a general project layout. Adjust it to match the actual folders and package names.*

##  Data Integrity

The database uses:

- **Primary Keys (PK)** to uniquely identify records.
- **Foreign Keys (FK)** to maintain relationships between tables.
- **NOT NULL Constraints** to ensure required data is entered.
- **UNIQUE Constraints** to prevent duplicate values.
- **CHECK Constraints** to validate prices, quantities, and salaries.
- **DEFAULT Values** for selected dates and quantities.

##  Project Information

**Project Name:** Pharmacy Management System

**Application Type:** Desktop Application

**Backend:** Java

**User Interface:** JavaFX

**Database:** Oracle Database

---

