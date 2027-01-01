package pharmacy;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.Component;
import java.util.ArrayList;
import java.util.List;

/**
 * Collects the validation errors of one form. Fields that fail get a red border, and
 * {@link #report(Component)} shows all the messages together and focuses the first bad field.
 */
public final class FormCheck {

    private static final String KEY = "originalBorder";
    private final List<String> errors = new ArrayList<>();
    private JComponent firstBad;

    public FormCheck(JComponent... fields) {
        for (JComponent f : fields) {
            Object b = f.getClientProperty(KEY);
            if (b instanceof Border) f.setBorder((Border) b);
        }
    }

    /** Registers {@code error} (if not null) for field {@code f}. */
    public FormCheck test(JComponent f, String error) {
        if (error != null) {
            errors.add(error);
            if (f.getClientProperty(KEY) == null) f.putClientProperty(KEY, f.getBorder());
            f.setBorder(new CompoundBorder(new LineBorder(Theme.DANGER, 2, true), new EmptyBorder(3, 8, 3, 8)));
            if (firstBad == null) firstBad = f;
        }
        return this;
    }

    public boolean ok() { return errors.isEmpty(); }

    public List<String> errors() { return errors; }

    /** Returns true when valid; otherwise shows the list of problems and returns false. */
    public boolean report(Component parent) {
        if (errors.isEmpty()) return true;
        StringBuilder sb = new StringBuilder("<html><b>Please fix the following:</b><ul style='margin-top:4px'>");
        for (String e : errors) sb.append("<li>").append(e.replace("<", "&lt;")).append("</li>");
        sb.append("</ul></html>");
        JOptionPane.showMessageDialog(parent, sb.toString(), "Validation", JOptionPane.WARNING_MESSAGE);
        if (firstBad != null) firstBad.requestFocusInWindow();
        return false;
    }
}
