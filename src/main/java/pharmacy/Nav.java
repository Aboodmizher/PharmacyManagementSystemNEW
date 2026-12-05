package pharmacy;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Window;

/** Tiny navigation helper: show the next screen at the same position and close the current one. */
final class Nav {
    private Nav() { }
    static void go(Component from, JFrame to) {
        Window w = SwingUtilities.getWindowAncestor(from);
        if (w != null) to.setLocation(w.getLocation());
        to.setVisible(true);
        if (w != null) w.dispose();
    }
}
