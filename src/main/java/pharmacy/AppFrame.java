package pharmacy;

import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.Dimension;

/** The window that holds one screen. Windows have a fixed size (not resizable, no maximize). */
public class AppFrame extends JFrame {

    public AppFrame(String title, JPanel screen, int width, int height) {
        super("Pharmacy Management System - " + title);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        screen.setPreferredSize(new Dimension(width, height));
        setContentPane(screen);
        setResizable(false);
        pack();
        setLocationRelativeTo(null);
    }
}
