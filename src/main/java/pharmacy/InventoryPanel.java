package pharmacy;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;

/** Inventory management: search, add, update and delete medicines. The status column warns about low stock and expiry. */
public class InventoryPanel extends JPanel {

    final JTextField txtSearch = new Theme.HintField("Search medicine...");
    final JTextField txtName = new Theme.HintField("Medicine name");
    final JTextField txtQty = new Theme.HintField("0");
    final JTextField txtPrice = new Theme.HintField("0.000");
    final JTextField txtExpiry = new Theme.HintField("YYYY-MM-DD");
    private final DefaultTableModel model = Theme.model("Medicine", "Qty", "Price (JD)", "Expiry", "Status");
    private final JTable table = new JTable(model);
    private String selectedName;

    public InventoryPanel() {
        Theme.limit(txtSearch, 50, false);
        Theme.limit(txtName, 50, false);
        Theme.limit(txtQty, 6, true);
        Theme.limit(txtPrice, 9, false);
        Theme.limit(txtExpiry, 10, false);

        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setOpaque(false);
        content.add(Theme.title("INVENTORY"), BorderLayout.NORTH);

        JButton btnSearch = Theme.primaryButton("Search");
        txtSearch.setPreferredSize(new Dimension(260, 34));
        btnSearch.addActionListener(e -> load());
        txtSearch.addActionListener(e -> load());
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        bar.setOpaque(false);
        bar.add(txtSearch); bar.add(btnSearch);

        JScrollPane sp = Theme.table(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setPreferredWidth(170);
        table.getColumnModel().getColumn(1).setPreferredWidth(45);
        table.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) fillForm(); });

        JPanel left = new JPanel(new BorderLayout(0, 12));
        left.setOpaque(false);
        left.add(bar, BorderLayout.NORTH);
        left.add(sp, BorderLayout.CENTER);

        JButton btnAdd = Theme.primaryButton("Add"), btnUpdate = Theme.outlineButton("Update");
        JButton btnDelete = Theme.dangerButton("Delete"), btnClear = Theme.outlineButton("Clear");
        btnAdd.addActionListener(e -> save(true));
        btnUpdate.addActionListener(e -> save(false));
        btnDelete.addActionListener(e -> delete());
        btnClear.addActionListener(e -> clearForm());

        JPanel form = Theme.vbox();
        Theme.addRow(form, Theme.labeled("Medicine name", txtName), 0);
        Theme.addRow(form, Theme.row(Theme.labeled("Quantity", txtQty), Theme.labeled("Unit price (JD)", txtPrice)), 12);
        Theme.addRow(form, Theme.labeled("Expiry date", txtExpiry), 12);
        JPanel b1 = new JPanel(new GridLayout(1, 2, 10, 0)); b1.setOpaque(false); b1.add(btnAdd); b1.add(btnUpdate);
        JPanel b2 = new JPanel(new GridLayout(1, 2, 10, 0)); b2.setOpaque(false); b2.add(btnDelete); b2.add(btnClear);
        Theme.addRow(form, b1, 18);
        Theme.addRow(form, b2, 8);
        JLabel hint = new JLabel("<html><div style='color:#6B7C73;width:200px'>Select a row to edit or delete it. "
                + "Low stock is " + DataStore.LOW_STOCK_LIMIT + " or fewer units.</div></html>");
        Theme.addRow(form, hint, 14);

        JPanel card = Theme.card();
        card.setLayout(new BorderLayout());
        card.add(form, BorderLayout.NORTH);
        card.setPreferredSize(new Dimension(290, 100));

        JPanel center = new JPanel(new BorderLayout(16, 0));
        center.setOpaque(false);
        center.add(left, BorderLayout.CENTER);
        center.add(card, BorderLayout.EAST);
        content.add(center, BorderLayout.CENTER);

        setLayout(new BorderLayout());
        add(Theme.appShell(this, "INVENTORY", "Inventory", content), BorderLayout.CENTER);
        load();
    }

    void load() {
        String q = txtSearch.getText().trim().toLowerCase();
        model.setRowCount(0);
        for (DataStore.Medicine m : DataStore.I.medicines())
            if (q.isEmpty() || m.name().toLowerCase().contains(q))
                model.addRow(new Object[]{m.name(), m.qty(), String.format("%.3f", m.price()), m.expiry(), DataStore.status(m)});
    }

    private void fillForm() {
        int r = table.getSelectedRow();
        if (r < 0) return;
        DataStore.Medicine m = DataStore.I.findMedicine((String) model.getValueAt(r, 0));
        if (m == null) return;
        selectedName = m.name();
        txtName.setText(m.name()); txtQty.setText(String.valueOf(m.qty()));
        txtPrice.setText(String.format("%.3f", m.price())); txtExpiry.setText(m.expiry().toString());
        new FormCheck(txtName, txtQty, txtPrice, txtExpiry);
    }

    void clearForm() {
        selectedName = null;
        table.clearSelection();
        txtName.setText(""); txtQty.setText(""); txtPrice.setText(""); txtExpiry.setText("");
        new FormCheck(txtName, txtQty, txtPrice, txtExpiry);
        txtName.requestFocusInWindow();
    }

    FormCheck check(boolean adding) {
        FormCheck fc = new FormCheck(txtName, txtQty, txtPrice, txtExpiry);
        String nameErr = Validator.medicineName(txtName.getText());
        if (nameErr == null) {
            DataStore.Medicine other = DataStore.I.findMedicine(txtName.getText().trim());
            if (other != null && (adding || !other.name().equalsIgnoreCase(selectedName)))
                nameErr = "A medicine named \"" + other.name() + "\" already exists.";
        }
        fc.test(txtName, nameErr);
        fc.test(txtQty, Validator.quantity(txtQty.getText()));
        fc.test(txtPrice, Validator.price(txtPrice.getText()));
        fc.test(txtExpiry, adding ? Validator.futureDate(txtExpiry.getText(), "Expiry date") : Validator.date(txtExpiry.getText(), "Expiry date"));
        return fc;
    }

    private void save(boolean adding) {
        if (!adding && selectedName == null) { Theme.error(this, "Select a medicine from the table first."); return; }
        if (!check(adding).report(this)) return;
        DataStore.Medicine m = new DataStore.Medicine(txtName.getText().trim(), Integer.parseInt(txtQty.getText().trim()),
                Double.parseDouble(txtPrice.getText().trim()), LocalDate.parse(txtExpiry.getText().trim()));
        try {
            if (adding) DataStore.I.addMedicine(m); else DataStore.I.updateMedicine(selectedName, m);
        } catch (IllegalArgumentException ex) {
            Theme.error(this, ex.getMessage());
            return;
        }
        clearForm();
        load();
    }

    private void delete() {
        if (selectedName == null) { Theme.error(this, "Select a medicine from the table first."); return; }
        if (JOptionPane.showConfirmDialog(this, "Delete " + selectedName + " from the inventory?", "Confirm delete",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION) return;
        try {
            DataStore.I.deleteMedicine(selectedName);
        } catch (IllegalArgumentException ex) {
            Theme.error(this, ex.getMessage());
            return;
        }
        clearForm();
        load();
    }
}
