package pharmacy;

import javax.swing.JFrame;
import java.awt.Dimension;

/** Screen 5 - Patient and Doctor Directory (window). */
public class DirectoryFrame extends JFrame {

    final DirectoryPanel panel = new DirectoryPanel();

    public DirectoryFrame() {
        super("Pharmacy Management System - Patient & Doctor Directory");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setContentPane(panel);
        setResizable(false); // fixed size: maximize is disabled
        setSize(1020, 640);
        setLocationRelativeTo(null);
    }
}
