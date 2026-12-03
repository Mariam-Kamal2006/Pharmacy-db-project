# Pharmacy Management System (Oracle Database Project)

A university database project that models a pharmacy: medicines, categories,
suppliers, customers, employees, sales, and purchases.

## Tech Stack
- Oracle Database
- Oracle SQL Developer (SQL & PL/SQL)
- Oracle Forms & Reports Builder (GUI)
- draw.io (ERD)

## Database Design
8 tables: CATEGORY, MEDICINE, SUPPLIER, CUSTOMER, EMPLOYEE, SALE,
SALE_DETAILS, PURCHASE.

ERD (Chen notation): see [`docs/Pharmacy_ERD.drawio`](https://viewer.diagrams.net/?tags=%7B%7D&lightbox=1&viewer-ui=modern&highlight=0000ff&edit=_blank&layers=1&nav=1&title=pharmacy.drawio&dark=auto#Uhttps%3A%2F%2Fdrive.google.com%2Fuc%3Fid%3D10Pzeclw3askxvjWt_XtDpxtHVnEyXN0t%26export%3Ddownload))
Normalization:see[`docs/Pharmacy_Normalization.drawio`](https://viewer.diagrams.net/?tags=%7B%7D&lightbox=1&viewer-ui=modern&highlight=0000ff&edit=_blank&layers=1&nav=1&title=pharmacy.drawio&page-id=AXaDolZhdy9p9o-NNdDe&dark=auto#Uhttps%3A%2F%2Fdrive.google.com%2Fuc%3Fid%3D10Pzeclw3askxvjWt_XtDpxtHVnEyXN0t%26export%3Ddownload)
## Project Structure
- `docs/` : ERD and normalization documents
- `sql/` : table creation, sample data, views, procedures, functions, triggers
- `forms/` : Oracle Forms files (.fmb)
- `reports/` : Oracle Reports files (.rdf)

## Progress
- [x] ERD
- [x] Normalization
- [ ] Tables, constraints, and sample data
- [ ] Views, procedures, functions, triggers
- [ ] Forms and reports

## How to Run
1. Create a user/schema for the project in Oracle.
2. Run the files in `sql/` in numbered order (`01_create_tables.sql`, ...).
3. Open the forms and reports and update the database connection.

## Author
Mariam Kamal
