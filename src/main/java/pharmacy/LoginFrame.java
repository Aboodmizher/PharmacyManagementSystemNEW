package pharmacy;

import javax.swing.JFrame;
import java.awt.Dimension;

/** Screen 2 - Login (window). */
public class LoginFrame extends JFrame {

    final LoginPanel panel = new LoginPanel();

    public LoginFrame() {
        super("Pharmacy Management System - Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setContentPane(panel);
        setResizable(false); // fixed size: maximize is disabled
        setSize(620, 520);
        setLocationRelativeTo(null);
    }

    void prefill(String username) { panel.prefill(username); }
}
