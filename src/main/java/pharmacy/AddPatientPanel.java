package pharmacy;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/** Screen 6 - Add New Patient. */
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

    public AddPatientPanel() {

        List<String> docs = new ArrayList<>();
        docs.add("Select doctor");
        docs.addAll(DataStore.I.doctorNames());
        cmbDoctor = Theme.combo(docs.toArray(new String[0]));

        txtNotes.setLineWrap(true);
        txtNotes.setWrapStyleWord(true);
        Theme.style(txtNotes);
        txtNotes.setBorder(new EmptyBorder(6, 9, 6, 9));
        JScrollPane notesScroll = new JScrollPane(txtNotes);
        notesScroll.setBorder(new LineBorder(Theme.BORDER, 1, true));
        notesScroll.setPreferredSize(new Dimension(100, 80));

        JButton btnSave = Theme.primaryButton("Save Patient");
        JButton btnClear = Theme.outlineButton("Clear");
        JButton btnBack = Theme.outlineButton("Back");
        btnSave.addActionListener(e -> save());
        btnClear.addActionListener(e -> clear());
        btnBack.addActionListener(e -> Nav.go(this, new DirectoryFrame()));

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
        content.add(Theme.title("ADD NEW PATIENT"), BorderLayout.NORTH);
        content.add(card, BorderLayout.CENTER);

        setLayout(new BorderLayout());
        add(Theme.appShell(this, "ADD PATIENT", "Add Patient", content), BorderLayout.CENTER);
        clear();
    }

    void clear() {
        txtName.setText("");
        txtFileNo.setText(DataStore.I.nextFileNo());
        txtPhone.setText(""); txtDob.setText(""); txtEmail.setText(""); txtInsurance.setText("");
        txtAddress.setText(""); txtNotes.setText("");
        cmbGender.setSelectedIndex(0); cmbDoctor.setSelectedIndex(0);
        txtName.requestFocusInWindow();
    }

    private void save() {
        String name = txtName.getText().trim(), fileNo = txtFileNo.getText().trim();
        String phone = txtPhone.getText().trim(), dob = txtDob.getText().trim();
        String email = txtEmail.getText().trim(), address = txtAddress.getText().trim();

        if (name.isEmpty() || fileNo.isEmpty() || phone.isEmpty() || dob.isEmpty() || address.isEmpty()) {
            Theme.error(this, "Please fill in name, file number, phone, date of birth and address."); return;
        }
        if (DataStore.I.fileNoTaken(fileNo)) {
            Theme.error(this, "File number " + fileNo + " already exists."); return;
        }
        if (!phone.matches("^\\+?\\d{9,14}$")) {
            Theme.error(this, "Phone number must contain 9 to 14 digits."); return;
        }
        try {
            if (LocalDate.parse(dob).isAfter(LocalDate.now())) {
                Theme.error(this, "Date of birth cannot be in the future."); return;
            }
        } catch (DateTimeParseException ex) {
            Theme.error(this, "Date of birth must be in the format YYYY-MM-DD."); return;
        }
        if (cmbGender.getSelectedIndex() == 0) { Theme.error(this, "Please select the gender."); return; }
        if (cmbDoctor.getSelectedIndex() == 0) { Theme.error(this, "Please select the doctor."); return; }
        if (!email.isEmpty() && !email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            Theme.error(this, "Please enter a valid email address or leave it empty."); return;
        }
        DataStore.I.patients.add(new DataStore.Patient(fileNo, name, phone, dob,
                (String) cmbGender.getSelectedItem(), (String) cmbDoctor.getSelectedItem(), email,
                txtInsurance.getText().trim(), address, txtNotes.getText().trim()));
        Theme.info(this, "Patient saved", "Patient " + name + " was saved with file number " + fileNo + ".");
        clear();
    }
}
