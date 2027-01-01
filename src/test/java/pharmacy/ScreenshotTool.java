package pharmacy;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * Developer utility: renders each screen (panel) to a PNG file without needing a display.
 * Used to produce the screenshots of the report. Run: java -cp target/classes:target/test-classes pharmacy.ScreenshotTool shots
 */
public class ScreenshotTool {

    static File outDir;

    static void layoutAll(Component c) {
        if (c instanceof Container k) {
            k.doLayout();
            for (Component x : k.getComponents()) layoutAll(x);
        }
    }

    static void shoot(JPanel p, int w, int h, String name, String title) throws Exception {
        p.setSize(w, h);
        layoutAll(p);
        layoutAll(p);
        double s = 2.0;
        BufferedImage img = new BufferedImage((int) (w * s), (int) (h * s), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.scale(s, s);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        p.paint(g);
        g.dispose();
        ImageIO.write(withWindowFrame(img, title), "png", new File(outDir, name + ".png"));
    }


    /** Draws a Windows-style title bar (title, minimize, disabled maximize, close) around the rendered content. */
    static BufferedImage withWindowFrame(BufferedImage content, String title) {
        int m = 26, bar = 64, cw = content.getWidth(), ch = content.getHeight();
        BufferedImage out = new BufferedImage(cw + 2 * m, ch + bar + 2 * m, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(new Color(0xEEF2F5));
        g.fillRect(0, 0, out.getWidth(), out.getHeight());
        for (int i = 14; i >= 1; i--) {                      // soft drop shadow
            g.setColor(new Color(0, 0, 0, 7));
            g.fillRoundRect(m - i + 3, m - i + 8, cw + 2 * i, ch + bar + 2 * i, 24 + i, 24 + i);
        }
        Shape win = new java.awt.geom.RoundRectangle2D.Float(m, m, cw, ch + bar, 20, 20);
        Shape old = g.getClip();
        g.setClip(win);
        g.setColor(new Color(0xF7F7F7));
        g.fillRect(m, m, cw, bar);
        g.drawImage(content, m, m + bar, null);
        g.setClip(old);
        g.setColor(new Color(0xA9B3B9));
        g.setStroke(new BasicStroke(1.5f));
        g.draw(win);
        // title
        int cy = m + bar / 2;
        g.setColor(new Color(0x1A1A1A));
        g.setFont(new Font("SansSerif", Font.PLAIN, 26));
        g.drawString(title, m + 22, cy + 9);
        // caption buttons
        int right = m + cw;
        g.setStroke(new BasicStroke(2f));
        g.setColor(new Color(0x1A1A1A));
        int xc = right - 46;                                   // close X
        g.drawLine(xc - 10, cy - 10, xc + 10, cy + 10);
        g.drawLine(xc - 10, cy + 10, xc + 10, cy - 10);
        g.setColor(new Color(0xB4B4B4));                       // maximize (disabled: not resizable)
        g.drawRect(right - 138 - 9, cy - 9, 18, 18);
        g.setColor(new Color(0x1A1A1A));                       // minimize
        g.drawLine(right - 230 - 10, cy, right - 230 + 10, cy);
        g.dispose();
        return out;
    }

    static final String T = "Pharmacy Management System - ";

    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");
        java.nio.file.Path tmp = java.nio.file.Files.createTempDirectory("pharmacy-shots");
        System.setProperty("pharmacy.data", tmp.toString());
        outDir = new File(args[0]);
        outDir.mkdirs();
        Theme.init();
        DataStore.I.currentUser = DataStore.I.findUser("admin");
        int W = Nav.APP_W, H = Nav.APP_H;

        LoginPanel lp = new LoginPanel();
        lp.txtUsername.setText("admin"); lp.txtPassword.setText("admin123");
        shoot(lp, 620, 520, "01_login", T + "Login");

        LoginPanel lp2 = new LoginPanel();
        lp2.txtUsername.setText("ab"); lp2.txtPassword.setText("");
        new FormCheck(lp2.txtUsername, lp2.txtPassword)
            .test(lp2.txtUsername, Validator.username("ab")).test(lp2.txtPassword, "Password is required.");
        shoot(lp2, 620, 520, "02_login_validation", T + "Login");

        CreateAccountPanel ca = new CreateAccountPanel();
        ca.txtFullName.setText("Abd alhameed Mizher"); ca.txtUsername.setText("abood");
        ca.txtEmail.setText("abood.mizher@mail.com"); ca.txtPhone.setText("0791234567");
        ca.txtPassword.setText("pharma123"); ca.txtConfirm.setText("pharma123"); ca.cmbRole.setSelectedItem("Pharmacist");
        shoot(ca, 640, 700, "03_create_account", T + "Create New Account");

        CreateAccountPanel ca2 = new CreateAccountPanel();
        ca2.txtFullName.setText("A1"); ca2.txtUsername.setText("admin"); ca2.txtEmail.setText("abood@mail");
        ca2.txtPhone.setText("0612"); ca2.txtPassword.setText("12345"); ca2.txtConfirm.setText("123");
        ca2.check();
        shoot(ca2, 640, 700, "04_create_account_validation", T + "Create New Account");

        ForgotPasswordPanel fp = new ForgotPasswordPanel();
        fp.txtEmail.setText("admin@pharmacy.jo");
        shoot(fp, 620, 460, "05_forgot_password", T + "Forgot Password");

        shoot(new DashboardPanel(), W, H, "06_dashboard", T + "Dashboard");

        shoot(new DirectoryPanel(), W, H, "07_directory_patients", T + "Patient & Doctor Directory");
        DirectoryPanel dp = new DirectoryPanel();
        dp.tabs.setSelectedIndex(1);
        shoot(dp, W, H, "08_directory_doctors", T + "Patient & Doctor Directory");

        AddPatientPanel ap = new AddPatientPanel(null);
        ap.txtName.setText("Mohammad Awad"); ap.txtPhone.setText("0795551207"); ap.txtDob.setText("1990-04-12");
        ap.cmbGender.setSelectedItem("Male"); ap.cmbDoctor.setSelectedItem(DataStore.I.doctorNames().get(0));
        ap.txtEmail.setText("m.awad@mail.com"); ap.txtInsurance.setText("INS-77127");
        ap.txtAddress.setText("Amman, Marka"); ap.txtNotes.setText("Takes blood pressure medication daily.");
        shoot(ap, W, H, "09_add_patient", T + "Add New Patient");

        AddPatientPanel ap2 = new AddPatientPanel(null);
        ap2.txtName.setText("M"); ap2.txtPhone.setText("0612"); ap2.txtDob.setText("2999-01-01");
        ap2.txtEmail.setText("bad-email");
        ap2.check();
        shoot(ap2, W, H, "10_add_patient_validation", T + "Add New Patient");

        shoot(new InventoryPanel(), W, H, "11_inventory", T + "Inventory");

        SalePanel sp = new SalePanel();
        sp.cmbPatient.setSelectedIndex(1);
        sp.cmbMedicine.setSelectedIndex(0);
        for (int i = 0; i < 3 && i < sp.cmbMedicine.getItemCount(); i++) {
            sp.cmbMedicine.setSelectedIndex(i);
            sp.spnQty.setValue(i + 1);
            java.lang.reflect.Method m = SalePanel.class.getDeclaredMethod("addToCart");
            m.setAccessible(true);
            m.invoke(sp);
        }
        sp.txtDiscount.setText("10");
        shoot(sp, W, H, "12_new_sale", T + "New Sale");

        DataStore.I.completeSale(new java.util.ArrayList<>(java.util.List.of(
            new DataStore.SaleItem("Panadol 500mg", 2, 1.5))), "", "admin", 0);
        shoot(new ReportsPanel(), W, H, "13_reports", T + "Reports");
        shoot(new UsersPanel(), W, H, "14_users", T + "User Management");
        System.exit(0);
    }
}
