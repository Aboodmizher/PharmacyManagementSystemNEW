package pharmacy;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Left navigation menu used by the Dashboard, Directory and Add Patient screens. */
public class SidebarPanel extends JPanel {

    public SidebarPanel(Component owner, String active) {
        setBackground(Theme.PRIMARY_DARK);
        setPreferredSize(new Dimension(190, 100));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(new EmptyBorder(18, 14, 18, 14));

        add(item("Dashboard", active, () -> Nav.go(owner, new DashboardFrame())));
        add(Box.createVerticalStrut(8));
        add(item("Patients & Doctors", active, () -> Nav.go(owner, new DirectoryFrame())));
        add(Box.createVerticalStrut(8));
        add(item("Add Patient", active, () -> Nav.go(owner, new AddPatientFrame())));
        add(Box.createVerticalStrut(8));
        add(item("Logout", active, () -> {
            if (JOptionPane.showConfirmDialog(owner, "Do you want to log out?", "Logout",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                DataStore.I.currentUser = null;
                Nav.go(owner, new LoginFrame());
            }
        }));
        add(Box.createVerticalGlue());

        DataStore.User u = DataStore.I.currentUser;
        if (u != null) {
            JLabel who = new JLabel("<html><div style='color:#D5EBDD'>Signed in as<br><b style='color:white'>"
                    + u.fullName() + "</b><br>" + u.role() + "</div></html>");
            who.setFont(Theme.BASE.deriveFont(11.5f));
            who.setAlignmentX(Component.LEFT_ALIGNMENT);
            add(who);
        }
    }

    private JButton item(String text, String active, Runnable action) {
        boolean isActive = text.equals(active);
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (isActive) {
                    g2.setColor(Color.WHITE);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                } else if (getModel().isRollover()) {
                    g2.setColor(new Color(255, 255, 255, 38));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(isActive ? Theme.BOLD : Theme.BASE);
        b.setForeground(isActive ? Theme.PRIMARY_DARK : Color.WHITE);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setContentAreaFilled(false);
        b.setBorder(new EmptyBorder(9, 14, 9, 14));
        b.setFocusPainted(false);
        b.setOpaque(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        if (!isActive || text.equals("Logout")) b.addActionListener(e -> action.run());
        return b;
    }
}
