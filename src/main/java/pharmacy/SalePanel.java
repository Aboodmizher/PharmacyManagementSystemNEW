package pharmacy;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** New Sale: build a cart, apply an optional discount, complete the sale (stock is reduced and the invoice is saved). */
public class SalePanel extends JPanel {

    final JComboBox<String> cmbPatient;
    final JComboBox<String> cmbMedicine = new JComboBox<>();
    final JSpinner spnQty = new JSpinner(new SpinnerNumberModel(1, 1, 500, 1));
    final JTextField txtDiscount = new Theme.HintField("0");
    private final DefaultTableModel cartModel = Theme.model("Medicine", "Qty", "Unit price", "Total");
    private final JTable cartTable = new JTable(cartModel);
    private final JLabel lblSub = new JLabel("0.00 JD"), lblDisc = new JLabel("0.00 JD"), lblTotal = new JLabel("0.00 JD");
    final List<DataStore.SaleItem> cart = new ArrayList<>();
    private List<DataStore.Medicine> available = new ArrayList<>();

    public SalePanel() {
        Theme.limit(txtDiscount, 5, false);
        List<String> pats = new ArrayList<>();
        pats.add("Walk-in customer");
        for (DataStore.Patient p : DataStore.I.patients()) pats.add(p.fileNo() + " - " + p.name());
        cmbPatient = Theme.combo(pats.toArray(new String[0]));
        cmbMedicine.setFont(Theme.BASE);
        cmbMedicine.setPreferredSize(new Dimension(100, 34));
        reloadMedicines();

        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setOpaque(false);
        content.add(Theme.title("NEW SALE"), BorderLayout.NORTH);

        JButton btnAdd = Theme.primaryButton("Add to cart");
        btnAdd.addActionListener(e -> addToCart());
        JPanel pick = new JPanel(new GridBagLayout());
        pick.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(0, 0, 0, 12); g.fill = GridBagConstraints.HORIZONTAL; g.weighty = 0;
        g.gridx = 0; g.weightx = 0.35; pick.add(Theme.labeled("Customer", cmbPatient), g);
        g.gridx = 1; g.weightx = 0.45; pick.add(Theme.labeled("Medicine", cmbMedicine), g);
        spnQty.setFont(Theme.BASE);
        spnQty.setPreferredSize(new Dimension(80, 34));
        g.gridx = 2; g.weightx = 0; pick.add(Theme.labeled("Quantity", spnQty), g);
        g.gridx = 3; g.insets = new Insets(18, 0, 0, 0); pick.add(btnAdd, g);

        JScrollPane sp = Theme.table(cartTable);
        cartTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JButton btnRemove = Theme.outlineButton("Remove selected"), btnClear = Theme.outlineButton("Clear cart");
        btnRemove.addActionListener(e -> removeSelected());
        btnClear.addActionListener(e -> { cart.clear(); refreshCart(); });
        JPanel cartButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        cartButtons.setOpaque(false);
        cartButtons.add(btnRemove); cartButtons.add(btnClear);

        JPanel cartBox = new JPanel(new BorderLayout(0, 8));
        cartBox.setOpaque(false);
        JLabel cl = new JLabel("CART");
        cl.setFont(Theme.BOLD); cl.setForeground(Theme.PRIMARY_DARK);
        cartBox.add(cl, BorderLayout.NORTH);
        cartBox.add(sp, BorderLayout.CENTER);
        cartBox.add(cartButtons, BorderLayout.SOUTH);

        for (JLabel l : new JLabel[]{lblSub, lblDisc}) l.setFont(Theme.BOLD);
        lblTotal.setFont(Theme.BIG.deriveFont(22f));
        lblTotal.setForeground(Theme.PRIMARY_DARK);
        txtDiscount.addActionListener(e -> refreshCart());
        txtDiscount.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { refreshTotals(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { refreshTotals(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { refreshTotals(); }
        });

        JButton btnComplete = Theme.primaryButton("Complete Sale"), btnCancel = Theme.outlineButton("Cancel");
        btnComplete.addActionListener(e -> complete());
        btnCancel.addActionListener(e -> Nav.toDashboard(this));

        JPanel sum = Theme.vbox();
        Theme.addRow(sum, Theme.labeled("Discount (%) - optional, max 50", txtDiscount), 0);
        Theme.addRow(sum, summaryRow("Subtotal", lblSub), 16);
        Theme.addRow(sum, summaryRow("Discount", lblDisc), 6);
        Theme.addRow(sum, summaryRow("TOTAL", lblTotal), 12);
        Theme.addRow(sum, btnComplete, 20);
        Theme.addRow(sum, btnCancel, 8);
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout());
        card.add(sum, BorderLayout.NORTH);
        card.setPreferredSize(new Dimension(280, 100));

        JPanel center = new JPanel(new BorderLayout(16, 0));
        center.setOpaque(false);
        center.add(cartBox, BorderLayout.CENTER);
        center.add(card, BorderLayout.EAST);

        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setOpaque(false);
        body.add(pick, BorderLayout.NORTH);
        body.add(center, BorderLayout.CENTER);
        content.add(body, BorderLayout.CENTER);

        setLayout(new BorderLayout());
        add(Theme.appShell(this, "NEW SALE", "New Sale", content), BorderLayout.CENTER);
        refreshCart();
    }

    private JPanel summaryRow(String name, JLabel value) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        JLabel n = new JLabel(name);
        n.setFont(Theme.BASE);
        p.add(n, BorderLayout.WEST);
        p.add(value, BorderLayout.EAST);
        return p;
    }

