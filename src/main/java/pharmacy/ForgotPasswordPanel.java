package pharmacy;

import javax.swing.*;
import java.awt.*;
import java.awt.FlowLayout;

/** Screen 3 - Forgot Password. */
public class ForgotPasswordPanel extends JPanel {

    private JButton defaultButton;

    @Override public void addNotify() {
        super.addNotify();
        JRootPane rp = SwingUtilities.getRootPane(this);
        if (rp != null && defaultButton != null) rp.setDefaultButton(defaultButton);
    }


    final JTextField txtEmail = new Theme.HintField("name@example.com");

    public ForgotPasswordPanel() {

        JButton btnSend = Theme.primaryButton("Send reset link");
        btnSend.addActionListener(e -> send());

        JPanel form = Theme.vbox();
        JLabel hint = new JLabel("<html><div style='text-align:center;color:#6B7C73'>Enter the email address linked to your account.</div></html>");
        hint.setHorizontalAlignment(SwingConstants.CENTER);
        Theme.addRow(form, hint, 0);
        Theme.addRow(form, Theme.labeled("Email address", txtEmail), 16);
        Theme.addRow(form, btnSend, 18);

        JPanel back = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        back.setOpaque(false);
        back.add(Theme.link("Back to Login", () -> Nav.go(this, new LoginFrame())));
        Theme.addRow(form, back, 14);

        setLayout(new BorderLayout());
        add(Theme.authShell("FORGOT PASSWORD", "FORGOT PASSWORD", form, 380), BorderLayout.CENTER);
        defaultButton = btnSend;
    }

    private void send() {
        String email = txtEmail.getText().trim();
        if (!email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            Theme.error(this, "Please enter a valid email address.");
            return;
        }
        if (!DataStore.I.emailExists(email)) {
            Theme.error(this, "No account is linked to this email address.");
            return;
        }
        Theme.info(this, "Reset link sent",
                "A password reset link has been sent to:\n" + email + "\n\n(Simulated in this prototype.)");
        Nav.go(this, new LoginFrame());
    }
}
