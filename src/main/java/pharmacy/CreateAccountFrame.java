package pharmacy;

import javax.swing.JFrame;
import java.awt.Dimension;

/** Screen 1 - Create New Account (window). */
public class CreateAccountFrame extends JFrame {

    final CreateAccountPanel panel = new CreateAccountPanel();

    public CreateAccountFrame() {
        super("Pharmacy Management System - Create New Account");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setContentPane(panel);
        setResizable(false); // fixed size: maximize is disabled
        setSize(640, 700);
        setLocationRelativeTo(null);
    }
}
