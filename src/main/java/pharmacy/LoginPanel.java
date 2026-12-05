package pharmacy;

import javax.swing.*;
import java.awt.*;
import java.util.prefs.Preferences;

/** Screen 2 - Login. */
public class LoginPanel extends JPanel {

    private JButton defaultButton;

    @Override public void addNotify() {
        super.addNotify();
        JRootPane rp = SwingUtilities.getRootPane(this);
        if (rp != null && defaultButton != null) rp.setDefaultButton(defaultButton);
    }


    final JTextField txtUsername = new Theme.HintField("Enter your username");
    final JPasswordField txtPassword = Theme.passwordField();
    final JCheckBox chkRemember = new JCheckBox("Remember me");
    private final Preferences prefs = Preferences.userNodeForPackage(LoginFrame.class);

    public LoginPanel() {

        chkRemember.setOpaque(false);
        chkRemember.setFont(Theme.BASE);
        chkRemember.setFocusPainted(false);

        JButton btnLogin = Theme.primaryButton("Login");
        btnLogin.addActionListener(e -> doLogin());

        JPanel form = Theme.vbox();
        Theme.addRow(form, Theme.labeled("Username", txtUsername), 0);
        Theme.addRow(form, Theme.labeled("Password", txtPassword), 14);

        JPanel opts = new JPanel(new BorderLayout());
        opts.setOpaque(false);
        opts.add(chkRemember, BorderLayout.WEST);
        opts.add(Theme.link("Forgot password?", () -> Nav.go(this, new ForgotPasswordFrame())), BorderLayout.EAST);
        Theme.addRow(form, opts, 10);

        Theme.addRow(form, btnLogin, 16);

        JPanel create = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        create.setOpaque(false);
        JLabel q = new JLabel("New to the system?");
        q.setForeground(Theme.MUTED);
        create.add(q);
        create.add(Theme.link("Create new account", () -> Nav.go(this, new CreateAccountFrame())));
        Theme.addRow(form, create, 14);

        setLayout(new BorderLayout());
        add(Theme.authShell("LOGIN", "LOGIN", form, 380), BorderLayout.CENTER);
        defaultButton = btnLogin;

        String saved = prefs.get("rememberedUser", "");
        if (!saved.isEmpty()) { txtUsername.setText(saved); chkRemember.setSelected(true); }
    }

    void prefill(String username) { txtUsername.setText(username); }

    private void doLogin() {
        String user = txtUsername.getText().trim();
        String pass = new String(txtPassword.getPassword());
        if (user.isEmpty() || pass.isEmpty()) {
            Theme.error(this, "Please enter both username and password.");
            return;
        }
        DataStore.User u = DataStore.I.login(user, pass);
        if (u == null) {
            Theme.error(this, "Incorrect username or password.");
            txtPassword.setText("");
            return;
        }
        try {
            if (chkRemember.isSelected()) prefs.put("rememberedUser", user); else prefs.remove("rememberedUser");
        } catch (Exception ignored) { }
        DataStore.I.currentUser = u;
        Nav.go(this, new DashboardFrame());
    }
}
