package pharmacy;

import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * The data layer. All users, doctors, patients, medicines and sales are kept in memory and saved to
 * text files in the "data" folder after every change, so nothing is lost when the program is closed.
 * On the very first run the files do not exist yet, so a small set of sample data is created.
 */
public final class DataStore {

    public static final int LOW_STOCK_LIMIT = 20;
    public static final int EXPIRING_DAYS = 60;
    public static final String ROLE_PHARMACIST = "Pharmacist";
    public static final String ROLE_STAFF = "Pharmacy Staff";
    public static final String ROLE_ADMIN = "System Administrator";

    /** The shared instance. The data folder can be changed with -Dpharmacy.data=folder. */
    public static final DataStore I = new DataStore(new FileDb(Paths.get(System.getProperty("pharmacy.data", "data"))));

    public record User(String fullName, String username, String email, String phone, String passwordHash, String role) { }
    public record Doctor(String id, String name, String phone, String specialty) { }
    public record Patient(String fileNo, String name, String phone, String dob, String gender, String doctor,
                          String email, String insurance, String address, String notes) { }
    public record Medicine(String name, int qty, double price, LocalDate expiry) { }
    public record SaleItem(String medicine, int qty, double unitPrice) {
        public double total() { return round2(qty * unitPrice); }
    }
    public record Sale(String invoice, LocalDateTime time, String patient, String cashier,
                       double discountPct, double total, List<SaleItem> items) { }

    private final FileDb db;
    private final List<User> users = new ArrayList<>();
    private final List<Doctor> doctors = new ArrayList<>();
    private final List<Patient> patients = new ArrayList<>();
    private final List<Medicine> medicines = new ArrayList<>();
    private final List<Sale> sales = new ArrayList<>();

    /** The user who is logged in (null on the login screens). */
    public volatile User currentUser;

    DataStore(FileDb db) {
        this.db = db;
        if (!db.exists("users.tsv")) seed();
        else load();
    }

    public static double round2(double v) { return Math.round(v * 100.0) / 100.0; }

    // ------------------------------------------------------------------ loading / saving
    private void load() {
        for (String[] r : db.read("users.tsv")) users.add(new User(r[0], r[1], r[2], r[3], r[4], r[5]));
        for (String[] r : db.read("doctors.tsv")) doctors.add(new Doctor(r[0], r[1], r[2], r[3]));
        for (String[] r : db.read("patients.tsv"))
            patients.add(new Patient(r[0], r[1], r[2], r[3], r[4], r[5], r[6], r[7], r[8], r[9]));
        for (String[] r : db.read("medicines.tsv"))
            medicines.add(new Medicine(r[0], Integer.parseInt(r[1]), Double.parseDouble(r[2]), LocalDate.parse(r[3])));
        List<String[]> items = db.read("sale_items.tsv");
        for (String[] r : db.read("sales.tsv")) {
            List<SaleItem> list = new ArrayList<>();
            for (String[] it : items)
                if (it[0].equals(r[0])) list.add(new SaleItem(it[1], Integer.parseInt(it[2]), Double.parseDouble(it[3])));
            sales.add(new Sale(r[0], LocalDateTime.parse(r[1]), r[2], r[3], Double.parseDouble(r[4]), Double.parseDouble(r[5]), list));
        }
    }

    private void saveUsers() {
        List<String[]> rows = new ArrayList<>();
        for (User u : users) rows.add(new String[]{u.fullName(), u.username(), u.email(), u.phone(), u.passwordHash(), u.role()});
        db.write("users.tsv", rows);
    }

    private void saveDoctors() {
        List<String[]> rows = new ArrayList<>();
        for (Doctor d : doctors) rows.add(new String[]{d.id(), d.name(), d.phone(), d.specialty()});
        db.write("doctors.tsv", rows);
    }

    private void savePatients() {
        List<String[]> rows = new ArrayList<>();
        for (Patient p : patients)
            rows.add(new String[]{p.fileNo(), p.name(), p.phone(), p.dob(), p.gender(), p.doctor(), p.email(), p.insurance(), p.address(), p.notes()});
        db.write("patients.tsv", rows);
    }

