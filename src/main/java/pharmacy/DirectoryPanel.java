package pharmacy;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/** Screen 5 - Patient and Doctor Directory: search, filter, view / edit / delete patients, manage doctors. */
public class DirectoryPanel extends JPanel {

    /** After adding/editing a doctor the screen reloads and should stay on the Doctors tab. */
    private static boolean reopenOnDoctors;

    final JTextField txtSearch = new Theme.HintField("Search by name or file no.");
    final JComboBox<String> cmbDoctor;
    private final DefaultTableModel patientModel = Theme.model("File No.", "Patient Name", "Phone", "Doctor", "Action");
    private final DefaultTableModel doctorModel = Theme.model("Doctor ID", "Doctor Name", "Phone", "Specialty");
    private final JTable patientTable = new JTable(patientModel);
    private final JTable doctorTable = new JTable(doctorModel);
    final JTabbedPane tabs = new JTabbedPane();

    public DirectoryPanel() {
        Theme.limit(txtSearch, 50, false);
        List<String> docs = new ArrayList<>();
        docs.add("All doctors");
        docs.addAll(DataStore.I.doctorNames());
        cmbDoctor = Theme.combo(docs.toArray(new String[0]));
        cmbDoctor.setPreferredSize(new Dimension(190, 34));

        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setOpaque(false);
        content.add(Theme.title("PATIENT & DOCTOR DIRECTORY"), BorderLayout.NORTH);

        txtSearch.setPreferredSize(new Dimension(240, 34));
        JButton btnSearch = Theme.primaryButton("Search");
        JButton btnAdd = Theme.outlineButton("Add New Patient");
        btnSearch.addActionListener(e -> load());
        txtSearch.addActionListener(e -> load());
        cmbDoctor.addActionListener(e -> load());
        btnAdd.addActionListener(e -> Nav.toAddPatient(this));
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        bar.setOpaque(false);
        bar.add(txtSearch); bar.add(cmbDoctor); bar.add(btnSearch); bar.add(btnAdd);

        JPanel doctorsTab = new JPanel(new BorderLayout(0, 8));
        doctorsTab.setOpaque(false);
        JPanel docButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        docButtons.setOpaque(false);
        JButton dAdd = Theme.primaryButton("Add Doctor"), dEdit = Theme.outlineButton("Edit Doctor"), dDel = Theme.dangerButton("Delete Doctor");
        dAdd.addActionListener(e -> doctorDialog(null));
        dEdit.addActionListener(e -> {
            int r = doctorTable.getSelectedRow();
            if (r < 0) { Theme.error(this, "Select a doctor from the table first."); return; }
            doctorDialog(findDoctor((String) doctorModel.getValueAt(r, 0)));
        });
        dDel.addActionListener(e -> deleteDoctor());
        docButtons.add(dAdd); docButtons.add(dEdit); docButtons.add(dDel);
        doctorsTab.add(docButtons, BorderLayout.NORTH);
        doctorsTab.add(Theme.table(doctorTable), BorderLayout.CENTER);

        tabs.setFont(Theme.BOLD);
        tabs.addTab("Patients", Theme.table(patientTable));
        tabs.addTab("Doctors", doctorsTab);
        tabs.addChangeListener(e -> cmbDoctor.setEnabled(tabs.getSelectedIndex() == 0));

        patientTable.getColumnModel().getColumn(0).setPreferredWidth(70);
        patientTable.getColumnModel().getColumn(4).setPreferredWidth(150);
        patientTable.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                int row = patientTable.rowAtPoint(e.getPoint()), col = patientTable.columnAtPoint(e.getPoint());
                if (row >= 0 && (col == 4 || e.getClickCount() == 2)) patientAction((String) patientModel.getValueAt(row, 0));
            }
        });

        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setOpaque(false);
        center.add(bar, BorderLayout.NORTH);
        center.add(tabs, BorderLayout.CENTER);
        content.add(center, BorderLayout.CENTER);

        setLayout(new BorderLayout());
        add(Theme.appShell(this, "DIRECTORY", "Patients & Doctors", content), BorderLayout.CENTER);
        load();
        if (reopenOnDoctors) { tabs.setSelectedIndex(1); reopenOnDoctors = false; }
    }

    /** Fill both tables using the search text and the doctor filter. */
    void load() {
        String q = txtSearch.getText().trim().toLowerCase();
        String doc = cmbDoctor.getSelectedIndex() <= 0 ? null : (String) cmbDoctor.getSelectedItem();
        patientModel.setRowCount(0);
        for (DataStore.Patient p : DataStore.I.patients()) {
            boolean match = q.isEmpty() || p.name().toLowerCase().contains(q) || p.fileNo().toLowerCase().contains(q) || p.phone().contains(q);
            if (match && (doc == null || doc.equals(p.doctor())))
                patientModel.addRow(new Object[]{p.fileNo(), p.name(), p.phone(), p.doctor(), "View / Edit / Delete"});
        }
        doctorModel.setRowCount(0);
        for (DataStore.Doctor d : DataStore.I.doctors()) {
            if (q.isEmpty() || d.name().toLowerCase().contains(q) || d.specialty().toLowerCase().contains(q) || d.id().toLowerCase().contains(q))
                doctorModel.addRow(new Object[]{d.id(), d.name(), d.phone(), d.specialty()});
        }
    }

    private void patientAction(String fileNo) {
        DataStore.Patient p = DataStore.I.findPatient(fileNo);
        if (p == null) return;
        String details = "File No: " + p.fileNo() + "\nName: " + p.name() + "\nPhone: " + p.phone()
                + "\nDate of birth: " + p.dob() + "\nGender: " + p.gender() + "\nDoctor: " + p.doctor()
                + "\nEmail: " + (p.email().isEmpty() ? "-" : p.email())
                + "\nInsurance no.: " + (p.insurance().isEmpty() ? "-" : p.insurance())
                + "\nAddress: " + p.address() + "\nNotes: " + (p.notes().isEmpty() ? "-" : p.notes());
        int choice = JOptionPane.showOptionDialog(this, details, "Patient " + p.fileNo(), JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE, null, new String[]{"Close", "Edit", "Delete"}, "Close");
        if (choice == 1) {
            Nav.toEditPatient(this, p);
        } else if (choice == 2 && JOptionPane.showConfirmDialog(this, "Delete " + p.name() + " permanently?", "Confirm delete",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION) {
            DataStore.I.deletePatient(p.fileNo());
            load();
        }
    }

    private DataStore.Doctor findDoctor(String id) {
        return DataStore.I.doctors().stream().filter(d -> d.id().equals(id)).findFirst().orElse(null);
    }

    private void deleteDoctor() {
        int r = doctorTable.getSelectedRow();
        if (r < 0) { Theme.error(this, "Select a doctor from the table first."); return; }
        String id = (String) doctorModel.getValueAt(r, 0), name = (String) doctorModel.getValueAt(r, 1);
        if (JOptionPane.showConfirmDialog(this, "Delete " + name + "?", "Confirm delete", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION) return;
        try {
            DataStore.I.deleteDoctor(id);
            reopenOnDoctors = true;
            Nav.toDirectory(this);
        } catch (IllegalArgumentException ex) {
            Theme.error(this, ex.getMessage());
        }
    }

    /** Add (existing == null) or edit a doctor in a dialog; the dialog stays open until the data is valid or cancelled. */
    private void doctorDialog(DataStore.Doctor existing) {
        JTextField name = new Theme.HintField("Dr. Full Name"), phone = new Theme.HintField("07XXXXXXXX"), spec = new Theme.HintField("e.g. Cardiology");
        Theme.limit(name, 50, false); Theme.limit(phone, 10, true); Theme.limit(spec, 40, false);
        if (existing != null) { name.setText(existing.name()); phone.setText(existing.phone()); spec.setText(existing.specialty()); }
        JPanel p = Theme.vbox();
        Theme.addRow(p, Theme.labeled("Doctor name", name), 0);
        Theme.addRow(p, Theme.labeled("Phone number", phone), 10);
        Theme.addRow(p, Theme.labeled("Specialty", spec), 10);
        p.setPreferredSize(new Dimension(330, 210));
        while (JOptionPane.showConfirmDialog(this, p, existing == null ? "Add Doctor" : "Edit Doctor",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            FormCheck fc = new FormCheck(name, phone, spec)
                    .test(name, Validator.personName(name.getText(), "Doctor name"))
                    .test(phone, Validator.phone(phone.getText()))
                    .test(spec, Validator.required(spec.getText(), "Specialty") != null ? "Specialty is required."
                            : Validator.maxLength(spec.getText().trim(), 40, "Specialty"));
            if (!fc.report(this)) continue;
            try {
                if (existing == null) DataStore.I.addDoctor(name.getText(), phone.getText(), spec.getText());
                else DataStore.I.updateDoctor(new DataStore.Doctor(existing.id(), name.getText().trim(), phone.getText().trim(), spec.getText().trim()));
            } catch (IllegalArgumentException ex) {
                Theme.error(this, ex.getMessage());
                continue;
            }
            reopenOnDoctors = true;
            Nav.toDirectory(this);
            return;
        }
    }
}
