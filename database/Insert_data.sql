

INSERT INTO CATEGORY (category_id, category_name)
VALUES (1, 'Painkillers');

INSERT INTO CATEGORY (category_id, category_name)
VALUES (2, 'Antibiotics');

INSERT INTO CATEGORY (category_id, category_name)
VALUES (3, 'Vitamins');

INSERT INTO CATEGORY (category_id, category_name)
VALUES (4, 'Cold & Flu');

INSERT INTO CATEGORY (category_id, category_name)
VALUES (5, 'Skin Care');



INSERT INTO SUPPLIER (supplier_id, phone, supplier_name, address)
VALUES (1, '01234567891', 'Pharma Supply Co.', 'Cairo');

INSERT INTO SUPPLIER (supplier_id, phone, supplier_name, address)
VALUES (2, '01223456709', 'Delta Med', 'Tanta');

INSERT INTO SUPPLIER (supplier_id, phone, supplier_name, address)
VALUES (3, '01123456789', 'Nile Health', 'Shebin El Kom');

INSERT INTO SUPPLIER (supplier_id, phone, supplier_name, address)
VALUES (4, '01523456789', 'Care Distributors', 'Alexandria');

INSERT INTO SUPPLIER (supplier_id, phone, supplier_name, address)
VALUES (5, '01023456709', 'Apex Pharma Trade', 'Mansoura');



INSERT INTO CUSTOMER (customer_id, phone, customer_name, address)
VALUES (1, '01023478437', 'Mariam Ahmed', 'Ashmone');

INSERT INTO CUSTOMER (customer_id, phone, customer_name, address)
VALUES (2, '01125346789', 'Mariam Elshermy', 'Menoufi');

INSERT INTO CUSTOMER (customer_id, phone, customer_name, address)
VALUES (3, '01243658790', 'Fatma Ali', 'Cairo');

INSERT INTO CUSTOMER (customer_id, phone, customer_name, address)
VALUES (4, '01587965342', 'Lamiaa Kames', 'Tanta');

INSERT INTO CUSTOMER (customer_id, phone, customer_name, address)
VALUES (5, '01223456789', 'Manar Farouq', 'Alexandria');


INSERT INTO EMPLOYEE
(employee_id, employee_name, job_title, hire_date, salary)
VALUES (1, 'Heba Ali', 'Pharmacist',
TO_DATE('09/11/2024','DD/MM/YYYY'), 11000);

INSERT INTO EMPLOYEE
(employee_id, employee_name, job_title, hire_date, salary)
VALUES (2, 'Mariam Mohammed', 'Cashier',
TO_DATE('02/04/2025','DD/MM/YYYY'), 8000);

INSERT INTO EMPLOYEE
(employee_id, employee_name, job_title, hire_date, salary)
VALUES (3, 'Mohammed Kamal', 'Pharmacist',
TO_DATE('17/06/2025','DD/MM/YYYY'), 7500);

INSERT INTO EMPLOYEE
(employee_id, employee_name, job_title, hire_date, salary)
VALUES (4, 'Fatma Salah', 'Inventory Clerk',
TO_DATE('16/08/2025','DD/MM/YYYY'), 6000);

INSERT INTO EMPLOYEE
(employee_id, employee_name, job_title, hire_date, salary)
VALUES (5, 'Ali Noor', 'Assistant Pharmacist',
TO_DATE('11/10/2026','DD/MM/YYYY'), 5000);



INSERT INTO MEDICINE
(medicine_id, price, medicine_name, category_id, stock_quantity)
VALUES (1, 30, 'Panadol', 1, 48);

INSERT INTO MEDICINE
(medicine_id, price, medicine_name, category_id, stock_quantity)
VALUES (2, 100, 'Augmentin 1g', 2, 36);

INSERT INTO MEDICINE
(medicine_id, price, medicine_name, category_id, stock_quantity)
VALUES (3, 48, 'Vitamin C 1000', 3, 53);

INSERT INTO MEDICINE
(medicine_id, price, medicine_name, category_id, stock_quantity)
VALUES (4, 123, 'Congestal', 4, 29);

