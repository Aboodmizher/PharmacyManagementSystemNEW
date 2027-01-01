# Pharmacy Management System

Java Swing desktop application (Maven, Java 17) - Visual Programming course, Al-Zaytoonah University of Jordan.

## Features
- Login (hashed passwords, lockout after 3 failed attempts), Create Account, Forgot Password (simulated email code)
- Dashboard with live statistics, recent sales, low-stock list and medicine search
- Patients and Doctors directory: search, filter, add, view, edit, delete
- Inventory: add / update / delete medicines, low-stock and expiry status
- New Sale: cart, discount, stock deduction, receipt and invoice numbers
- Reports: sales by date range, inventory report, export to CSV
- User management (administrator only)
- Input validation on every form (invalid fields are marked in red with a clear message)
- Data persistence in text files inside the `data/` folder (created on first run)

## Run
Open the project in NetBeans and run `pharmacy.Main` (or `mvn compile exec:java -Dexec.mainClass=pharmacy.Main`).

Default login: `admin` / `admin123`

To use another data folder: `-Dpharmacy.data=myfolder`.

## Tests
`src/test/java/pharmacy/LogicTest.java` (plain Java, run its `main`) checks validation, persistence, hashing and sale rules.
