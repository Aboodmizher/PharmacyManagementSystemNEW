package pharmacy;

import javax.swing.*;
import java.awt.*;

/** Screen 1 - Create New Account. */
public class CreateAccountPanel extends JPanel {

    private JButton defaultButton;

    @Override public void addNotify() {
        super.addNotify();
        JRootPane rp = SwingUtilities.getRootPane(this);
        if (rp != null && defaultButton != null) rp.setDefaultButton(defaultButton);
    }


    final JTextField txtFullName = new Theme.HintField("e.g. Ahmad Khalil");
    final JTextField txtUsername = new Theme.HintField("Choose a username");
    final JTextField txtEmail = new Theme.HintField("name@example.com");
    final JTextField txtPhone = new Theme.HintField("07XXXXXXXX");
    final JPasswordField txtPassword = Theme.passwordField();
    final JPasswordField txtConfirm = Theme.passwordField();
    final JComboBox<String> cmbRole = Theme.combo(new String[]{"Select role", "Pharmacist", "Pharmacy Staff", "System Administrator"});

    public CreateAccountPanel() {

        JButton btnCreate = Theme.primaryButton("Create account");
        JButton btnClear = Theme.outlineButton("Clear");
        btnCreate.addActionListener(e -> create());
        btnClear.addActionListener(e -> clear());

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
        q.setForeground(Theme.MUTED);
        login.add(q);
        login.add(Theme.link("Login", () -> Nav.go(this, new LoginFrame())));
        Theme.addRow(form, login, 14);

        setLayout(new BorderLayout());
        add(Theme.authShell("CREATE ACCOUNT", "CREATE NEW ACCOUNT", form, 480), BorderLayout.CENTER);
        defaultButton = btnCreate;
    }

    void clear() {
        txtFullName.setText(""); txtUsername.setText(""); txtEmail.setText(""); txtPhone.setText("");
        txtPassword.setText(""); txtConfirm.setText(""); cmbRole.setSelectedIndex(0);
        txtFullName.requestFocusInWindow();
    }

    private void create() {
        String name = txtFullName.getText().trim(), user = txtUsername.getText().trim();
        String email = txtEmail.getText().trim(), phone = txtPhone.getText().trim();
        String pass = new String(txtPassword.getPassword()), conf = new String(txtConfirm.getPassword());

        if (name.isEmpty() || user.isEmpty() || email.isEmpty() || phone.isEmpty() || pass.isEmpty()) {
            Theme.error(this, "Please fill in all the fields."); return;
        }
        if (user.length() < 4 || user.contains(" ")) {
            Theme.error(this, "Username must be at least 4 characters with no spaces."); return;
        }
        if (!email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            Theme.error(this, "Please enter a valid email address."); return;
        }
        if (!phone.matches("^\\+?\\d{9,14}$")) {
            Theme.error(this, "Phone number must contain 9 to 14 digits."); return;
        }
        if (pass.length() < 6) {
            Theme.error(this, "Password must be at least 6 characters."); return;
        }
        if (!pass.equals(conf)) {
            Theme.error(this, "Password and confirm password do not match."); return;
        }
        if (cmbRole.getSelectedIndex() == 0) {
            Theme.error(this, "Please select a role."); return;
        }
        if (DataStore.I.usernameTaken(user)) {
            Theme.error(this, "This username is already taken."); return;
        }
        if (DataStore.I.emailExists(email)) {
            Theme.error(this, "An account with this email already exists."); return;
        }
        DataStore.I.users.add(new DataStore.User(name, user, email, phone, pass, (String) cmbRole.getSelectedItem()));
        Theme.info(this, "Account created", "Your account was created successfully.\nYou can now log in.");
        LoginFrame login = new LoginFrame();
        login.prefill(user);
        Nav.go(this, login);
    }
}