    private void saveMedicines() {
        List<String[]> rows = new ArrayList<>();
        for (Medicine m : medicines)
            rows.add(new String[]{m.name(), String.valueOf(m.qty()), String.valueOf(m.price()), m.expiry().toString()});
        db.write("medicines.tsv", rows);
    }

    private void saveSales() {
        List<String[]> rows = new ArrayList<>(), itemRows = new ArrayList<>();
        for (Sale s : sales) {
            rows.add(new String[]{s.invoice(), s.time().toString(), s.patient(), s.cashier(),
                    String.valueOf(s.discountPct()), String.valueOf(s.total())});
            for (SaleItem i : s.items())
                itemRows.add(new String[]{s.invoice(), i.medicine(), String.valueOf(i.qty()), String.valueOf(i.unitPrice())});
        }
        db.write("sales.tsv", rows);
        db.write("sale_items.tsv", itemRows);
    }

    private void seed() {
        users.add(new User("Admin User", "admin", "admin@pharmacy.jo", "0790000000", Security.hash("admin123"), ROLE_ADMIN));
        doctors.add(new Doctor("D001", "Dr. Sami Haddad", "0791110001", "General Medicine"));
        doctors.add(new Doctor("D002", "Dr. Nour Al-Khatib", "0781110002", "Pediatrics"));
        doctors.add(new Doctor("D003", "Dr. Fadi Mansour", "0771110003", "Cardiology"));
        doctors.add(new Doctor("D004", "Dr. Lina Qasem", "0791110004", "Dermatology"));
        doctors.add(new Doctor("D005", "Dr. Tariq Salem", "0781110005", "Endocrinology"));
        patients.add(new Patient("P-1001", "Ahmad Khalil", "0795551201", "1985-03-14", "Male", "Dr. Sami Haddad", "ahmad.k@mail.com", "INS-77120", "Amman, Jabal Amman", "Hypertension"));
        patients.add(new Patient("P-1002", "Layla Haddad", "0785551202", "1992-07-02", "Female", "Dr. Nour Al-Khatib", "layla.h@mail.com", "INS-77121", "Amman, Khalda", ""));
        patients.add(new Patient("P-1003", "Omar Nasser", "0775551203", "1978-11-23", "Male", "Dr. Fadi Mansour", "", "INS-77122", "Zarqa", "Allergic to penicillin"));
        patients.add(new Patient("P-1004", "Sara Mansour", "0795551204", "2001-01-30", "Female", "Dr. Lina Qasem", "sara.m@mail.com", "", "Irbid", ""));
        patients.add(new Patient("P-1005", "Yousef Abbadi", "0785551205", "1966-09-09", "Male", "Dr. Tariq Salem", "", "INS-77125", "Amman, Sweileh", "Diabetic"));
        patients.add(new Patient("P-1006", "Rania Salem", "0775551206", "1989-05-18", "Female", "Dr. Sami Haddad", "rania.s@mail.com", "INS-77126", "Madaba", ""));
        LocalDate t = LocalDate.now();
        medicines.add(new Medicine("Panadol 500mg", 120, 1.50, t.plusMonths(14)));
        medicines.add(new Medicine("Amoxicillin 500mg", 14, 4.25, t.plusMonths(3)));
        medicines.add(new Medicine("Augmentin 1g", 9, 8.90, t.plusMonths(8)));
        medicines.add(new Medicine("Ventolin Inhaler", 6, 6.75, t.plusMonths(11)));
        medicines.add(new Medicine("Brufen 400mg", 85, 2.10, t.plusMonths(20)));
        medicines.add(new Medicine("Omeprazole 20mg", 18, 3.40, t.plusMonths(9)));
        medicines.add(new Medicine("Insulin Mixtard", 5, 12.00, t.plusDays(40)));
        medicines.add(new Medicine("Cetirizine 10mg", 60, 1.80, t.plusMonths(16)));
        medicines.add(new Medicine("Metformin 850mg", 11, 2.60, t.plusMonths(7)));
        medicines.add(new Medicine("Cough Syrup", 30, 3.25, t.minusDays(10)));
        LocalDateTime now = LocalDateTime.now().withSecond(0).withNano(0);
        sales.add(sale("INV-1001", now.minusDays(2).withHour(10), "", "admin", 0, new SaleItem("Panadol 500mg", 5, 1.50), new SaleItem("Brufen 400mg", 5, 2.10)));
        sales.add(sale("INV-1002", now.minusDays(1).withHour(12), "P-1001", "admin", 0, new SaleItem("Metformin 850mg", 3, 2.60)));
        sales.add(sale("INV-1003", now.minusHours(3), "P-1002", "admin", 0, new SaleItem("Augmentin 1g", 1, 8.90)));
        sales.add(sale("INV-1004", now.minusHours(2), "", "admin", 5, new SaleItem("Cetirizine 10mg", 10, 1.80), new SaleItem("Panadol 500mg", 4, 1.50)));
        sales.add(sale("INV-1005", now.minusHours(1), "P-1005", "admin", 0, new SaleItem("Insulin Mixtard", 2, 12.00)));
        saveUsers(); saveDoctors(); savePatients(); saveMedicines(); saveSales();
    }

