-- Seed data for 6 customers with transactions spread across the last 3 months.
-- Dates use DATEADD so the data always falls within the current calculation window.

INSERT INTO transactions (customer_id, customer_name, transaction_date, amount) VALUES
    ('CUST001', 'Alice Johnson', DATEADD(MONTH, -2, CURRENT_DATE), 120.00),
    ('CUST001', 'Alice Johnson', DATEADD(MONTH, -2, CURRENT_DATE),  80.00),
    ('CUST001', 'Alice Johnson', DATEADD(MONTH, -1, CURRENT_DATE), 200.00),
    ('CUST001', 'Alice Johnson', DATEADD(MONTH, -1, CURRENT_DATE),  50.00),
    ('CUST001', 'Alice Johnson', CURRENT_DATE,                      110.00),
    ('CUST001', 'Alice Johnson', CURRENT_DATE,                      150.00);

INSERT INTO transactions (customer_id, customer_name, transaction_date, amount) VALUES
    ('CUST002', 'Bob Smith', DATEADD(MONTH, -2, CURRENT_DATE),  45.00),
    ('CUST002', 'Bob Smith', DATEADD(MONTH, -2, CURRENT_DATE), 130.00),
    ('CUST002', 'Bob Smith', DATEADD(MONTH, -1, CURRENT_DATE),  90.00),
    ('CUST002', 'Bob Smith', DATEADD(MONTH, -1, CURRENT_DATE),  75.00),
    ('CUST002', 'Bob Smith', CURRENT_DATE,                      160.00);

INSERT INTO transactions (customer_id, customer_name, transaction_date, amount) VALUES
    ('CUST003', 'Carol Williams', DATEADD(MONTH, -2, CURRENT_DATE),  55.00),
    ('CUST003', 'Carol Williams', DATEADD(MONTH, -1, CURRENT_DATE), 100.00),
    ('CUST003', 'Carol Williams', DATEADD(MONTH, -1, CURRENT_DATE), 200.00),
    ('CUST003', 'Carol Williams', CURRENT_DATE,                       30.00),
    ('CUST003', 'Carol Williams', CURRENT_DATE,                       95.00);

INSERT INTO transactions (customer_id, customer_name, transaction_date, amount) VALUES
    ('CUST004', 'David Brown', DATEADD(MONTH, -2, CURRENT_DATE), 250.00),
    ('CUST004', 'David Brown', DATEADD(MONTH, -1, CURRENT_DATE), 180.00),
    ('CUST004', 'David Brown', DATEADD(MONTH, -1, CURRENT_DATE),  65.00),
    ('CUST004', 'David Brown', CURRENT_DATE,                      110.00);

-- Eve has all transactions at or below $50, so she earns 0 points
INSERT INTO transactions (customer_id, customer_name, transaction_date, amount) VALUES
    ('CUST005', 'Eve Adams', DATEADD(MONTH, -2, CURRENT_DATE), 30.00),
    ('CUST005', 'Eve Adams', DATEADD(MONTH, -1, CURRENT_DATE), 45.00),
    ('CUST005', 'Eve Adams', CURRENT_DATE,                      50.00);

-- Frank has boundary-value transactions all in one month
INSERT INTO transactions (customer_id, customer_name, transaction_date, amount) VALUES
    ('CUST006', 'Frank Miller', DATEADD(MONTH, -2, CURRENT_DATE),  51.00),
    ('CUST006', 'Frank Miller', DATEADD(MONTH, -2, CURRENT_DATE), 100.00),
    ('CUST006', 'Frank Miller', DATEADD(MONTH, -2, CURRENT_DATE), 101.00);