INSERT INTO MEDICINE
(medicine_id, price, medicine_name, category_id, stock_quantity)
VALUES (5, 34, 'Panthenol Cream', 5, 71);


INSERT INTO PURCHASE
(purchase_id, purchase_date, supplier_id)
VALUES (1, TO_DATE('01/11/2025','DD/MM/YYYY'), 1);

INSERT INTO PURCHASE
(purchase_id, purchase_date, supplier_id)
VALUES (2, TO_DATE('15/11/2025','DD/MM/YYYY'), 2);

INSERT INTO PURCHASE
(purchase_id, purchase_date, supplier_id)
VALUES (3, TO_DATE('20/11/2025','DD/MM/YYYY'), 3);

INSERT INTO PURCHASE
(purchase_id, purchase_date, supplier_id)
VALUES (4, TO_DATE('25/11/2025','DD/MM/YYYY'), 4);

INSERT INTO PURCHASE
(purchase_id, purchase_date, supplier_id)
VALUES (5, TO_DATE('28/11/2025','DD/MM/YYYY'), 5);



INSERT INTO SALE
(sale_id, sale_date, customer_id, employee_id)
VALUES (1, TO_DATE('01/12/2025','DD/MM/YYYY'), 1, 1);

INSERT INTO SALE
(sale_id, sale_date, customer_id, employee_id)
VALUES (2, TO_DATE('20/01/2026','DD/MM/YYYY'), 2, 2);

INSERT INTO SALE
(sale_id, sale_date, customer_id, employee_id)
VALUES (3, TO_DATE('03/04/2026','DD/MM/YYYY'), 3, 3);

INSERT INTO SALE
(sale_id, sale_date, customer_id, employee_id)
VALUES (4, TO_DATE('05/06/2026','DD/MM/YYYY'), 4, 2);

INSERT INTO SALE
(sale_id, sale_date, customer_id, employee_id)
VALUES (5, TO_DATE('11/11/2026','DD/MM/YYYY'), 5, 5);



INSERT INTO PURCHASE_DETAILS
(purchase_details_id, purchase_id, quantity, medicine_id, expiry_date, unit_cost)
VALUES (1, 1, 50, 1, TO_DATE('01/01/2027','DD/MM/YYYY'), 25);

INSERT INTO PURCHASE_DETAILS
(purchase_details_id, purchase_id, quantity, medicine_id, expiry_date, unit_cost)
VALUES (2, 2, 40, 2, TO_DATE('02/02/2027','DD/MM/YYYY'), 80);

INSERT INTO PURCHASE_DETAILS
(purchase_details_id, purchase_id, quantity, medicine_id, expiry_date, unit_cost)
VALUES (3, 3, 60, 3, TO_DATE('03/03/2027','DD/MM/YYYY'), 30);

INSERT INTO PURCHASE_DETAILS
(purchase_details_id, purchase_id, quantity, medicine_id, expiry_date, unit_cost)
VALUES (4, 4, 30, 4, TO_DATE('04/06/2027','DD/MM/YYYY'), 100);

INSERT INTO PURCHASE_DETAILS
(purchase_details_id, purchase_id, quantity, medicine_id, expiry_date, unit_cost)
VALUES (5, 5, 80, 5, TO_DATE('06/12/2027','DD/MM/YYYY'), 28);




INSERT INTO SALE_DETAILS
(sale_details_id, medicine_id, sale_id, unit_price, quantity)
VALUES (1, 1, 1, 30, 2);

INSERT INTO SALE_DETAILS
(sale_details_id, medicine_id, sale_id, unit_price, quantity)
VALUES (2, 2, 2, 100, 4);

INSERT INTO SALE_DETAILS
(sale_details_id, medicine_id, sale_id, unit_price, quantity)
VALUES (3, 3, 3, 48, 7);

INSERT INTO SALE_DETAILS
(sale_details_id, medicine_id, sale_id, unit_price, quantity)
VALUES (4, 4, 4, 123, 1);

INSERT INTO SALE_DETAILS
(sale_details_id, medicine_id, sale_id, unit_price, quantity)
VALUES (5, 5, 5, 34, 9);


COMMIT;