    private static Sale sale(String inv, LocalDateTime time, String patient, String cashier, double disc, SaleItem... items) {
        double sub = 0;
        for (SaleItem i : items) sub += i.total();
        return new Sale(inv, time, patient, cashier, disc, round2(sub * (1 - disc / 100.0)), List.of(items));
    }

    // ------------------------------------------------------------------ users
    public synchronized List<User> users() { return new ArrayList<>(users); }

    public synchronized User findUser(String username) {
        return users.stream().filter(u -> u.username().equalsIgnoreCase(username)).findFirst().orElse(null);
    }

    public synchronized User findByEmail(String email) {
        return users.stream().filter(u -> u.email().equalsIgnoreCase(email)).findFirst().orElse(null);
    }

    public synchronized User login(String username, String password) {
        User u = findUser(username);
        return u != null && Security.verify(password, u.passwordHash()) ? u : null;
    }

    public synchronized void addUser(String fullName, String username, String email, String phone, String password, String role) {
        if (findUser(username) != null) throw new IllegalArgumentException("This username is already taken.");
        if (findByEmail(email) != null) throw new IllegalArgumentException("An account with this email already exists.");
        users.add(new User(fullName.trim(), username.trim(), email.trim(), phone.trim(), Security.hash(password), role));
        saveUsers();
    }

