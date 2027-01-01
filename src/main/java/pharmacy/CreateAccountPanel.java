package pharmacy;

import javax.swing.*;
import java.awt.*;

/** Screen 1 - Create New Account (self registration for Pharmacist / Pharmacy Staff). */
public class CreateAccountPanel extends JPanel {

    final JTextField txtFullName = new Theme.HintField("e.g. Ahmad Khalil");
    final JTextField txtUsername = new Theme.HintField("Choose a username");
    final JTextField txtEmail = new Theme.HintField("name@example.com");
    final JTextField txtPhone = new Theme.HintField("07XXXXXXXX");
    final JPasswordField txtPassword = Theme.passwordField();
    final JPasswordField txtConfirm = Theme.passwordField();
    final JComboBox<String> cmbRole = Theme.combo(new String[]{"Select role", DataStore.ROLE_PHARMACIST, DataStore.ROLE_STAFF});
    private JButton defaultButton;

    public CreateAccountPanel() {
        Theme.limit(txtFullName, 50, false);
        Theme.limit(txtUsername, 20, false);
        Theme.limit(txtEmail, 80, false);
        Theme.limit(txtPhone, 10, true);
        Theme.limit(txtPassword, 64, false);
        Theme.limit(txtConfirm, 64, false);

        JButton btnCreate = Theme.primaryButton("Create account");
        JButton btnClear = Theme.outlineButton("Clear");
        btnCreate.addActionListener(e -> create());
        btnClear.addActionListener(e -> clear());
        defaultButton = btnCreate;

        JPanel form = Theme.vbox();
        Theme.addRow(form, Theme.labeled("Full name", txtFullName), 0);
        Theme.addRow(form, Theme.labeled("Username", txtUsername), 12);
        Theme.addRow(form, Theme.labeled("Email", txtEmail), 12);
        Theme.addRow(form, Theme.labeled("Phone number", txtPhone), 12);
        Theme.addRow(form, Theme.row(Theme.labeled("Password", txtPassword), Theme.labeled("Confirm password", txtConfirm)), 12);
        Theme.addRow(form, Theme.labeled("Role", cmbRole), 12);

        JPanel buttons = new JPanel(new GridLayout(1, 2, 12, 0));
        buttons.setOpaque(false);
        buttons.add(btnCreate);
        buttons.add(btnClear);
        Theme.addRow(form, buttons, 18);

        JPanel login = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        login.setOpaque(false);
        JLabel q = new JLabel("Already have an account?");
        q.setForeground(Color.GRAY);
        login.add(q);
        login.add(Theme.link("Login", () -> Nav.toLogin(this)));
        Theme.addRow(form, login, 14);

        setLayout(new BorderLayout());
        add(Theme.authShell("CREATE ACCOUNT", "CREATE NEW ACCOUNT", form, 480), BorderLayout.CENTER);
    }

    @Override public void addNotify() {
        super.addNotify();
        JRootPane rp = SwingUtilities.getRootPane(this);
        if (rp != null) rp.setDefaultButton(defaultButton);
    }

    void clear() {
        txtFullName.setText(""); txtUsername.setText(""); txtEmail.setText(""); txtPhone.setText("");
        txtPassword.setText(""); txtConfirm.setText(""); cmbRole.setSelectedIndex(0);
        new FormCheck(txtFullName, txtUsername, txtEmail, txtPhone, txtPassword, txtConfirm, cmbRole);
        txtFullName.requestFocusInWindow();
    }

    /** Validates every field (marks the bad ones red) without showing a message. */
    FormCheck check() {
        String pass = new String(txtPassword.getPassword()), conf = new String(txtConfirm.getPassword());
        FormCheck fc = new FormCheck(txtFullName, txtUsername, txtEmail, txtPhone, txtPassword, txtConfirm, cmbRole);
        fc.test(txtFullName, Validator.personName(txtFullName.getText(), "Full name"));
        fc.test(txtUsername, Validator.username(txtUsername.getText()));
        fc.test(txtEmail, Validator.email(txtEmail.getText()));
        fc.test(txtPhone, Validator.phone(txtPhone.getText()));
        fc.test(txtPassword, Validator.password(pass));
        fc.test(txtConfirm, conf.isEmpty() ? "Please confirm the password." : Validator.confirm(pass, conf));
        fc.test(cmbRole, cmbRole.getSelectedIndex() == 0 ? "Please select a role." : null);
        return fc;
    }

    private void create() {
        if (!check().report(this)) return;
        try {
            DataStore.I.addUser(txtFullName.getText(), txtUsername.getText(), txtEmail.getText(), txtPhone.getText(),
                    new String(txtPassword.getPassword()), (String) cmbRole.getSelectedItem());
        } catch (IllegalArgumentException ex) {
            Theme.error(this, ex.getMessage());
            return;
        }
        Theme.info(this, "Account created", "Your account was created successfully.\nYou can now log in.");
        String user = txtUsername.getText().trim();
        LoginPanel login = new LoginPanel();
        login.prefill(user);
        Nav.show(this, "Login", () -> login, 620, 520);
    }
}
