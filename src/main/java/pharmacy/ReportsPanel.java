package pharmacy;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/** Reports: sales between two dates and an inventory report. Each report can be exported to a CSV file. */
public class ReportsPanel extends JPanel {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    final JTextField txtFrom = new Theme.HintField("YYYY-MM-DD");
    final JTextField txtTo = new Theme.HintField("YYYY-MM-DD");
    private final DefaultTableModel salesModel = Theme.model("Invoice", "Date", "Customer", "Cashier", "Items", "Discount %", "Total (JD)");
    private final DefaultTableModel stockModel = Theme.model("Medicine", "Qty", "Price (JD)", "Expiry", "Status");
    private final JLabel lblSummary = new JLabel(" ");
    final JTabbedPane tabs = new JTabbedPane();

    public ReportsPanel() {
        Theme.limit(txtFrom, 10, false);
        Theme.limit(txtTo, 10, false);
        txtFrom.setText(LocalDate.now().minusDays(30).toString());
        txtTo.setText(LocalDate.now().toString());
        txtFrom.setPreferredSize(new Dimension(130, 34));
        txtTo.setPreferredSize(new Dimension(130, 34));

        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setOpaque(false);
        content.add(Theme.title("REPORTS"), BorderLayout.NORTH);

        JButton btnGen = Theme.primaryButton("Generate"), btnExport = Theme.outlineButton("Export CSV");
        btnGen.addActionListener(e -> generate());
        btnExport.addActionListener(e -> export());
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        bar.setOpaque(false);
        bar.add(new JLabel("From")); bar.add(txtFrom); bar.add(new JLabel("To")); bar.add(txtTo); bar.add(btnGen); bar.add(btnExport);

        JTable salesTable = new JTable(salesModel);
        salesTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        salesTable.getColumnModel().getColumn(4).setPreferredWidth(50);
        JPanel salesTab = new JPanel(new BorderLayout(0, 8));
        salesTab.setOpaque(false);
        lblSummary.setFont(Theme.BOLD);
        lblSummary.setForeground(Theme.PRIMARY_DARK);
        salesTab.add(Theme.table(salesTable), BorderLayout.CENTER);
        salesTab.add(lblSummary, BorderLayout.SOUTH);
        tabs.setFont(Theme.BOLD);
        tabs.addTab("Sales report", salesTab);
        tabs.addTab("Inventory report", Theme.table(new JTable(stockModel)));

        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setOpaque(false);
        center.add(bar, BorderLayout.NORTH);
        center.add(tabs, BorderLayout.CENTER);
        content.add(center, BorderLayout.CENTER);

        setLayout(new BorderLayout());
        add(Theme.appShell(this, "REPORTS", "Reports", content), BorderLayout.CENTER);
        generate(false);
    }

    FormCheck check() {
        FormCheck fc = new FormCheck(txtFrom, txtTo);
        String e1 = Validator.date(txtFrom.getText(), "From date"), e2 = Validator.date(txtTo.getText(), "To date");
        fc.test(txtFrom, e1).test(txtTo, e2);
        if (e1 == null && e2 == null && Validator.parseDate(txtFrom.getText()).isAfter(Validator.parseDate(txtTo.getText())))
            fc.test(txtFrom, "The From date must not be after the To date.");
        return fc;
    }

    private void generate() { generate(true); }

    void generate(boolean report) {
        FormCheck fc = check();
        if (!fc.ok()) { if (report) fc.report(this); return; }
        LocalDate from = Validator.parseDate(txtFrom.getText()), to = Validator.parseDate(txtTo.getText());
        salesModel.setRowCount(0);
        double total = 0;
        var list = DataStore.I.salesBetween(from, to);
        for (DataStore.Sale s : list) {
            int items = s.items().stream().mapToInt(DataStore.SaleItem::qty).sum();
            salesModel.addRow(new Object[]{s.invoice(), s.time().format(FMT), s.patient().isEmpty() ? "Walk-in" : s.patient(), s.cashier(),
                    items, String.format("%.1f", s.discountPct()), String.format("%.2f", s.total())});
            total += s.total();
        }
        lblSummary.setText("Invoices: " + list.size() + "     Total sales: " + String.format("%.2f JD", total)
                + (list.isEmpty() ? "     (no sales in this period)" : ""));
        stockModel.setRowCount(0);
        for (DataStore.Medicine m : DataStore.I.medicines()) {
            String st = DataStore.status(m);
            if (!st.equals("OK"))
                stockModel.addRow(new Object[]{m.name(), m.qty(), String.format("%.3f", m.price()), m.expiry(), st});
        }
    }

    private void export() {
        generate(true);
        if (!check().ok()) return;
        boolean sales = tabs.getSelectedIndex() == 0;
        DefaultTableModel m = sales ? salesModel : stockModel;
        if (m.getRowCount() == 0) { Theme.error(this, "There is nothing to export."); return; }
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File(sales ? "sales-report.csv" : "inventory-report.csv"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File f = fc.getSelectedFile();
        if (!f.getName().toLowerCase().endsWith(".csv")) f = new File(f.getParentFile(), f.getName() + ".csv");
        StringBuilder sb = new StringBuilder();
        for (int c = 0; c < m.getColumnCount(); c++) sb.append(c > 0 ? "," : "").append(csv(m.getColumnName(c)));
        sb.append("\r\n");
        for (int r = 0; r < m.getRowCount(); r++) {
            for (int c = 0; c < m.getColumnCount(); c++) sb.append(c > 0 ? "," : "").append(csv(String.valueOf(m.getValueAt(r, c))));
            sb.append("\r\n");
        }
        try {
            Files.writeString(f.toPath(), sb.toString(), StandardCharsets.UTF_8);
            Theme.info(this, "Export completed", "Report saved to:\n" + f.getAbsolutePath());
        } catch (IOException ex) {
            Theme.error(this, "Could not save the file: " + ex.getMessage());
        }
    }

    private static String csv(String s) {
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }
}
