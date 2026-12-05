package pharmacy;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** In-memory data used by the prototype (no database in this phase). */
public final class DataStore {

    public static final DataStore I = new DataStore();
    public static final int LOW_STOCK_LIMIT = 20;

    public record User(String fullName, String username, String email, String phone, String password, String role) {}
    public record Doctor(String id, String name, String phone, String specialty) {}
    public record Patient(String fileNo, String name, String phone, String dob, String gender,
                          String doctor, String email, String insurance, String address, String notes) {}
    public record Sale(String invoice, LocalDate date, double amount) {}

    public static class Medicine {
        public final String name;
        public int qty;
        public final LocalDate expiry;
        public final double price;
        Medicine(String name, int qty, LocalDate expiry, double price) {
            this.name = name; this.qty = qty; this.expiry = expiry; this.price = price;
        }
    }

    public final List<User> users = new ArrayList<>();
    public final List<Doctor> doctors = new ArrayList<>();
    public final List<Patient> patients = new ArrayList<>();
    public final List<Medicine> medicines = new ArrayList<>();
    public final List<Sale> sales = new ArrayList<>();
    public User currentUser;
    private int invoiceCounter = 1005;

    private DataStore() {
        users.add(new User("Admin User", "admin", "admin@pharmacy.jo", "0790000000", "admin123", "System Administrator"));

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
        medicines.add(new Medicine("Panadol 500mg", 120, t.plusMonths(14), 1.50));
        medicines.add(new Medicine("Amoxicillin 500mg", 14, t.plusMonths(3), 4.25));
        medicines.add(new Medicine("Augmentin 1g", 9, t.plusMonths(8), 8.90));
        medicines.add(new Medicine("Ventolin Inhaler", 6, t.plusMonths(11), 6.75));
        medicines.add(new Medicine("Brufen 400mg", 85, t.plusMonths(20), 2.10));
        medicines.add(new Medicine("Omeprazole 20mg", 18, t.plusMonths(9), 3.40));
        medicines.add(new Medicine("Insulin Mixtard", 5, t.plusMonths(2), 12.00));
        medicines.add(new Medicine("Cetirizine 10mg", 60, t.plusMonths(16), 1.80));
        medicines.add(new Medicine("Metformin 850mg", 11, t.plusMonths(7), 2.60));

        sales.add(new Sale("INV-1001", t, 18.50));
        sales.add(new Sale("INV-1002", t, 42.25));
        sales.add(new Sale("INV-1003", t, 9.75));
        sales.add(new Sale("INV-1004", t.minusDays(1), 31.00));
        sales.add(new Sale("INV-1005", t.minusDays(1), 12.40));
    }

    public User login(String username, String password) {
        return users.stream().filter(u -> u.username().equalsIgnoreCase(username) && u.password().equals(password))
                .findFirst().orElse(null);
    }
    public boolean usernameTaken(String username) {
        return users.stream().anyMatch(u -> u.username().equalsIgnoreCase(username));
    }
    public boolean emailExists(String email) {
        return users.stream().anyMatch(u -> u.email().equalsIgnoreCase(email));
    }

    public boolean fileNoTaken(String fileNo) {
        return patients.stream().anyMatch(p -> p.fileNo().equalsIgnoreCase(fileNo));
    }
    public String nextFileNo() {
        int max = 1000;
        for (Patient p : patients) {
            try { max = Math.max(max, Integer.parseInt(p.fileNo().replaceAll("\\D", ""))); }
            catch (NumberFormatException ignored) { }
        }
        return "P-" + (max + 1);
    }

    public List<String> doctorNames() {
        return doctors.stream().map(Doctor::name).toList();
    }

    public List<Medicine> lowStock() {
        return medicines.stream().filter(m -> m.qty <= LOW_STOCK_LIMIT)
                .sorted(Comparator.comparingInt(m -> m.qty)).toList();
    }

    public double todaySales() {
        LocalDate t = LocalDate.now();
        return sales.stream().filter(s -> s.date().equals(t)).mapToDouble(Sale::amount).sum();
    }

    public Sale addSale(Medicine m, int qty) {
        m.qty -= qty;
        Sale s = new Sale("INV-" + (++invoiceCounter), LocalDate.now(), qty * m.price);
        sales.add(s);
        return s;
    }

    public List<Sale> recentSales(int n) {
        List<Sale> copy = new ArrayList<>(sales);
        java.util.Collections.reverse(copy);
        return copy.subList(0, Math.min(n, copy.size()));
    }
}