    public synchronized void changePassword(String username, String newPassword) {
        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);
            if (u.username().equalsIgnoreCase(username)) {
                users.set(i, new User(u.fullName(), u.username(), u.email(), u.phone(), Security.hash(newPassword), u.role()));
                saveUsers();
                return;
            }
        }
        throw new IllegalArgumentException("User not found.");
    }

    public synchronized void changeRole(String username, String role) {
        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);
            if (u.username().equalsIgnoreCase(username)) {
                if (ROLE_ADMIN.equals(u.role()) && !ROLE_ADMIN.equals(role) && countAdmins() <= 1)
                    throw new IllegalArgumentException("There must be at least one System Administrator.");
                users.set(i, new User(u.fullName(), u.username(), u.email(), u.phone(), u.passwordHash(), role));
                saveUsers();
                if (currentUser != null && currentUser.username().equalsIgnoreCase(username)) currentUser = users.get(i);
                return;
            }
        }
        throw new IllegalArgumentException("User not found.");
    }

    public synchronized void deleteUser(String username) {
        User u = findUser(username);
        if (u == null) throw new IllegalArgumentException("User not found.");
        if (currentUser != null && currentUser.username().equalsIgnoreCase(username))
            throw new IllegalArgumentException("You cannot delete the account you are logged in with.");
        if (ROLE_ADMIN.equals(u.role()) && countAdmins() <= 1)
            throw new IllegalArgumentException("There must be at least one System Administrator.");
        users.remove(u);
        saveUsers();
    }

    private long countAdmins() { return users.stream().filter(u -> ROLE_ADMIN.equals(u.role())).count(); }

    // ------------------------------------------------------------------ doctors
    public synchronized List<Doctor> doctors() { return new ArrayList<>(doctors); }

    public synchronized List<String> doctorNames() { return doctors.stream().map(Doctor::name).toList(); }

    public synchronized Doctor addDoctor(String name, String phone, String specialty) {
        checkDoctorName(name, null);
        int max = 0;
        for (Doctor d : doctors) max = Math.max(max, Integer.parseInt(d.id().replaceAll("\\D", "")));
        Doctor d = new Doctor(String.format("D%03d", max + 1), name.trim(), phone.trim(), specialty.trim());
        doctors.add(d);
        saveDoctors();
        return d;
    }

    public synchronized void updateDoctor(Doctor updated) {
        for (int i = 0; i < doctors.size(); i++) {
            Doctor old = doctors.get(i);
            if (old.id().equals(updated.id())) {
                checkDoctorName(updated.name(), updated.id());
                doctors.set(i, updated);
                if (!old.name().equals(updated.name())) {            // keep patients linked to the renamed doctor
                    for (int k = 0; k < patients.size(); k++) {
                        Patient p = patients.get(k);
                        if (p.doctor().equals(old.name())) patients.set(k, withDoctor(p, updated.name()));
                    }
                    savePatients();
                }
                saveDoctors();
                return;
            }
        }
        throw new IllegalArgumentException("Doctor not found.");
    }

    public synchronized void deleteDoctor(String id) {
        Doctor d = doctors.stream().filter(x -> x.id().equals(id)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found."));
        long used = patients.stream().filter(p -> p.doctor().equals(d.name())).count();
        if (used > 0) throw new IllegalArgumentException(d.name() + " is linked to " + used + " patient(s). Change those patients first.");
        doctors.remove(d);
        saveDoctors();
    }

    private void checkDoctorName(String name, String exceptId) {
        for (Doctor d : doctors)
            if (d.name().equalsIgnoreCase(name.trim()) && !d.id().equals(exceptId))
                throw new IllegalArgumentException("A doctor with this name already exists.");
    }

    private static Patient withDoctor(Patient p, String doctor) {
        return new Patient(p.fileNo(), p.name(), p.phone(), p.dob(), p.gender(), doctor, p.email(), p.insurance(), p.address(), p.notes());
    }

    // ------------------------------------------------------------------ patients
    public synchronized List<Patient> patients() { return new ArrayList<>(patients); }

    public synchronized Patient findPatient(String fileNo) {
        return patients.stream().filter(p -> p.fileNo().equalsIgnoreCase(fileNo)).findFirst().orElse(null);
    }

    public synchronized boolean fileNoTaken(String fileNo) { return findPatient(fileNo) != null; }

    public synchronized String nextFileNo() {
        int max = 1000;
        for (Patient p : patients) {
            try { max = Math.max(max, Integer.parseInt(p.fileNo().replaceAll("\\D", ""))); }
            catch (NumberFormatException ignored) { }
        }
        return "P-" + (max + 1);
    }

    public synchronized void addPatient(Patient p) {
        if (fileNoTaken(p.fileNo())) throw new IllegalArgumentException("File number " + p.fileNo() + " already exists.");
        patients.add(p);
        savePatients();
    }

    public synchronized void updatePatient(Patient p) {
        for (int i = 0; i < patients.size(); i++)
            if (patients.get(i).fileNo().equalsIgnoreCase(p.fileNo())) {
                patients.set(i, p);
                savePatients();
                return;
            }
        throw new IllegalArgumentException("Patient not found.");
    }

    public synchronized void deletePatient(String fileNo) {
        Patient p = findPatient(fileNo);
        if (p == null) throw new IllegalArgumentException("Patient not found.");
        patients.remove(p);
        savePatients();
    }

    // ------------------------------------------------------------------ medicines
    public synchronized List<Medicine> medicines() {
        List<Medicine> list = new ArrayList<>(medicines);
        list.sort(Comparator.comparing(m -> m.name().toLowerCase(Locale.ROOT)));
        return list;
    }

    public synchronized Medicine findMedicine(String name) {
        return medicines.stream().filter(m -> m.name().equalsIgnoreCase(name)).findFirst().orElse(null);
    }

    public synchronized void addMedicine(Medicine m) {
        if (findMedicine(m.name()) != null) throw new IllegalArgumentException("A medicine with this name already exists.");
        medicines.add(m);
        saveMedicines();
    }

    public synchronized void updateMedicine(String oldName, Medicine m) {
        for (int i = 0; i < medicines.size(); i++) {
            if (medicines.get(i).name().equalsIgnoreCase(oldName)) {
                Medicine other = findMedicine(m.name());
                if (other != null && !other.name().equalsIgnoreCase(oldName))
                    throw new IllegalArgumentException("A medicine with this name already exists.");
                medicines.set(i, m);
                saveMedicines();
                return;
            }
        }
        throw new IllegalArgumentException("Medicine not found.");
    }

    public synchronized void deleteMedicine(String name) {
        Medicine m = findMedicine(name);
        if (m == null) throw new IllegalArgumentException("Medicine not found.");
        medicines.remove(m);
        saveMedicines();
    }

    public static boolean isExpired(Medicine m) { return m.expiry().isBefore(LocalDate.now()); }

    public static String status(Medicine m) {
        if (isExpired(m)) return "Expired";
        if (m.qty() == 0) return "Out of stock";
        if (m.qty() <= LOW_STOCK_LIMIT) return "Low stock";
        if (!m.expiry().isAfter(LocalDate.now().plusDays(EXPIRING_DAYS))) return "Expires soon";
        return "OK";
    }

    public synchronized List<Medicine> lowStock() {
        return medicines.stream().filter(m -> m.qty() <= LOW_STOCK_LIMIT && !isExpired(m))
                .sorted(Comparator.comparingInt(Medicine::qty)).collect(Collectors.toList());
    }

    // ------------------------------------------------------------------ sales
    public synchronized Sale completeSale(List<SaleItem> cart, String patientFileNo, String cashier, double discountPct) {
        if (cart.isEmpty()) throw new IllegalArgumentException("The cart is empty.");
        if (discountPct < 0 || discountPct > 50) throw new IllegalArgumentException("Discount must be between 0 and 50.");
        if (patientFileNo != null && !patientFileNo.isEmpty() && findPatient(patientFileNo) == null)
            throw new IllegalArgumentException("Patient not found.");
        double sub = 0;
        for (SaleItem it : cart) {                                       // check everything before changing anything
            Medicine m = findMedicine(it.medicine());
            if (m == null) throw new IllegalArgumentException(it.medicine() + " is no longer in the inventory.");
            if (isExpired(m)) throw new IllegalArgumentException(m.name() + " is expired and cannot be sold.");
            if (it.qty() <= 0) throw new IllegalArgumentException("Quantity must be at least 1.");
            if (it.qty() > m.qty()) throw new IllegalArgumentException("Not enough stock for " + m.name() + ". Available: " + m.qty());
            sub += it.qty() * m.price();
        }
        List<SaleItem> saved = new ArrayList<>();
        for (SaleItem it : cart) {
            Medicine m = findMedicine(it.medicine());
            int idx = medicines.indexOf(m);
            medicines.set(idx, new Medicine(m.name(), m.qty() - it.qty(), m.price(), m.expiry()));
            saved.add(new SaleItem(m.name(), it.qty(), m.price()));
        }
        int max = 1000;
        for (Sale s : sales) max = Math.max(max, Integer.parseInt(s.invoice().replaceAll("\\D", "")));
        Sale sale = new Sale("INV-" + (max + 1), LocalDateTime.now().withNano(0), patientFileNo == null ? "" : patientFileNo,
                cashier, discountPct, round2(sub * (1 - discountPct / 100.0)), saved);
        sales.add(sale);
        saveMedicines();
        saveSales();
        return sale;
    }

    public synchronized List<Sale> allSales() { return new ArrayList<>(sales); }

    public synchronized double todaySales() {
        LocalDate t = LocalDate.now();
        return round2(sales.stream().filter(s -> s.time().toLocalDate().equals(t)).mapToDouble(Sale::total).sum());
    }

    public synchronized List<Sale> recentSales(int n) {
        List<Sale> copy = new ArrayList<>(sales);
        copy.sort(Comparator.comparing(Sale::time).reversed());
        return copy.subList(0, Math.min(n, copy.size()));
    }

    public synchronized List<Sale> salesBetween(LocalDate from, LocalDate to) {
        List<Sale> list = sales.stream()
                .filter(s -> !s.time().toLocalDate().isBefore(from) && !s.time().toLocalDate().isAfter(to))
                .collect(Collectors.toList());
        list.sort(Comparator.comparing(Sale::time));
        return list;
    }

    /** Test helper: a store that uses a different folder. */
    static DataStore openAt(java.nio.file.Path folder) { return new DataStore(new FileDb(folder)); }

}
