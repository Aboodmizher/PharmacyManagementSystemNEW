package pharmacy;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/** User management (System Administrator only): add users, change roles, reset passwords and delete users. */
public class UsersPanel extends JPanel {

    private static final String[] ROLES = {DataStore.ROLE_PHARMACIST, DataStore.ROLE_STAFF, DataStore.ROLE_ADMIN};
    private final DefaultTableModel model = Theme.model("Username", "Full name", "Email", "Phone", "Role");
    private final JTable table = new JTable(model);

    public UsersPanel() {
        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setOpaque(false);
        content.add(Theme.title("USER MANAGEMENT"), BorderLayout.NORTH);

        JButton add = Theme.primaryButton("Add User"), role = Theme.outlineButton("Change Role");
        JButton reset = Theme.outlineButton("Reset Password"), del = Theme.dangerButton("Delete User");
        add.addActionListener(e -> addUser());
        role.addActionListener(e -> changeRole());
        reset.addActionListener(e -> resetPassword());
        del.addActionListener(e -> deleteUser());
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        bar.setOpaque(false);
        bar.add(add); bar.add(role); bar.add(reset); bar.add(del);

        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setOpaque(false);
        center.add(bar, BorderLayout.NORTH);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        center.add(Theme.table(table), BorderLayout.CENTER);
        content.add(center, BorderLayout.CENTER);

        setLayout(new BorderLayout());
        add(Theme.appShell(this, "USERS", "Users", content), BorderLayout.CENTER);
        load();
    }

    void load() {
        model.setRowCount(0);
        for (DataStore.User u : DataStore.I.users())
            model.addRow(new Object[]{u.username(), u.fullName(), u.email(), u.phone(), u.role()});
    }

    private String selectedUser() {
        int r = table.getSelectedRow();
        if (r < 0) { Theme.error(this, "Select a user from the table first."); return null; }
        return (String) model.getValueAt(r, 0);
    }

    private void addUser() {
        JTextField name = Theme.field(), user = Theme.field(), email = Theme.field(), phone = Theme.field();
        JPasswordField pass = Theme.passwordField();
        JComboBox<String> cmb = Theme.combo(ROLES);
        Theme.limit(name, 50, false); Theme.limit(user, 20, false); Theme.limit(email, 80, false);
        Theme.limit(phone, 10, true); Theme.limit(pass, 64, false);
        JPanel p = Theme.vbox();
        Theme.addRow(p, Theme.labeled("Full name", name), 0);
        Theme.addRow(p, Theme.row(Theme.labeled("Username", user), Theme.labeled("Phone", phone)), 8);
        Theme.addRow(p, Theme.labeled("Email", email), 8);
        Theme.addRow(p, Theme.row(Theme.labeled("Password", pass), Theme.labeled("Role", cmb)), 8);
        p.setPreferredSize(new Dimension(420, 270));
        while (JOptionPane.showConfirmDialog(this, p, "Add User", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            FormCheck fc = new FormCheck(name, user, email, phone, pass)
                    .test(name, Validator.personName(name.getText(), "Full name"))
                    .test(user, Validator.username(user.getText()))
                    .test(email, Validator.email(email.getText()))
                    .test(phone, Validator.phone(phone.getText()))
                    .test(pass, Validator.password(new String(pass.getPassword())));
            if (!fc.report(this)) continue;
            try {
                DataStore.I.addUser(name.getText(), user.getText(), email.getText(), phone.getText(),
                        new String(pass.getPassword()), (String) cmb.getSelectedItem());
            } catch (IllegalArgumentException ex) {
                Theme.error(this, ex.getMessage());
                continue;
            }
            load();
            return;
        }
    }

    private void changeRole() {
        String u = selectedUser();
        if (u == null) return;
        JComboBox<String> cmb = Theme.combo(ROLES);
        cmb.setSelectedItem(DataStore.I.findUser(u).role());
        if (JOptionPane.showConfirmDialog(this, cmb, "New role for " + u, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        try {
            DataStore.I.changeRole(u, (String) cmb.getSelectedItem());
            load();
        } catch (IllegalArgumentException ex) {
            Theme.error(this, ex.getMessage());
        }
    }

    private void resetPassword() {
        String u = selectedUser();
        if (u == null) return;
        JPasswordField p1 = Theme.passwordField(), p2 = Theme.passwordField();
        Theme.limit(p1, 64, false); Theme.limit(p2, 64, false);
        JPanel p = Theme.vbox();
        Theme.addRow(p, Theme.labeled("New password", p1), 0);
        Theme.addRow(p, Theme.labeled("Confirm new password", p2), 10);
        p.setPreferredSize(new Dimension(320, 150));
        while (JOptionPane.showConfirmDialog(this, p, "Reset password for " + u, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            String a = new String(p1.getPassword()), b = new String(p2.getPassword());
            FormCheck fc = new FormCheck(p1, p2).test(p1, Validator.password(a))
                    .test(p2, b.isEmpty() ? "Please confirm the password." : Validator.confirm(a, b));
            if (!fc.report(this)) continue;
            DataStore.I.changePassword(u, a);
            Theme.info(this, "Password changed", "The password of " + u + " was changed.");
            return;
        }
    }

    private void deleteUser() {
        String u = selectedUser();
        if (u == null) return;
        if (JOptionPane.showConfirmDialog(this, "Delete the account \"" + u + "\"?", "Confirm delete", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION) return;
        try {
            DataStore.I.deleteUser(u);
            load();
        } catch (IllegalArgumentException ex) {
            Theme.error(this, ex.getMessage());
        }
    }
}
