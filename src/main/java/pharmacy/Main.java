package pharmacy;

import javax.swing.SwingUtilities;

/** Entry point of the Pharmacy Management System. */
public class Main {
    public static void main(String[] args) {
        Theme.init();
        SwingUtilities.invokeLater(() -> {
            AppFrame f = new AppFrame("Login", new LoginPanel(), 620, 520);
            f.setVisible(true);
        });
    }
}
