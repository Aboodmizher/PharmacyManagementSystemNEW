package pharmacy;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Screen 4 - Dashboard. All numbers come from the saved data. */
public class DashboardPanel extends JPanel {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    final JTextField txtSearch = new Theme.HintField("Search medicine...");
    private final JLabel lblSales = bigValue(), lblMeds = bigValue(), lblLow = bigValue(), lblPatients = bigValue();
    private final DefaultTableModel salesModel = Theme.model("Invoice", "Date", "Amount (JD)");
    private final DefaultTableModel lowModel = Theme.model("Medicine", "Quantity", "Expiry");

    public DashboardPanel() {
        Theme.limit(txtSearch, 50, false);
        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setOpaque(false);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JPanel titles = Theme.vbox();
        titles.add(Theme.title("DASHBOARD"));
        DataStore.User u = DataStore.I.currentUser;
        JLabel welcome = new JLabel("Welcome" + (u == null ? "" : ", " + u.fullName()));
        welcome.setForeground(Color.GRAY);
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

        JPanel tables = new JPanel(new GridLayout(1, 2, 16, 0));
        tables.setOpaque(false);
        tables.add(tableCard("RECENT SALES", new JTable(salesModel)));
        tables.add(tableCard("LOW STOCK", new JTable(lowModel)));
        content.add(tables, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actions.setOpaque(false);
        JLabel qa = new JLabel("Quick actions");
        qa.setFont(Theme.BOLD);
        qa.setBorder(new EmptyBorder(0, 0, 0, 8));
        JButton btnSale = Theme.primaryButton("New Sale");
        JButton btnPatient = Theme.outlineButton("Add Patient");
        JButton btnReports = Theme.outlineButton("View Reports");
        btnSale.addActionListener(e -> Nav.toSale(this));
        btnPatient.addActionListener(e -> Nav.toAddPatient(this));
        btnReports.addActionListener(e -> Nav.toReports(this));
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
        t.setForeground(Color.GRAY);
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

    void refresh() {
        DataStore d = DataStore.I;
        lblSales.setText(String.format("%.2f", d.todaySales()));
        lblMeds.setText(String.valueOf(d.medicines().size()));
        lblLow.setText(String.valueOf(d.lowStock().size()));
        lblPatients.setText(String.valueOf(d.patients().size()));
        salesModel.setRowCount(0);
        for (DataStore.Sale s : d.recentSales(8))
            salesModel.addRow(new Object[]{s.invoice(), s.time().format(FMT), String.format("%.2f", s.total())});
        lowModel.setRowCount(0);
        for (DataStore.Medicine m : d.lowStock())
            lowModel.addRow(new Object[]{m.name(), m.qty(), m.expiry()});
    }

    private void searchMedicine() {
        String q = txtSearch.getText().trim().toLowerCase();
        if (q.isEmpty()) { Theme.error(this, "Type a medicine name to search."); return; }
        DefaultTableModel model = Theme.model("Medicine", "Quantity", "Price (JD)", "Expiry", "Status");
        for (DataStore.Medicine m : DataStore.I.medicines())
            if (m.name().toLowerCase().contains(q))
                model.addRow(new Object[]{m.name(), m.qty(), String.format("%.2f", m.price()), m.expiry(), DataStore.status(m)});
        if (model.getRowCount() == 0) {
            Theme.info(this, "Medicine search", "No medicine matches \"" + txtSearch.getText().trim() + "\".");
            return;
        }
        JScrollPane sp = Theme.table(new JTable(model));
        sp.setPreferredSize(new Dimension(560, 40 + model.getRowCount() * 28));
        JOptionPane.showMessageDialog(this, sp, "Medicine search", JOptionPane.PLAIN_MESSAGE);
    }
}
