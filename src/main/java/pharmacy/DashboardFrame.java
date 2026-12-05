package pharmacy;

import javax.swing.JFrame;
import java.awt.Dimension;

/** Screen 4 - Dashboard (window). */
public class DashboardFrame extends JFrame {

    final DashboardPanel panel = new DashboardPanel();

    public DashboardFrame() {
        super("Pharmacy Management System - Dashboard");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setContentPane(panel);
        setResizable(false); // fixed size: maximize is disabled
        setSize(1020, 640);
        setLocationRelativeTo(null);
    }
}
