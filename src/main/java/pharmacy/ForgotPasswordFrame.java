package pharmacy;

import javax.swing.JFrame;
import java.awt.Dimension;

/** Screen 3 - Forgot Password (window). */
public class ForgotPasswordFrame extends JFrame {

    final ForgotPasswordPanel panel = new ForgotPasswordPanel();

    public ForgotPasswordFrame() {
        super("Pharmacy Management System - Forgot Password");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setContentPane(panel);
        setResizable(false); // fixed size: maximize is disabled
        setSize(620, 460);
        setLocationRelativeTo(null);
    }
}
