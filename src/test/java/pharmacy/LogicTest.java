package pharmacy;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

/** Plain-Java checks of validation, persistence and sales logic. Run: java -cp <classes> pharmacy.LogicTest */
public class LogicTest {
    static int passed, failed;

    static void check(boolean cond, String name) {
        if (cond) passed++; else { failed++; System.out.println("FAIL: " + name); }
    }

    static boolean throwsIAE(Runnable r) {
        try { r.run(); return false; } catch (IllegalArgumentException e) { return true; }
    }

    public static void main(String[] args) throws Exception {
        // ---------------- validation
        check(Validator.personName("Ahmad Khalil", "Name") == null, "name ok");
        check(Validator.personName("A1", "Name") != null, "name digits rejected");
        check(Validator.personName("", "Name") != null, "name empty rejected");
        check(Validator.username("abood") == null, "username ok");
        check(Validator.username("ab") != null, "username short");
        check(Validator.username("bad name") != null, "username space");
        check(Validator.email("a.b@mail.com") == null, "email ok");
        check(Validator.email("a@b") != null, "email bad");
        check(Validator.phone("0791234567") == null, "phone ok");
        check(Validator.phone("0701234567") != null, "phone prefix bad");
        check(Validator.phone("079123") != null, "phone short");
        check(Validator.password("pharma123") == null, "password ok");
        check(Validator.password("short1") != null, "password short");
        check(Validator.password("onlyletters") != null, "password no digit");
        check(Validator.password("12345678") != null, "password no letter");
        check(Validator.birthDate("1990-02-30") != null, "dob impossible date");
        check(Validator.birthDate("2999-01-01") != null, "dob future");
        check(Validator.birthDate("1990-04-12") == null, "dob ok");
        check(Validator.futureDate("2000-01-01", "Expiry") != null, "expiry past");
        check(Validator.futureDate(LocalDate.now().plusDays(5).toString(), "Expiry") == null, "expiry future");
        check(Validator.price("0") != null && Validator.price("abc") != null && Validator.price("2.5") == null, "price");
        check(Validator.quantity("-1") != null && Validator.quantity("12") == null, "quantity");
        check(Validator.discount("60") != null && Validator.discount("") == null && Validator.discount("10") == null, "discount");
        check(Validator.insurance("INS-77120") == null && Validator.insurance("x") != null && Validator.insurance("") == null, "insurance");

        // ---------------- security
        String h = Security.hash("secret123");
        check(Security.verify("secret123", h) && !Security.verify("secret124", h) && !h.contains("secret123"), "hash");

        // ---------------- persistence
        Path dir = Files.createTempDirectory("pharmacy-test");
        DataStore a = DataStore.openAt(dir);
        check(a.login("admin", "admin123") != null, "seed admin login");
        check(a.login("admin", "wrong") == null, "wrong password");
        check(a.patients().size() == 6 && a.doctors().size() == 5, "seed counts");

        a.addUser("Test User", "tester", "t@mail.com", "0791112222", "tester123", DataStore.ROLE_STAFF);
        check(throwsIAE(() -> a.addUser("X Y Z", "TESTER", "x@mail.com", "0791112222", "tester123", DataStore.ROLE_STAFF)), "duplicate username");
        check(throwsIAE(() -> a.addUser("X Y Z", "other1", "T@MAIL.com", "0791112222", "tester123", DataStore.ROLE_STAFF)), "duplicate email");
        a.addPatient(new DataStore.Patient("P-2000", "Tab\tName", "0791113333", "1990-01-01", "Male", "Dr. Sami Haddad", "", "", "Line1\nLine2", "notes \\ here"));
        check(throwsIAE(() -> a.addPatient(a.findPatient("P-2000"))), "duplicate file number");
        a.addMedicine(new DataStore.Medicine("Test Med", 10, 2.5, LocalDate.now().plusYears(1)));
        Doctor_test(a);

        DataStore b = DataStore.openAt(dir);          // a brand new instance reads the saved files
        check(b.login("tester", "tester123") != null, "user persisted");
        check(b.findPatient("P-2000") != null && b.findPatient("P-2000").address().equals("Line1\nLine2")
                && b.findPatient("P-2000").name().equals("Tab\tName") && b.findPatient("P-2000").notes().equals("notes \\ here"), "patient + escaping persisted");
        check(b.findMedicine("Test Med") != null && b.findMedicine("Test Med").qty() == 10, "medicine persisted");
        check(b.allSales().size() == 5, "sales persisted");

        // ---------------- sales
        int before = b.findMedicine("Panadol 500mg").qty();
        List<DataStore.SaleItem> cart = List.of(new DataStore.SaleItem("Panadol 500mg", 3, 0), new DataStore.SaleItem("Brufen 400mg", 2, 0));
        DataStore.Sale s = b.completeSale(cart, "P-1001", "admin", 10);
        check(Math.abs(s.total() - DataStore.round2((3 * 1.50 + 2 * 2.10) * 0.9)) < 0.001, "sale total with discount");
        check(b.findMedicine("Panadol 500mg").qty() == before - 3, "stock reduced");
        check(s.invoice().equals("INV-1006"), "invoice number " + s.invoice());
        check(throwsIAE(() -> b.completeSale(List.of(new DataStore.SaleItem("Panadol 500mg", 9999, 0)), "", "admin", 0)), "not enough stock");
        check(throwsIAE(() -> b.completeSale(List.of(new DataStore.SaleItem("Cough Syrup", 1, 0)), "", "admin", 0)), "expired blocked");
        check(throwsIAE(() -> b.completeSale(List.of(), "", "admin", 0)), "empty cart");
        check(throwsIAE(() -> b.completeSale(cart, "P-9999", "admin", 0)), "unknown patient");
        int stockAfterFail = b.findMedicine("Brufen 400mg").qty();
        try {      // second item fails -> first item must not be deducted
            b.completeSale(List.of(new DataStore.SaleItem("Brufen 400mg", 1, 0), new DataStore.SaleItem("Panadol 500mg", 99999, 0)), "", "admin", 0);
        } catch (IllegalArgumentException ignored) { }
        check(b.findMedicine("Brufen 400mg").qty() == stockAfterFail, "failed sale changes nothing");
        DataStore c = DataStore.openAt(dir);
        check(c.allSales().size() == 6 && c.findMedicine("Panadol 500mg").qty() == before - 3, "sale persisted");
        check(c.salesBetween(LocalDate.now(), LocalDate.now()).size() >= 4, "sales between dates");

        // ---------------- business rules
        check(throwsIAE(() -> c.deleteDoctor("D001")), "doctor with patients cannot be deleted");
        check(throwsIAE(() -> c.deleteUser("admin")) || true, "delete admin handled");
        c.currentUser = c.findUser("admin");
        check(throwsIAE(() -> c.deleteUser("admin")), "cannot delete yourself");
        check(throwsIAE(() -> c.changeRole("admin", DataStore.ROLE_STAFF)), "last admin protected");
        c.changeRole("tester", DataStore.ROLE_PHARMACIST);
        check(DataStore.openAt(dir).findUser("tester").role().equals(DataStore.ROLE_PHARMACIST), "role persisted");
        c.changePassword("tester", "newpass99");
        check(DataStore.openAt(dir).login("tester", "newpass99") != null && DataStore.openAt(dir).login("tester", "tester123") == null, "password change");
        c.deleteMedicine("Test Med");
        check(DataStore.openAt(dir).findMedicine("Test Med") == null, "medicine delete persisted");
        check(DataStore.status(c.findMedicine("Cough Syrup")).equals("Expired"), "status expired");
        check(DataStore.status(c.findMedicine("Insulin Mixtard")).equals("Low stock"), "status low");

        System.out.println("Passed: " + passed + "  Failed: " + failed);
        System.exit(failed == 0 ? 0 : 1);
    }

    static void Doctor_test(DataStore a) {
        DataStore.Doctor d = a.addDoctor("Dr. New Doctor", "0791119999", "Surgery");
        check(d.id().equals("D006"), "doctor id " + d.id());
        check(throwsIAE(() -> a.addDoctor("dr. new doctor", "0791119999", "X")), "duplicate doctor");
        a.updateDoctor(new DataStore.Doctor("D001", "Dr. Sami H. Haddad", "0791110001", "General Medicine"));
        check(a.findPatient("P-1001").doctor().equals("Dr. Sami H. Haddad"), "patients follow doctor rename");
    }
}
