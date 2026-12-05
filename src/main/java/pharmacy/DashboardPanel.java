package pharmacy;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Screen 4 - Dashboard. */
public class DashboardPanel extends JPanel {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    final JTextField txtSearch = new Theme.HintField("Search medicine...");
    private final JLabel lblSales = bigValue(), lblMeds = bigValue(), lblLow = bigValue(), lblPatients = bigValue();
    private final DefaultTableModel salesModel = Theme.model("Invoice", "Date", "Amount (JD)");
    private final DefaultTableModel lowModel = Theme.model("Medicine", "Quantity", "Expiry");

    public DashboardPanel() {

        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setOpaque(false);

        // top: title + search
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JPanel titles = Theme.vbox();
        titles.add(Theme.title("DASHBOARD"));
        String who = DataStore.I.currentUser == null ? "" : ", " + DataStore.I.currentUser.fullName();
        JLabel welcome = new JLabel("Welcome" + who + "");
        welcome.setForeground(Theme.MUTED);
        titles.add(welcome);
        top.add(titles, BorderLayout.WEST);

        JPanel search = new JPanel(new BorderLayout(8, 0));
        search.setOpaque(false);
        txtSearch.setPreferredSize(new Dimension(230, 34));
        JButton btnSearch = Theme.primaryButton("Search");
        btnSearch.addActionListener(e -> searchMedicine());
        txtSearch.addActionListener(e -> searchMedicine());
        search.add(txtSearch, BorderLayout.CENTER);
        search.add(btnSearch, BorderLayout.EAST);
        JPanel searchWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 4));
        searchWrap.setOpaque(false);
        searchWrap.add(search);
        top.add(searchWrap, BorderLayout.EAST);

        // stat cards
        JPanel cards = new JPanel(new GridLayout(1, 4, 14, 0));
        cards.setOpaque(false);
        cards.add(statCard("Today Sales (JD)", lblSales, Theme.PRIMARY));
        cards.add(statCard("Medicines", lblMeds, Theme.ACCENT));
        cards.add(statCard("Low Stock", lblLow, Theme.DANGER));
        cards.add(statCard("Patients", lblPatients, new Color(0x8E5BB5)));

        JPanel north = new JPanel(new BorderLayout(0, 16));
        north.setOpaque(false);
        north.add(top, BorderLayout.NORTH);
        north.add(cards, BorderLayout.CENTER);
        content.add(north, BorderLayout.NORTH);

        // tables
        JPanel tables = new JPanel(new GridLayout(1, 2, 16, 0));
        tables.setOpaque(false);
        tables.add(tableCard("RECENT SALES", new JTable(salesModel)));
        tables.add(tableCard("LOW STOCK", new JTable(lowModel)));
        content.add(tables, BorderLayout.CENTER);

        // quick actions
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actions.setOpaque(false);
        JLabel qa = new JLabel("Quick actions");
        qa.setFont(Theme.BOLD);
        qa.setBorder(new EmptyBorder(0, 0, 0, 8));
        JButton btnSale = Theme.primaryButton("New Sale");
        JButton btnPatient = Theme.outlineButton("Add Patient");
        JButton btnReports = Theme.outlineButton("View Reports");
        btnSale.addActionListener(e -> newSale());
        btnPatient.addActionListener(e -> Nav.go(this, new AddPatientFrame()));
        btnReports.addActionListener(e -> showReports());
        actions.add(qa); actions.add(btnSale); actions.add(btnPatient); actions.add(btnReports);
        content.add(actions, BorderLayout.SOUTH);

        setLayout(new BorderLayout());
        add(Theme.appShell(this, "DASHBOARD", "Dashboard", content), BorderLayout.CENTER);
        refresh();
    }

    private static JLabel bigValue() {
        JLabel l = new JLabel("0");
        l.setFont(Theme.BIG);
        l.setForeground(Theme.TEXT);
        return l;
    }

    private JPanel statCard(String title, JLabel value, Color accent) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setBackground(Color.WHITE);
        p.setBorder(new CompoundBorder(new MatteBorder(0, 5, 0, 0, accent),
                new CompoundBorder(new LineBorder(Theme.BORDER), new EmptyBorder(12, 14, 12, 14))));
        JLabel t = new JLabel(title);
        t.setFont(Theme.SMALL_BOLD);
        t.setForeground(Theme.MUTED);
        p.add(t, BorderLayout.NORTH);
        p.add(value, BorderLayout.CENTER);
        return p;
    }

    private JPanel tableCard(String title, JTable table) {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setOpaque(false);
        JLabel l = new JLabel(title);
        l.setFont(Theme.BOLD);
        l.setForeground(Theme.PRIMARY_DARK);
        p.add(l, BorderLayout.NORTH);
        p.add(Theme.table(table), BorderLayout.CENTER);
        return p;
    }

    /** Re-read the data store and update the numbers and tables. */
    void refresh() {
        DataStore d = DataStore.I;
        lblSales.setText(String.format("%.2f", d.todaySales()));
        lblMeds.setText(String.valueOf(d.medicines.size()));
        lblLow.setText(String.valueOf(d.lowStock().size()));
        lblPatients.setText(String.valueOf(d.patients.size()));
        salesModel.setRowCount(0);
        for (DataStore.Sale s : d.recentSales(8))
            salesModel.addRow(new Object[]{s.invoice(), s.date().format(FMT), String.format("%.2f", s.amount())});
        lowModel.setRowCount(0);
        for (DataStore.Medicine m : d.lowStock())
            lowModel.addRow(new Object[]{m.name, m.qty, m.expiry.format(FMT)});
    }

    private void searchMedicine() {
        String q = txtSearch.getText().trim().toLowerCase();
        if (q.isEmpty()) { Theme.error(this, "Type a medicine name to search."); return; }
        StringBuilder sb = new StringBuilder();
        for (DataStore.Medicine m : DataStore.I.medicines)
            if (m.name.toLowerCase().contains(q))
                sb.append(String.format("%-22s  Qty: %-4d  Price: %.2f JD  Exp: %s%n", m.name, m.qty, m.price, m.expiry.format(FMT)));
        if (sb.length() == 0) Theme.info(this, "Medicine search", "No medicine matches \"" + txtSearch.getText().trim() + "\".");
        else {
            JTextArea area = new JTextArea(sb.toString());
            area.setEditable(false);
            area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
            JOptionPane.showMessageDialog(this, area, "Medicine search", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void newSale() {
        List<DataStore.Medicine> meds = DataStore.I.medicines;
        JComboBox<String> cmb = Theme.combo(meds.stream()
                .map(m -> m.name + "  (stock " + m.qty + ")").toArray(String[]::new));
        JSpinner qty = new JSpinner(new SpinnerNumberModel(1, 1, 500, 1));
        JLabel total = new JLabel();
        Runnable upd = () -> total.setText(String.format("Total: %.2f JD",
                meds.get(cmb.getSelectedIndex()).price * (Integer) qty.getValue()));
        cmb.addActionListener(e -> upd.run());
        qty.addChangeListener(e -> upd.run());
        upd.run();
        JPanel p = Theme.vbox();
        Theme.addRow(p, Theme.labeled("Medicine", cmb), 0);
        Theme.addRow(p, Theme.labeled("Quantity", qty), 10);
        total.setFont(Theme.BOLD);
        Theme.addRow(p, total, 12);
        p.setPreferredSize(new Dimension(320, 150));
        if (JOptionPane.showConfirmDialog(this, p, "New Sale", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        DataStore.Medicine m = meds.get(cmb.getSelectedIndex());
        int q = (Integer) qty.getValue();
        if (q > m.qty) { Theme.error(this, "Not enough stock. Available: " + m.qty); return; }
        DataStore.Sale s = DataStore.I.addSale(m, q);
        refresh();
        Theme.info(this, "Sale recorded", "Invoice " + s.invoice() + "\nAmount: " + String.format("%.2f JD", s.amount()));
    }

    private void showReports() {
        DataStore d = DataStore.I;
        double all = d.sales.stream().mapToDouble(DataStore.Sale::amount).sum();
        Theme.info(this, "Reports summary",
                "Invoices: " + d.sales.size() + "\nTotal sales: " + String.format("%.2f JD", all)
                        + "\nPatients: " + d.patients.size() + "\nLow stock items: " + d.lowStock().size());
    }
}
