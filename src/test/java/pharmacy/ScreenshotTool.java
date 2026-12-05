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

    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");
        outDir = new File(args[0]);
        outDir.mkdirs();
        Theme.init();
        DataStore.I.currentUser = DataStore.I.users.get(0);

        CreateAccountPanel ca = new CreateAccountPanel();
        ca.txtFullName.setText("Abd alhameed Mizher"); ca.txtUsername.setText("abood");
        ca.txtEmail.setText("abood.mizher@mail.com"); ca.txtPhone.setText("0791234567");
        ca.txtPassword.setText("pharma123"); ca.txtConfirm.setText("pharma123"); ca.cmbRole.setSelectedItem("Pharmacist");
        shoot(ca, 640, 700, "01_create_account", "Pharmacy Management System - Create New Account");

        LoginPanel lp = new LoginPanel();
        lp.txtUsername.setText("admin"); lp.txtPassword.setText("admin123"); lp.chkRemember.setSelected(true);
        shoot(lp, 620, 520, "02_login", "Pharmacy Management System - Login");

        ForgotPasswordPanel fp = new ForgotPasswordPanel();
        fp.txtEmail.setText("admin@pharmacy.jo");
        shoot(fp, 620, 460, "03_forgot_password", "Pharmacy Management System - Forgot Password");

        shoot(new DashboardPanel(), 1020, 640, "04_dashboard", "Pharmacy Management System - Dashboard");

        shoot(new DirectoryPanel(), 1020, 640, "05_directory_patients", "Pharmacy Management System - Patient & Doctor Directory");
        DirectoryPanel dp = new DirectoryPanel();
        dp.tabs.setSelectedIndex(1);
        shoot(dp, 1020, 640, "05b_directory_doctors", "Pharmacy Management System - Patient & Doctor Directory");

        AddPatientPanel ap = new AddPatientPanel();
        ap.txtName.setText("Mohammad Awad"); ap.txtPhone.setText("0795551207"); ap.txtDob.setText("1990-04-12");
        ap.cmbGender.setSelectedItem("Male"); ap.cmbDoctor.setSelectedItem("Dr. Sami Haddad");
        ap.txtEmail.setText("m.awad@mail.com"); ap.txtInsurance.setText("INS-77127");
        ap.txtAddress.setText("Amman, Marka"); ap.txtNotes.setText("Takes blood pressure medication daily.");
        shoot(ap, 1020, 690, "06_add_patient", "Pharmacy Management System - Add New Patient");
        System.exit(0);
    }
}
