package pharmacy;

import javax.swing.SwingUtilities;

/** Entry point of the Pharmacy Management System prototype. */
public class Main {
    public static void main(String[] args) {
        Theme.init();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
