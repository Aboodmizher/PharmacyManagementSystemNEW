package pharmacy;

import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Window;
import java.util.function.Supplier;

/** Navigation between screens: the next window opens at the same place and the current one closes. */
final class Nav {

    static final int APP_W = 1100, APP_H = 690;

    private Nav() { }

    static void show(Component from, String title, Supplier<JPanel> screen, int w, int h) {
        Window old = from instanceof Window ? (Window) from : SwingUtilities.getWindowAncestor(from);
        AppFrame f = new AppFrame(title, screen.get(), w, h);
        if (old != null) f.setLocation(old.getLocation());
        f.setVisible(true);
        if (old != null) old.dispose();
    }

    static boolean isAdmin() {
        DataStore.User u = DataStore.I.currentUser;
        return u != null && DataStore.ROLE_ADMIN.equals(u.role());
    }

    static void toLogin(Component c)         { show(c, "Login", LoginPanel::new, 620, 520); }
    static void toCreateAccount(Component c) { show(c, "Create New Account", CreateAccountPanel::new, 640, 700); }
    static void toForgot(Component c)        { show(c, "Forgot Password", ForgotPasswordPanel::new, 620, 460); }
    static void toDashboard(Component c)     { show(c, "Dashboard", DashboardPanel::new, APP_W, APP_H); }
    static void toDirectory(Component c)     { show(c, "Patient & Doctor Directory", DirectoryPanel::new, APP_W, APP_H); }
    static void toAddPatient(Component c)    { show(c, "Add New Patient", () -> new AddPatientPanel(null), APP_W, APP_H); }
    static void toEditPatient(Component c, DataStore.Patient p) { show(c, "Edit Patient", () -> new AddPatientPanel(p), APP_W, APP_H); }
    static void toInventory(Component c)     { show(c, "Inventory", InventoryPanel::new, APP_W, APP_H); }
    static void toSale(Component c)          { show(c, "New Sale", SalePanel::new, APP_W, APP_H); }
    static void toReports(Component c)       { show(c, "Reports", ReportsPanel::new, APP_W, APP_H); }
    static void toUsers(Component c) {
        if (!isAdmin()) { Theme.error(c, "Only a System Administrator can manage users."); return; }
        show(c, "User Management", UsersPanel::new, APP_W, APP_H);
    }

    static void logout(Component c) {
        if (JOptionPane.showConfirmDialog(c, "Do you want to log out?", "Logout", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            DataStore.I.currentUser = null;
            toLogin(c);
        }
    }
}
