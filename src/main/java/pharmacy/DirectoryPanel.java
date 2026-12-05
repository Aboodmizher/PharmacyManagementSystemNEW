package pharmacy;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/** Screen 5 - Patient and Doctor Directory. */
public class DirectoryPanel extends JPanel {

    final JTextField txtSearch = new Theme.HintField("Search by name or file no.");
    final JComboBox<String> cmbDoctor;
    private final DefaultTableModel patientModel = Theme.model("File No.", "Patient Name", "Phone", "Doctor", "Action");
    private final DefaultTableModel doctorModel = Theme.model("Doctor ID", "Doctor Name", "Phone", "Specialty");
    private final JTable patientTable = new JTable(patientModel);
    final JTabbedPane tabs = new JTabbedPane();

    public DirectoryPanel() {

        List<String> docs = new ArrayList<>();
        docs.add("All doctors");
        docs.addAll(DataStore.I.doctorNames());
        cmbDoctor = Theme.combo(docs.toArray(new String[0]));
        cmbDoctor.setPreferredSize(new Dimension(170, 34));

        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setOpaque(false);
        content.add(Theme.title("PATIENT & DOCTOR DIRECTORY"), BorderLayout.NORTH);

        // toolbar
        txtSearch.setPreferredSize(new Dimension(240, 34));
        JButton btnSearch = Theme.primaryButton("Search");
        JButton btnAdd = Theme.outlineButton("Add New Patient");
        btnSearch.addActionListener(e -> load());
        txtSearch.addActionListener(e -> load());
        cmbDoctor.addActionListener(e -> load());
        btnAdd.addActionListener(e -> Nav.go(this, new AddPatientFrame()));
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        bar.setOpaque(false);
        bar.add(txtSearch); bar.add(cmbDoctor); bar.add(btnSearch); bar.add(btnAdd);

        // tabs
        tabs.setFont(Theme.BOLD);
        tabs.addTab("Patients", Theme.table(patientTable));
        tabs.addTab("Doctors", Theme.table(new JTable(doctorModel)));
        tabs.addChangeListener(e -> cmbDoctor.setEnabled(tabs.getSelectedIndex() == 0));

        patientTable.getColumnModel().getColumn(0).setPreferredWidth(80);
        patientTable.getColumnModel().getColumn(4).setPreferredWidth(110);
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
    }

    /** Fill both tables using the search text and doctor filter. */
    void load() {
        String q = txtSearch.getText().trim().toLowerCase();
        String doc = cmbDoctor.getSelectedIndex() <= 0 ? null : (String) cmbDoctor.getSelectedItem();
        patientModel.setRowCount(0);
        for (DataStore.Patient p : DataStore.I.patients) {
            boolean match = q.isEmpty() || p.name().toLowerCase().contains(q) || p.fileNo().toLowerCase().contains(q)
                    || p.phone().contains(q);
            if (match && (doc == null || doc.equals(p.doctor())))
                patientModel.addRow(new Object[]{p.fileNo(), p.name(), p.phone(), p.doctor(), "View / Delete"});
        }
        doctorModel.setRowCount(0);
        for (DataStore.Doctor d : DataStore.I.doctors) {
            if (q.isEmpty() || d.name().toLowerCase().contains(q) || d.specialty().toLowerCase().contains(q)
                    || d.id().toLowerCase().contains(q))
                doctorModel.addRow(new Object[]{d.id(), d.name(), d.phone(), d.specialty()});
        }
    }

    private void patientAction(String fileNo) {
        DataStore.Patient p = DataStore.I.patients.stream().filter(x -> x.fileNo().equals(fileNo)).findFirst().orElse(null);
        if (p == null) return;
        String details = "File No: " + p.fileNo() + "\nName: " + p.name() + "\nPhone: " + p.phone()
                + "\nDate of birth: " + p.dob() + "\nGender: " + p.gender() + "\nDoctor: " + p.doctor()
                + "\nEmail: " + (p.email().isEmpty() ? "-" : p.email())
                + "\nInsurance no.: " + (p.insurance().isEmpty() ? "-" : p.insurance())
                + "\nAddress: " + p.address() + "\nNotes: " + (p.notes().isEmpty() ? "-" : p.notes());
        int choice = JOptionPane.showOptionDialog(this, details, "Patient " + p.fileNo(), JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE, null, new String[]{"Close", "Delete patient"}, "Close");
        if (choice == 1 && JOptionPane.showConfirmDialog(this, "Delete " + p.name() + " permanently?", "Confirm delete",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION) {
            DataStore.I.patients.remove(p);
            load();
        }
    }
}
