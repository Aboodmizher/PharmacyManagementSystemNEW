package pharmacy;

import javax.swing.JFrame;
import java.awt.Dimension;

/** Screen 6 - Add New Patient (window). */
public class AddPatientFrame extends JFrame {

    final AddPatientPanel panel = new AddPatientPanel();

    public AddPatientFrame() {
        super("Pharmacy Management System - Add New Patient");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setContentPane(panel);
        setResizable(false); // fixed size: maximize is disabled
        setSize(1020, 690);
        setLocationRelativeTo(null);
    }
}