    private void reloadMedicines() {
        available = new ArrayList<>();
        cmbMedicine.removeAllItems();
        for (DataStore.Medicine m : DataStore.I.medicines())
            if (!DataStore.isExpired(m) && m.qty() > 0) {
                available.add(m);
                cmbMedicine.addItem(m.name() + "  (stock " + m.qty() + ", " + String.format("%.2f", m.price()) + " JD)");
            }
    }

    private int inCart(String medicine) {
        return cart.stream().filter(i -> i.medicine().equals(medicine)).mapToInt(DataStore.SaleItem::qty).sum();
    }

    private void addToCart() {
        if (available.isEmpty() || cmbMedicine.getSelectedIndex() < 0) { Theme.error(this, "There is no medicine in stock to sell."); return; }
        DataStore.Medicine m = available.get(cmbMedicine.getSelectedIndex());
        int qty = (Integer) spnQty.getValue();
        FormCheck fc = new FormCheck(spnQty, cmbMedicine);
        if (qty + inCart(m.name()) > m.qty())
            fc.test(spnQty, "Not enough stock for " + m.name() + ". Available: " + m.qty() + ", already in cart: " + inCart(m.name()) + ".");
        if (!fc.report(this)) return;
        int idx = -1;
        for (int i = 0; i < cart.size(); i++) if (cart.get(i).medicine().equals(m.name())) idx = i;
        if (idx >= 0) cart.set(idx, new DataStore.SaleItem(m.name(), cart.get(idx).qty() + qty, m.price()));
        else cart.add(new DataStore.SaleItem(m.name(), qty, m.price()));
        spnQty.setValue(1);
        refreshCart();
    }

    private void removeSelected() {
        int r = cartTable.getSelectedRow();
        if (r < 0) { Theme.error(this, "Select an item in the cart first."); return; }
        cart.remove(r);
        refreshCart();
    }

    void refreshCart() {
        cartModel.setRowCount(0);
        for (DataStore.SaleItem i : cart)
            cartModel.addRow(new Object[]{i.medicine(), i.qty(), String.format("%.2f", i.unitPrice()), String.format("%.2f", i.total())});
        refreshTotals();
    }

    private double discountValue() {
        String s = txtDiscount.getText().trim();
        if (Validator.discount(s) != null || s.isEmpty()) return 0;
        return Double.parseDouble(s);
    }

    private void refreshTotals() {
        double sub = 0;
        for (DataStore.SaleItem i : cart) sub += i.total();
        double disc = DataStore.round2(sub * discountValue() / 100.0);
        lblSub.setText(String.format("%.2f JD", sub));
        lblDisc.setText(String.format("- %.2f JD", disc));
        lblTotal.setText(String.format("%.2f JD", sub - disc));
    }

    private void complete() {
        FormCheck fc = new FormCheck(txtDiscount).test(txtDiscount, Validator.discount(txtDiscount.getText()));
        if (cart.isEmpty()) { Theme.error(this, "The cart is empty. Add at least one medicine."); return; }
        if (!fc.report(this)) return;
        String patient = cmbPatient.getSelectedIndex() <= 0 ? "" : ((String) cmbPatient.getSelectedItem()).split(" - ")[0];
        DataStore.Sale s;
        try {
            s = DataStore.I.completeSale(new ArrayList<>(cart), patient, DataStore.I.currentUser.username(), discountValue());
        } catch (IllegalArgumentException ex) {
            Theme.error(this, ex.getMessage());
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("PHARMACY MANAGEMENT SYSTEM\n").append("Invoice: ").append(s.invoice()).append("\nDate:    ").append(s.time().toString().replace('T', ' '))
                .append("\nCashier: ").append(s.cashier()).append("\nCustomer: ").append(s.patient().isEmpty() ? "Walk-in" : s.patient())
                .append("\n------------------------------------------\n");
        for (DataStore.SaleItem i : s.items())
            sb.append(String.format("%-22s %3d x %6.2f = %7.2f%n", i.medicine(), i.qty(), i.unitPrice(), i.total()));
        sb.append("------------------------------------------\n").append(String.format("Discount: %.1f%%%nTOTAL: %.2f JD%n", s.discountPct(), s.total()));
        JTextArea area = new JTextArea(sb.toString());
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JOptionPane.showMessageDialog(this, area, "Sale completed", JOptionPane.INFORMATION_MESSAGE);
        cart.clear();
        txtDiscount.setText("");
        reloadMedicines();
        refreshCart();
    }
}
