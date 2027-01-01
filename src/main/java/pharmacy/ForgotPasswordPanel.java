package pharmacy;

import javax.swing.*;
import java.awt.*;

/**
 * Screen 3 - Forgot Password. The user enters the account email, receives a 6-digit code (shown on screen
 * because this prototype has no mail server) and then chooses a new password.
 */
public class ForgotPasswordPanel extends JPanel {

    private static final long CODE_MINUTES = 10;
    private static final int MAX_ATTEMPTS = 3;

    final JTextField txtEmail = new Theme.HintField("name@example.com");
    private JButton defaultButton;

    public ForgotPasswordPanel() {
        Theme.limit(txtEmail, 80, false);
        JButton btnSend = Theme.primaryButton("Send reset link");
        btnSend.addActionListener(e -> send());
        defaultButton = btnSend;

        JPanel form = Theme.vbox();
        JLabel hint = new JLabel("<html><div style='text-align:center;color:#6B7C73'>Enter the email address linked to your account.</div></html>");
        hint.setHorizontalAlignment(SwingConstants.CENTER);
        Theme.addRow(form, hint, 0);
        Theme.addRow(form, Theme.labeled("Email address", txtEmail), 16);
        Theme.addRow(form, btnSend, 18);

        JPanel back = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        back.setOpaque(false);
        back.add(Theme.link("Back to Login", () -> Nav.toLogin(this)));
        Theme.addRow(form, back, 14);

        setLayout(new BorderLayout());
        add(Theme.authShell("FORGOT PASSWORD", "FORGOT PASSWORD", form, 380), BorderLayout.CENTER);
    }

    @Override public void addNotify() {
        super.addNotify();
        JRootPane rp = SwingUtilities.getRootPane(this);
        if (rp != null) rp.setDefaultButton(defaultButton);
    }

    private void send() {
        String email = txtEmail.getText().trim();
        if (!new FormCheck(txtEmail).test(txtEmail, Validator.email(email)).report(this)) return;
        DataStore.User user = DataStore.I.findByEmail(email);
        if (user == null) {
            Theme.error(this, "No account is linked to this email address.");
            return;
        }
        String code = Security.newCode();
        long expires = System.currentTimeMillis() + CODE_MINUTES * 60_000;
        Theme.info(this, "Verification code (simulated email)",
                "An email with a verification code would be sent to:\n" + email
                        + "\n\nThis prototype has no mail server, so the code is shown here:\n\n        " + code
                        + "\n\nThe code is valid for " + CODE_MINUTES + " minutes.");

        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            JTextField txtCode = Theme.field();
            Theme.limit(txtCode, 6, true);
            JPasswordField p1 = Theme.passwordField(), p2 = Theme.passwordField();
            Theme.limit(p1, 64, false);
            Theme.limit(p2, 64, false);
            JPanel p = Theme.vbox();
            Theme.addRow(p, Theme.labeled("Verification code", txtCode), 0);
            Theme.addRow(p, Theme.labeled("New password", p1), 10);
            Theme.addRow(p, Theme.labeled("Confirm new password", p2), 10);
            p.setPreferredSize(new Dimension(320, 210));
            if (JOptionPane.showConfirmDialog(this, p, "Reset password", JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;

            String np = new String(p1.getPassword()), nc = new String(p2.getPassword());
            FormCheck fc = new FormCheck(txtCode, p1, p2);
            String codeError = null;
            if (txtCode.getText().length() != 6) codeError = "Enter the 6-digit verification code.";
            else if (System.currentTimeMillis() > expires) codeError = "The code has expired. Please request a new one.";
            else if (!txtCode.getText().equals(code)) codeError = "The verification code is wrong (attempt " + attempt + " of " + MAX_ATTEMPTS + ").";
            fc.test(txtCode, codeError).test(p1, Validator.password(np)).test(p2, nc.isEmpty() ? "Please confirm the password." : Validator.confirm(np, nc));
            if (!fc.ok()) {
                fc.report(this);
                if (codeError != null && codeError.startsWith("The code has expired")) return;
                continue;
            }
            DataStore.I.changePassword(user.username(), np);
            Theme.info(this, "Password changed", "Your password was changed. You can now log in with the new password.");
            Nav.toLogin(this);
            return;
        }
        Theme.error(this, "Too many unsuccessful attempts. Please request a new code.");
    }
}
