package pharmacy;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** Screen 6 - Add New Patient. Also used to edit an existing patient (file number is then read-only). */
public class AddPatientPanel extends JPanel {

    final JTextField txtName = new Theme.HintField("Patient full name");
    final JTextField txtFileNo = Theme.field();
    final JTextField txtPhone = new Theme.HintField("07XXXXXXXX");
    final JTextField txtDob = new Theme.HintField("YYYY-MM-DD");
    final JComboBox<String> cmbGender = Theme.combo(new String[]{"Select gender", "Male", "Female"});
    final JComboBox<String> cmbDoctor;
    final JTextField txtEmail = new Theme.HintField("name@example.com (optional)");
    final JTextField txtInsurance = new Theme.HintField("Insurance number (optional)");
    final JTextField txtAddress = new Theme.HintField("City, street");
    final JTextArea txtNotes = new JTextArea(3, 20);
    private final DataStore.Patient editing;

    public AddPatientPanel(DataStore.Patient edit) {
        this.editing = edit;
        List<String> docs = new ArrayList<>();
        docs.add("Select doctor");
        docs.addAll(DataStore.I.doctorNames());
        cmbDoctor = Theme.combo(docs.toArray(new String[0]));

        Theme.limit(txtName, 50, false);
        Theme.limit(txtFileNo, 12, false);
        Theme.limit(txtPhone, 10, true);
        Theme.limit(txtDob, 10, false);
        Theme.limit(txtEmail, 80, false);
        Theme.limit(txtInsurance, 20, false);
        Theme.limit(txtAddress, 100, false);
        Theme.limit(txtNotes, 200, false);

        txtNotes.setLineWrap(true);
        txtNotes.setWrapStyleWord(true);
        Theme.style(txtNotes);
        txtNotes.setBorder(new EmptyBorder(6, 9, 6, 9));
        JScrollPane notesScroll = new JScrollPane(txtNotes);
        notesScroll.setBorder(new LineBorder(Theme.BORDER, 1, true));
        notesScroll.setPreferredSize(new Dimension(100, 80));

        JButton btnSave = Theme.primaryButton(edit == null ? "Save Patient" : "Update Patient");
        JButton btnClear = Theme.outlineButton(edit == null ? "Clear" : "Reset");
        JButton btnBack = Theme.outlineButton("Back");
        btnSave.addActionListener(e -> save());
        btnClear.addActionListener(e -> clear());
        btnBack.addActionListener(e -> Nav.toDirectory(this));

        JPanel form = Theme.vbox();
        Theme.addRow(form, Theme.row(Theme.labeled("Full name", txtName), Theme.labeled("File number", txtFileNo)), 0);
        Theme.addRow(form, Theme.row(Theme.labeled("Phone number", txtPhone), Theme.labeled("Date of birth", txtDob)), 12);
        Theme.addRow(form, Theme.row(Theme.labeled("Gender", cmbGender), Theme.labeled("Doctor", cmbDoctor)), 12);
        Theme.addRow(form, Theme.row(Theme.labeled("Email", txtEmail), Theme.labeled("Insurance number", txtInsurance)), 12);
        Theme.addRow(form, Theme.labeled("Address", txtAddress), 12);
        Theme.addRow(form, Theme.labeled("Notes", notesScroll), 12);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttons.setOpaque(false);
        buttons.add(btnSave); buttons.add(btnClear); buttons.add(btnBack);
        Theme.addRow(form, buttons, 18);

        JPanel card = Theme.card();
        card.setLayout(new BorderLayout());
        card.add(form, BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setOpaque(false);
        content.add(Theme.title(edit == null ? "ADD NEW PATIENT" : "EDIT PATIENT " + edit.fileNo()), BorderLayout.NORTH);
        content.add(card, BorderLayout.CENTER);

        setLayout(new BorderLayout());
        add(Theme.appShell(this, edit == null ? "ADD PATIENT" : "EDIT PATIENT", "Add Patient", content), BorderLayout.CENTER);
        clear();
    }

    void clear() {
        new FormCheck(txtName, txtFileNo, txtPhone, txtDob, cmbGender, cmbDoctor, txtEmail, txtInsurance, txtAddress, txtNotes);
        if (editing == null) {
            txtName.setText(""); txtFileNo.setText(DataStore.I.nextFileNo());
            txtPhone.setText(""); txtDob.setText(""); txtEmail.setText(""); txtInsurance.setText("");
            txtAddress.setText(""); txtNotes.setText("");
            cmbGender.setSelectedIndex(0); cmbDoctor.setSelectedIndex(0);
        } else {
            txtName.setText(editing.name()); txtFileNo.setText(editing.fileNo()); txtFileNo.setEditable(false);
            txtPhone.setText(editing.phone()); txtDob.setText(editing.dob()); txtEmail.setText(editing.email());
            txtInsurance.setText(editing.insurance()); txtAddress.setText(editing.address()); txtNotes.setText(editing.notes());
            cmbGender.setSelectedItem(editing.gender()); cmbDoctor.setSelectedItem(editing.doctor());
        }
        txtName.requestFocusInWindow();
    }

    /** Validates every field (marks the bad ones red) without showing a message. */
    FormCheck check() {
        FormCheck fc = new FormCheck(txtName, txtFileNo, txtPhone, txtDob, cmbGender, cmbDoctor, txtEmail, txtInsurance, txtAddress, txtNotes);
        String fileNo = txtFileNo.getText().trim();
        String fileErr = Validator.required(fileNo, "File number");
        if (fileErr == null && !fileNo.matches("^[A-Za-z0-9-]{3,12}$")) fileErr = "File number must be 3 to 12 letters, digits or '-'.";
        if (fileErr == null && editing == null && DataStore.I.fileNoTaken(fileNo)) fileErr = "File number " + fileNo + " already exists.";
        fc.test(txtName, Validator.personName(txtName.getText(), "Full name"));
        fc.test(txtFileNo, fileErr);
        fc.test(txtPhone, Validator.phone(txtPhone.getText()));
        fc.test(txtDob, Validator.birthDate(txtDob.getText()));
        fc.test(cmbGender, cmbGender.getSelectedIndex() == 0 ? "Please select the gender." : null);
        fc.test(cmbDoctor, cmbDoctor.getSelectedIndex() == 0 ? "Please select the doctor." : null);
        fc.test(txtEmail, Validator.optionalEmail(txtEmail.getText()));
        fc.test(txtInsurance, Validator.insurance(txtInsurance.getText()));
        fc.test(txtAddress, Validator.address(txtAddress.getText()));
        fc.test(txtNotes, Validator.maxLength(txtNotes.getText(), 200, "Notes"));
        return fc;
    }

    private void save() {
        if (!check().report(this)) return;
        DataStore.Patient p = new DataStore.Patient(txtFileNo.getText().trim(), txtName.getText().trim(), txtPhone.getText().trim(),
                txtDob.getText().trim(), (String) cmbGender.getSelectedItem(), (String) cmbDoctor.getSelectedItem(),
                txtEmail.getText().trim(), txtInsurance.getText().trim(), txtAddress.getText().trim(), txtNotes.getText().trim());
        try {
            if (editing == null) DataStore.I.addPatient(p); else DataStore.I.updatePatient(p);
        } catch (IllegalArgumentException ex) {
            Theme.error(this, ex.getMessage());
            return;
        }
        Theme.info(this, "Patient saved", "Patient " + p.name() + " was " + (editing == null ? "saved" : "updated")
                + " (file number " + p.fileNo() + ").");
        if (editing == null) clear(); else Nav.toDirectory(this);
    }
}
