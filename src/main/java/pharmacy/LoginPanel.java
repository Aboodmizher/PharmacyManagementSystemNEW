package pharmacy;

import javax.swing.*;
import java.awt.*;
import java.util.prefs.Preferences;

/** Screen 2 - Login. Checks the saved (hashed) password; three wrong attempts lock the form for 30 seconds. */
public class LoginPanel extends JPanel {

    private static final int MAX_FAILED = 3;
    private static final long LOCK_MS = 30_000;
    private static int failed;
    private static long lockedUntil;

    final JTextField txtUsername = new Theme.HintField("Enter your username");
    final JPasswordField txtPassword = Theme.passwordField();
    final JCheckBox chkRemember = new JCheckBox("Remember me");
    private final Preferences prefs = Preferences.userNodeForPackage(LoginPanel.class);
    private JButton defaultButton;

    public LoginPanel() {
        Theme.limit(txtUsername, 20, false);
        Theme.limit(txtPassword, 64, false);
        chkRemember.setOpaque(false);
        chkRemember.setFont(Theme.BASE);
        chkRemember.setFocusPainted(false);

        JButton btnLogin = Theme.primaryButton("Login");
        btnLogin.addActionListener(e -> doLogin());
        defaultButton = btnLogin;

        JPanel form = Theme.vbox();
        Theme.addRow(form, Theme.labeled("Username", txtUsername), 0);
        Theme.addRow(form, Theme.labeled("Password", txtPassword), 14);

        JPanel opts = new JPanel(new BorderLayout());
        opts.setOpaque(false);
        opts.add(chkRemember, BorderLayout.WEST);
        opts.add(Theme.link("Forgot password?", () -> Nav.toForgot(this)), BorderLayout.EAST);
        Theme.addRow(form, opts, 10);
        Theme.addRow(form, btnLogin, 16);

        JPanel create = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        create.setOpaque(false);
        JLabel q = new JLabel("New to the system?");
        q.setForeground(Color.GRAY);
        create.add(q);
        create.add(Theme.link("Create new account", () -> Nav.toCreateAccount(this)));
        Theme.addRow(form, create, 14);

        setLayout(new BorderLayout());
        add(Theme.authShell("LOGIN", "LOGIN", form, 380), BorderLayout.CENTER);

        String saved = prefs.get("rememberedUser", "");
        if (!saved.isEmpty()) { txtUsername.setText(saved); chkRemember.setSelected(true); }
    }

    @Override public void addNotify() {
        super.addNotify();
        JRootPane rp = SwingUtilities.getRootPane(this);
        if (rp != null) rp.setDefaultButton(defaultButton);
    }

    void prefill(String username) { txtUsername.setText(username); }

    private void doLogin() {
        long wait = lockedUntil - System.currentTimeMillis();
        if (wait > 0) {
            Theme.error(this, "Too many failed attempts. Try again in " + (wait / 1000 + 1) + " seconds.");
            return;
        }
        String user = txtUsername.getText().trim();
        String pass = new String(txtPassword.getPassword());
        FormCheck fc = new FormCheck(txtUsername, txtPassword)
                .test(txtUsername, Validator.required(user, "Username"))
                .test(txtPassword, pass.isEmpty() ? "Password is required." : null);
        if (!fc.report(this)) return;

        DataStore.User u = DataStore.I.login(user, pass);
        if (u == null) {
            failed++;
            txtPassword.setText("");
            if (failed >= MAX_FAILED) {
                failed = 0;
                lockedUntil = System.currentTimeMillis() + LOCK_MS;
                Theme.error(this, "Incorrect username or password.\nThe login is locked for 30 seconds.");
            } else {
                Theme.error(this, "Incorrect username or password. Attempts left: " + (MAX_FAILED - failed));
            }
            return;
        }
        failed = 0;
        try {
            if (chkRemember.isSelected()) prefs.put("rememberedUser", u.username()); else prefs.remove("rememberedUser");
        } catch (RuntimeException ignored) { }
        DataStore.I.currentUser = u;
        Nav.toDashboard(this);
    }
}
