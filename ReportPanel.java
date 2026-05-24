package Dannise;

import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.sql.*;
import java.text.*;
import java.util.*;
import java.util.Date;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

public class ReportPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    // ── Light Palette ─────────────────────────────────────────────
    private static final Color BROWN_DARK   = new Color(62,  28,   5);
    private static final Color BROWN_MID    = new Color(123, 58,  16);
    private static final Color BROWN_ACCENT = new Color(197, 98,  42);
    private static final Color CREAM_LIGHT  = new Color(252, 245, 235);
    private static final Color CREAM_MID    = new Color(230, 215, 195);
    private static final Color GOLD         = new Color(255, 200, 140);
    private static final Color WHITE        = Color.WHITE;
    private static final Color RED_BTN      = new Color(180, 60,  60);
    private static final Color GREEN_OK     = new Color(50,  140, 80);

    // ── Dark Palette ──────────────────────────────────────────────
    private static final Color DARK_BG       = new Color(18,  18,  18);
    private static final Color DARK_SURFACE  = new Color(30,  30,  30);
    private static final Color DARK_SURFACE2 = new Color(42,  42,  42);
    private static final Color DARK_BORDER   = new Color(60,  60,  60);
    private static final Color DARK_TEXT     = new Color(220, 220, 220);
    private static final Color DARK_SUBTEXT  = new Color(160, 160, 160);
    private static final Color DARK_ACCENT   = new Color(210, 110, 50);
    private static final Color DARK_GOLD     = new Color(255, 190, 100);

    // ── Report type labels ────────────────────────────────────────
    private static final String RPT_DAILY   = "Daily Sales";
    private static final String RPT_MONTHLY = "Monthly Sales";
    private static final String RPT_PRODUCT = "Product Sales";

    // ── UI components ─────────────────────────────────────────────
    private JComboBox<String>  cmbReportType;
    private JSpinner           spnStartDate, spnEndDate;
    private JTable             reportTable;
    private DefaultTableModel  tableModel;
    private JLabel             lblStatus, lblTotal;
    private JButton            btnGenerate, btnExportCSV, btnExportPDF, btnExportDOC, btnPrint;

    // ── Theme-aware sub-components (for live re-theming) ──────────
    private JPanel  filterCard, tableCard, headerBar, tableHead;
    private JLabel  panelTitle, panelSub, tableHeadLabel;

    // ── Parent frame (for dialogs) ────────────────────────────────
    private final Frame parentFrame;
    private Dashboard   dashboard;   // nullable — only set when parent is Dashboard

    // ── Cache for export ──────────────────────────────────────────
    private String   lastReportTitle = "";
    private String[] lastColumns     = {};

    // ═════════════════════════════════════════════════════════════
    //  CONSTRUCTOR
    // ═════════════════════════════════════════════════════════════

    public ReportPanel(Frame parentFrame) {
        this.parentFrame = parentFrame;
        if (parentFrame instanceof Dashboard) this.dashboard = (Dashboard) parentFrame;
        setLayout(new BorderLayout(0, 0));
        setBackground(CREAM_LIGHT);
        add(buildHeader(), BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);
    }

    // ═════════════════════════════════════════════════════════════
    //  THEME APPLICATION  (called by Dashboard on toggle)
    // ═════════════════════════════════════════════════════════════

    public void applyTheme(Dashboard db) {
        boolean dark = db.isDark();

        Color bg      = db.bg();
        Color surface = db.surface();
        Color text    = db.text();
        Color subtext = db.subtext();
        Color accent  = db.accent();
        Color gold    = db.gold();
        Color border  = db.border();
        Color sidebar = db.sidebarBg();

        // Root panel
        setBackground(bg);

        // Header bar (top white/dark strip)
        if (headerBar != null) {
            headerBar.setBackground(surface);
            headerBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, border),
                new EmptyBorder(14, 24, 14, 24)));
        }
        if (panelTitle != null) panelTitle.setForeground(text);
        if (panelSub   != null) panelSub.setForeground(subtext);

        // Filter card
        if (filterCard != null) {
            filterCard.setBackground(surface);
            for (Component c : filterCard.getComponents()) {
                if (c instanceof JLabel)  ((JLabel)  c).setForeground(subtext);
                if (c instanceof JButton) styleThemeButton((JButton) c, dark, accent, surface, text);
                if (c instanceof JComboBox) {
                    c.setBackground(dark ? DARK_SURFACE2 : WHITE);
                    c.setForeground(text);
                }
            }
        }

        // Table card outer
        if (tableCard != null) tableCard.setBackground(surface);

        // Dark header bar of the table card
        if (tableHead != null) {
            tableHead.setBackground(dark ? new Color(25, 25, 25) : BROWN_DARK);
            if (tableHeadLabel != null) tableHeadLabel.setForeground(gold);
        }

        // Status bar
        if (lblStatus != null) {
            // only update if it's showing the neutral hint text (not an error/success)
            if (lblStatus.getForeground().equals(new Color(160, 120, 80))
                    || lblStatus.getForeground().equals(subtext)) {
                lblStatus.setForeground(subtext);
            }
            lblStatus.setBackground(surface);
        }

        // lblTotal
        if (lblTotal != null) lblTotal.setForeground(gold);

        // Table
        if (reportTable != null) {
            reportTable.setBackground(surface);
            reportTable.setForeground(text);
            reportTable.setGridColor(border);
            reportTable.setSelectionBackground(dark ? new Color(80, 50, 20) : new Color(255, 228, 200));
            reportTable.setSelectionForeground(text);
            JTableHeader th = reportTable.getTableHeader();
            th.setBackground(dark ? DARK_SURFACE2 : CREAM_MID);
            th.setForeground(text);
        }

        // Spinners
        styleSpinner(spnStartDate, dark, text);
        styleSpinner(spnEndDate,   dark, text);

        revalidate();
        repaint();
    }

    private void styleThemeButton(JButton b, boolean dark, Color accent, Color surface, Color text) {
        // Export buttons keep their domain colors; only toggle-adjacent neutral buttons update
        Color bg = b.getBackground();
        // Neutral/accent buttons: generate, print
        if (bg.equals(BROWN_ACCENT) || bg.equals(DARK_ACCENT)) {
            b.setBackground(accent); b.setForeground(WHITE);
        } else if (bg.equals(BROWN_MID) || bg.equals(new Color(123, 58, 16))) {
            b.setBackground(dark ? DARK_SURFACE2 : BROWN_MID); b.setForeground(dark ? DARK_TEXT : WHITE);
        }
    }

    private void styleSpinner(JSpinner sp, boolean dark, Color text) {
        if (sp == null) return;
        sp.setBackground(dark ? DARK_SURFACE2 : WHITE);
        sp.setForeground(text);
        JComponent editor = sp.getEditor();
        if (editor instanceof JSpinner.DefaultEditor) {
            JTextField tf = ((JSpinner.DefaultEditor) editor).getTextField();
            tf.setBackground(dark ? DARK_SURFACE2 : WHITE);
            tf.setForeground(text);
        }
    }

    // ── Convenience theme accessors (falls back to light if no dashboard) ──
    private Color bg()      { return dashboard != null ? dashboard.bg()      : CREAM_LIGHT; }
    private Color surface() { return dashboard != null ? dashboard.surface() : WHITE;       }
    private Color text()    { return dashboard != null ? dashboard.text()    : BROWN_DARK;  }
    private Color subtext() { return dashboard != null ? dashboard.subtext() : BROWN_MID;   }
    private Color accent()  { return dashboard != null ? dashboard.accent()  : BROWN_ACCENT;}
    private Color gold()    { return dashboard != null ? dashboard.gold()    : GOLD;        }
    private Color border()  { return dashboard != null ? dashboard.border()  : CREAM_MID;   }

    // ═════════════════════════════════════════════════════════════
    //  HEADER
    // ═════════════════════════════════════════════════════════════

    private JPanel buildHeader() {
        headerBar = new JPanel(new BorderLayout());
        headerBar.setBackground(WHITE);
        headerBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, CREAM_MID),
            new EmptyBorder(14, 24, 14, 24)));

        panelTitle = new JLabel("\uD83D\uDCCA  Reports");
        panelTitle.setFont(new Font("Serif", Font.BOLD, 22));
        panelTitle.setForeground(BROWN_DARK);
        headerBar.add(panelTitle, BorderLayout.WEST);

        panelSub = new JLabel("Generate, export, and print sales reports.");
        panelSub.setFont(new Font("Tahoma", Font.PLAIN, 11));
        panelSub.setForeground(BROWN_MID);
        headerBar.add(panelSub, BorderLayout.EAST);
        return headerBar;
    }

    // ═════════════════════════════════════════════════════════════
    //  CENTER
    // ═════════════════════════════════════════════════════════════

    private JPanel buildCenter() {
        JPanel center = new JPanel(new BorderLayout(0, 16));
        center.setBackground(CREAM_LIGHT);
        center.setBorder(new EmptyBorder(20, 24, 20, 24));
        center.add(buildFilterCard(), BorderLayout.NORTH);
        center.add(buildTableCard(),  BorderLayout.CENTER);
        return center;
    }

    // ═════════════════════════════════════════════════════════════
    //  FILTER CARD
    // ═════════════════════════════════════════════════════════════

    private JPanel buildFilterCard() {
        filterCard = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 12));
        filterCard.setBackground(WHITE);
        filterCard.setBorder(new RoundedBorder(14));

        filterCard.add(filterLabel("REPORT TYPE"));
        cmbReportType = new JComboBox<>(new String[]{ RPT_DAILY, RPT_MONTHLY, RPT_PRODUCT });
        cmbReportType.setFont(new Font("Tahoma", Font.PLAIN, 12));
        cmbReportType.setPreferredSize(new Dimension(150, 30));
        cmbReportType.setBackground(WHITE);
        filterCard.add(cmbReportType);

        filterCard.add(Box.createHorizontalStrut(8));
        filterCard.add(filterLabel("FROM"));
        spnStartDate = makeDateSpinner(firstDayOfMonth());
        filterCard.add(spnStartDate);

        filterCard.add(filterLabel("TO"));
        spnEndDate = makeDateSpinner(new Date());
        filterCard.add(spnEndDate);

        filterCard.add(Box.createHorizontalStrut(8));

        btnGenerate = actionBtn("\u2699 Generate", BROWN_ACCENT, WHITE);
        btnGenerate.setPreferredSize(new Dimension(116, 34));
        btnGenerate.addActionListener(e -> generateReport());
        filterCard.add(btnGenerate);

        filterCard.add(Box.createHorizontalStrut(16));
        filterCard.add(filterLabel("EXPORT"));

        btnExportCSV = actionBtn("CSV", new Color(34, 120, 60),  WHITE);
        btnExportPDF = actionBtn("PDF", new Color(190, 30, 30),  WHITE);
        btnExportDOC = actionBtn("DOC", new Color(20,  60, 160), WHITE);
        for (JButton b : new JButton[]{ btnExportCSV, btnExportPDF, btnExportDOC }) {
            b.setPreferredSize(new Dimension(60, 30));
            filterCard.add(b);
        }
        btnExportCSV.addActionListener(e -> guardedExport("CSV"));
        btnExportPDF.addActionListener(e -> guardedExport("PDF"));
        btnExportDOC.addActionListener(e -> guardedExport("DOC"));

        filterCard.add(Box.createHorizontalStrut(4));

        btnPrint = actionBtn("\uD83D\uDDB6 Print", BROWN_MID, WHITE);
        btnPrint.setPreferredSize(new Dimension(90, 30));
        btnPrint.addActionListener(e -> printReport());
        filterCard.add(btnPrint);

        setExportButtonsEnabled(false);
        return filterCard;
    }

    // ═════════════════════════════════════════════════════════════
    //  TABLE CARD
    // ═════════════════════════════════════════════════════════════

    private JPanel buildTableCard() {
        tableCard = new JPanel(new BorderLayout(0, 0));
        tableCard.setBackground(WHITE);
        tableCard.setBorder(new RoundedBorder(14));

        tableHead = new JPanel(new BorderLayout());
        tableHead.setBackground(BROWN_DARK);
        tableHead.setBorder(new EmptyBorder(10, 16, 10, 16));

        tableHeadLabel = new JLabel("Report Results");
        tableHeadLabel.setFont(new Font("Serif", Font.BOLD, 15));
        tableHeadLabel.setForeground(GOLD);
        tableHead.add(tableHeadLabel, BorderLayout.WEST);

        lblTotal = new JLabel("");
        lblTotal.setFont(new Font("Tahoma", Font.BOLD, 12));
        lblTotal.setForeground(GOLD);
        tableHead.add(lblTotal, BorderLayout.EAST);
        tableCard.add(tableHead, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{ "No report generated yet." }, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        reportTable = new JTable(tableModel);
        styleTable(reportTable);

        JScrollPane scroll = new JScrollPane(reportTable);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(WHITE);
        tableCard.add(scroll, BorderLayout.CENTER);

        lblStatus = new JLabel("  Select a report type and date range, then click Generate.");
        lblStatus.setFont(new Font("Tahoma", Font.ITALIC, 10));
        lblStatus.setForeground(new Color(160, 120, 80));
        lblStatus.setBorder(new EmptyBorder(6, 8, 6, 8));
        tableCard.add(lblStatus, BorderLayout.SOUTH);

        return tableCard;
    }

    // ═════════════════════════════════════════════════════════════
    //  GENERATE REPORT
    // ═════════════════════════════════════════════════════════════

    private void generateReport() {
        String type  = (String) cmbReportType.getSelectedItem();
        Date   start = (Date) spnStartDate.getValue();
        Date   end   = (Date) spnEndDate.getValue();

        if (start.after(end)) { showStatus("\u26A0  Start date cannot be after end date.", RED_BTN); return; }

        tableModel.setRowCount(0);
        lblTotal.setText("");
        setExportButtonsEnabled(false);
        showStatus("Generating report\u2026", BROWN_MID);

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String startStr = sdf.format(start), endStr = sdf.format(end);

        if      (RPT_DAILY.equals(type))   generateDaily(startStr, endStr);
        else if (RPT_MONTHLY.equals(type)) generateMonthly(startStr, endStr);
        else                               generateProduct(startStr, endStr);
    }

    private void generateDaily(String start, String end) {
        String[] cols = { "Date", "Orders", "Total Sales (\u20B1)" };
        setColumns(cols); lastColumns = cols;
        lastReportTitle = RPT_DAILY + "  (" + start + "  to  " + end + ")";

        String sql = "SELECT DATE(order_date) AS day, COUNT(*) AS orders, SUM(total) AS total " +
                     "FROM orders WHERE DATE(order_date) BETWEEN ? AND ? GROUP BY day ORDER BY day ASC";
        double grandTotal = 0; int totalOrders = 0;

        try (Connection con = DBUtil.connect()) {
            if (con == null) { showStatus("DB connection failed.", RED_BTN); return; }
            try (PreparedStatement pst = con.prepareStatement(sql)) {
                pst.setString(1, start); pst.setString(2, end);
                ResultSet rs = pst.executeQuery(); boolean found = false;
                while (rs.next()) {
                    found = true;
                    double total = rs.getDouble("total"); int orders = rs.getInt("orders");
                    grandTotal += total; totalOrders += orders;
                    tableModel.addRow(new Object[]{ rs.getString("day"), orders, String.format("%.2f", total) });
                }
                if (!found) { showStatus("No orders found for the selected date range.", BROWN_MID); return; }
            }
        } catch (Exception ex) { showStatus("DB error: " + ex.getMessage(), RED_BTN); ex.printStackTrace(); return; }

        addGrandTotalRow(new Object[]{ "TOTAL", totalOrders, String.format("%.2f", grandTotal) });
        lblTotal.setText("Grand Total:  \u20B1" + String.format("%,.2f", grandTotal) + "   ");
        showStatus("\u2714  Report generated: " + (tableModel.getRowCount() - 1) + " day(s).", GREEN_OK);
        setExportButtonsEnabled(true);
    }

    private void generateMonthly(String start, String end) {
        String[] cols = { "Month", "Orders", "Total Sales (\u20B1)" };
        setColumns(cols); lastColumns = cols;
        lastReportTitle = RPT_MONTHLY + "  (" + start + "  to  " + end + ")";

        String sql = "SELECT DATE_FORMAT(order_date, '%Y-%m') AS month, COUNT(*) AS orders, SUM(total) AS total " +
                     "FROM orders WHERE DATE(order_date) BETWEEN ? AND ? GROUP BY month ORDER BY month ASC";
        double grandTotal = 0; int totalOrders = 0;

        try (Connection con = DBUtil.connect()) {
            if (con == null) { showStatus("DB connection failed.", RED_BTN); return; }
            try (PreparedStatement pst = con.prepareStatement(sql)) {
                pst.setString(1, start); pst.setString(2, end);
                ResultSet rs = pst.executeQuery(); boolean found = false;
                while (rs.next()) {
                    found = true;
                    double total = rs.getDouble("total"); int orders = rs.getInt("orders");
                    grandTotal += total; totalOrders += orders;
                    tableModel.addRow(new Object[]{ formatMonth(rs.getString("month")), orders, String.format("%.2f", total) });
                }
                if (!found) { showStatus("No orders found for the selected date range.", BROWN_MID); return; }
            }
        } catch (Exception ex) { showStatus("DB error: " + ex.getMessage(), RED_BTN); ex.printStackTrace(); return; }

        addGrandTotalRow(new Object[]{ "TOTAL", totalOrders, String.format("%.2f", grandTotal) });
        lblTotal.setText("Grand Total:  \u20B1" + String.format("%,.2f", grandTotal) + "   ");
        showStatus("\u2714  Report generated: " + (tableModel.getRowCount() - 1) + " month(s).", GREEN_OK);
        setExportButtonsEnabled(true);
    }

    private void generateProduct(String start, String end) {
        String[] cols = { "Product", "Qty Sold", "Unit Price (\u20B1)", "Revenue (\u20B1)" };
        setColumns(cols); lastColumns = cols;
        lastReportTitle = RPT_PRODUCT + "  (" + start + "  to  " + end + ")";

        String sql = "SELECT od.product_name AS product, SUM(od.quantity) AS qty_sold, " +
                     "MAX(od.unit_price) AS unit_price, SUM(od.subtotal) AS revenue " +
                     "FROM order_details od JOIN orders o ON o.order_id = od.order_id " +
                     "WHERE DATE(o.order_date) BETWEEN ? AND ? GROUP BY od.product_name ORDER BY revenue DESC";
        double grandRevenue = 0; int grandQty = 0;

        try (Connection con = DBUtil.connect()) {
            if (con == null) { showStatus("DB connection failed.", RED_BTN); return; }
            try (PreparedStatement pst = con.prepareStatement(sql)) {
                pst.setString(1, start); pst.setString(2, end);
                ResultSet rs = pst.executeQuery(); boolean found = false;
                while (rs.next()) {
                    found = true;
                    int qty = rs.getInt("qty_sold"); double rev = rs.getDouble("revenue"); double uprice = rs.getDouble("unit_price");
                    grandRevenue += rev; grandQty += qty;
                    tableModel.addRow(new Object[]{ rs.getString("product"), qty, String.format("%.2f", uprice), String.format("%.2f", rev) });
                }
                if (!found) { showStatus("No product sales found for the selected date range.", BROWN_MID); return; }
            }
        } catch (Exception ex) { showStatus("DB error: " + ex.getMessage(), RED_BTN); ex.printStackTrace(); return; }

        addGrandTotalRow(new Object[]{ "TOTAL", grandQty, "", String.format("%.2f", grandRevenue) });
        lblTotal.setText("Total Revenue:  \u20B1" + String.format("%,.2f", grandRevenue) + "   ");
        showStatus("\u2714  Report generated: " + (tableModel.getRowCount() - 1) + " product(s).", GREEN_OK);
        setExportButtonsEnabled(true);
    }

    // ═════════════════════════════════════════════════════════════
    //  GRAND TOTAL ROW
    // ═════════════════════════════════════════════════════════════

    private void addGrandTotalRow(Object[] rowData) {
        tableModel.addRow(rowData);
        int last = tableModel.getRowCount() - 1;
        boolean dark = dashboard != null && dashboard.isDark();

        reportTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                if (row == last) {
                    c.setBackground(dark ? new Color(70, 45, 15) : new Color(255, 228, 190));
                    c.setFont(c.getFont().deriveFont(Font.BOLD));
                    c.setForeground(dark ? DARK_GOLD : BROWN_DARK);
                } else if (!sel) {
                    c.setBackground(row % 2 == 0 ? surface() : (dark ? new Color(35,35,35) : new Color(253, 248, 242)));
                    c.setForeground(text());
                    c.setFont(c.getFont().deriveFont(Font.PLAIN));
                }
                return c;
            }
        });
        reportTable.repaint();
    }

    // ═════════════════════════════════════════════════════════════
    //  EXPORT — PASSWORD GUARD
    // ═════════════════════════════════════════════════════════════

    private void guardedExport(String format) {
        if (tableModel.getRowCount() == 0) { showStatus("Generate a report first before exporting.", RED_BTN); return; }
        String username = SessionManager.getInstance().getUsername();
        if (username == null) { showStatus("No active session.", RED_BTN); return; }

        Color bg = bg(), surface = surface(), textColor = text(), sub = subtext(), acc = accent();

        JDialog dlg = new JDialog(parentFrame, "Confirm Export (" + format + ")", true);
        dlg.setSize(340, 210); dlg.setResizable(false);
        dlg.setLocationRelativeTo(parentFrame);
        dlg.getContentPane().setLayout(null);
        dlg.getContentPane().setBackground(bg);

        JLabel lbl = new JLabel("Enter your password to export as " + format + ":", SwingConstants.CENTER);
        lbl.setFont(new Font("Tahoma", Font.BOLD, 12)); lbl.setForeground(textColor);
        lbl.setBounds(20, 20, 300, 20); dlg.add(lbl);

        JLabel sublbl = new JLabel("Logged in as:  " + username, SwingConstants.CENTER);
        sublbl.setFont(new Font("Tahoma", Font.PLAIN, 10)); sublbl.setForeground(sub);
        sublbl.setBounds(20, 44, 300, 16); dlg.add(sublbl);

        JPasswordField pwField = new JPasswordField();
        pwField.setBounds(40, 70, 260, 30);
        pwField.setFont(new Font("Tahoma", Font.PLAIN, 13));
        pwField.setBorder(new RoundedBorder(8));
        boolean dark = dashboard != null && dashboard.isDark();
        if (dark) { pwField.setBackground(DARK_SURFACE2); pwField.setForeground(DARK_TEXT); }
        dlg.add(pwField);

        JLabel errLbl = new JLabel("", SwingConstants.CENTER);
        errLbl.setFont(new Font("Tahoma", Font.PLAIN, 10)); errLbl.setForeground(RED_BTN);
        errLbl.setBounds(20, 103, 300, 14); dlg.add(errLbl);

        JButton btnConfirm = styledDialogBtn("Confirm", acc, WHITE);
        JButton btnCancel  = styledDialogBtn("Cancel",  dark ? DARK_SURFACE2 : CREAM_MID, dark ? DARK_TEXT : BROWN_DARK);
        btnConfirm.setBounds(55, 124, 100, 34); btnCancel.setBounds(165, 124, 100, 34);
        dlg.add(btnConfirm); dlg.add(btnCancel);

        final boolean[] confirmed = { false };
        Runnable verify = () -> {
            String entered = new String(pwField.getPassword());
            if (entered.isEmpty()) { errLbl.setText("Password is required."); return; }
            String hashed = PasswordUtil.hash(entered);
            try (Connection con = DBUtil.connect()) {
                if (con == null) { errLbl.setText("DB connection failed."); return; }
                try (PreparedStatement pst = con.prepareStatement("SELECT username FROM users WHERE username = ? AND password = ?")) {
                    pst.setString(1, username); pst.setString(2, hashed);
                    ResultSet rs = pst.executeQuery();
                    if (rs.next()) { confirmed[0] = true; dlg.dispose(); }
                    else { errLbl.setText("Incorrect password."); pwField.setText(""); pwField.requestFocusInWindow(); }
                }
            } catch (Exception ex) { errLbl.setText("DB error: " + ex.getMessage()); }
        };

        btnConfirm.addActionListener(e -> verify.run());
        btnCancel.addActionListener(e  -> dlg.dispose());
        pwField.addActionListener(e    -> verify.run());
        pwField.requestFocusInWindow();
        dlg.setVisible(true);

        if (confirmed[0]) {
            switch (format) {
                case "CSV": exportCSV(); break;
                case "PDF": exportPDF(); break;
                case "DOC": exportDOC(); break;
            }
        }
    }

    // ═════════════════════════════════════════════════════════════
    //  EXPORT: CSV
    // ═════════════════════════════════════════════════════════════

    private void exportCSV() {
        JFileChooser fc = fileChooser("csv");
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File file = ensureExtension(fc.getSelectedFile(), ".csv");
        try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
            pw.println("\"" + lastReportTitle + "\"");
            pw.println("\"Generated: " + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()) + "\"");
            pw.println("\"Generated by: " + SessionManager.getInstance().getUsername() + "\"");
            pw.println(); pw.println(joinCsv(lastColumns));
            for (int r = 0; r < tableModel.getRowCount(); r++) {
                String[] row = new String[tableModel.getColumnCount()];
                for (int c = 0; c < tableModel.getColumnCount(); c++) { Object v = tableModel.getValueAt(r, c); row[c] = v == null ? "" : v.toString(); }
                pw.println(joinCsv(row));
            }
            showStatus("\u2714  CSV exported: " + file.getName(), GREEN_OK);
            openFileIfPossible(file);
        } catch (IOException ex) { showStatus("Export failed: " + ex.getMessage(), RED_BTN); }
    }

    // ═════════════════════════════════════════════════════════════
    //  EXPORT: PDF
    // ═════════════════════════════════════════════════════════════

    private void exportPDF() {
        JFileChooser fc = fileChooser("pdf");
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File file = ensureExtension(fc.getSelectedFile(), ".pdf");
        try (FileOutputStream fos = new FileOutputStream(file)) {
            writePdf(fos);
            showStatus("\u2714  PDF exported: " + file.getName(), GREEN_OK);
            openFileIfPossible(file);
        } catch (IOException ex) { showStatus("PDF export failed: " + ex.getMessage(), RED_BTN); }
    }

    private void writePdf(OutputStream out) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add(lastReportTitle);
        lines.add("Generated : " + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        lines.add("Generated by: " + SessionManager.getInstance().getUsername());
        lines.add("");
        StringBuilder hdr = new StringBuilder();
        for (String c : lastColumns) hdr.append(padRight(c, 22));
        lines.add(hdr.toString());
        lines.add(repeat("-", lastColumns.length * 22));
        for (int r = 0; r < tableModel.getRowCount(); r++) {
            StringBuilder row = new StringBuilder();
            for (int c = 0; c < tableModel.getColumnCount(); c++) { Object v = tableModel.getValueAt(r, c); row.append(padRight(v == null ? "" : v.toString(), 22)); }
            lines.add(row.toString());
        }
        ByteArrayOutputStream contentBuf = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(contentBuf, false, "UTF-8");
        ps.println("BT"); ps.println("/F1 10 Tf");
        float y = 780; boolean firstPage = true;
        for (String line : lines) {
            if (!firstPage) { ps.printf("0 %.1f Td%n", y); firstPage = false; }
            String safe = line.replace("\\","\\\\").replace("(","\\(").replace(")","\\)").replace("\u20B1","Php");
            ps.printf("40 %.1f Td (%s) Tj%n", y, safe); y = -14;
        }
        ps.println("ET"); ps.flush();
        byte[] stream = contentBuf.toByteArray();
        ByteArrayOutputStream pdfBuf = new ByteArrayOutputStream();
        PrintStream p = new PrintStream(pdfBuf, false, "UTF-8");
        p.print("%PDF-1.4\n");
        int[] obj = new int[6];
        obj[0] = pdfBuf.size(); p.print("1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n");
        obj[1] = pdfBuf.size(); p.print("2 0 obj\n<< /Type /Pages /Kids [3 0 R] /Count 1 >>\nendobj\n");
        obj[2] = pdfBuf.size(); p.print("3 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 612 842]\n   /Contents 4 0 R /Resources << /Font << /F1 5 0 R >> >> >>\nendobj\n");
        obj[3] = pdfBuf.size(); p.printf("4 0 obj\n<< /Length %d >>\nstream\n", stream.length); p.flush();
        pdfBuf.write(stream);
        p.print("\nendstream\nendobj\n");
        obj[4] = pdfBuf.size(); p.print("5 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Courier >>\nendobj\n");
        int xrefPos = pdfBuf.size();
        p.print("xref\n0 6\n0000000000 65535 f \n");
        for (int i = 0; i < 5; i++) p.printf("%010d 00000 n \n", obj[i]);
        p.printf("trailer\n<< /Size 6 /Root 1 0 R >>\nstartxref\n%d\n%%%%EOF\n", xrefPos);
        p.flush(); out.write(pdfBuf.toByteArray());
    }

    // ═════════════════════════════════════════════════════════════
    //  EXPORT: DOC
    // ═════════════════════════════════════════════════════════════

    private void exportDOC() {
        JFileChooser fc = fileChooser("doc");
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File file = ensureExtension(fc.getSelectedFile(), ".doc");
        try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
            pw.println("<html><head><meta charset='UTF-8'>");
            pw.println("<style>body{font-family:'Calibri',sans-serif;margin:40px;color:#3e1c05;}h2{color:#7b3a10;}p.meta{font-size:11px;color:#888;margin:2px 0;}table{border-collapse:collapse;width:100%;margin-top:18px;}th{background:#3e1c05;color:#ffc88c;padding:8px 12px;text-align:left;}td{padding:7px 12px;border-bottom:1px solid #e6d7c3;}tr.total td{font-weight:bold;background:#fdf8f2;color:#3e1c05;}tr:nth-child(even) td{background:#fdf5ee;}</style></head><body>");
            pw.println("<h2>Boba Bliss \u2014 " + escHtml(lastReportTitle) + "</h2>");
            pw.println("<p class='meta'>Generated: " + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()) + "</p>");
            pw.println("<p class='meta'>Generated by: " + escHtml(SessionManager.getInstance().getUsername()) + "</p>");
            pw.println("<table><thead><tr>");
            for (String col : lastColumns) pw.println("  <th>" + escHtml(col) + "</th>");
            pw.println("</tr></thead><tbody>");
            int lastRow = tableModel.getRowCount() - 1;
            for (int r = 0; r <= lastRow; r++) {
                pw.println(r == lastRow ? "<tr class='total'>" : "<tr>");
                for (int c = 0; c < tableModel.getColumnCount(); c++) { Object v = tableModel.getValueAt(r, c); pw.println("  <td>" + escHtml(v == null ? "" : v.toString()) + "</td>"); }
                pw.println("</tr>");
            }
            pw.println("</tbody></table><p style='margin-top:30px;font-size:10px;color:#aaa;'>Boba Bliss Milk Tea Ordering System</p></body></html>");
            showStatus("\u2714  DOC exported: " + file.getName(), GREEN_OK);
            openFileIfPossible(file);
        } catch (IOException ex) { showStatus("DOC export failed: " + ex.getMessage(), RED_BTN); }
    }

    // ═════════════════════════════════════════════════════════════
    //  PRINT
    // ═════════════════════════════════════════════════════════════

    private void printReport() {
        if (tableModel.getRowCount() == 0) { showStatus("Generate a report first before printing.", RED_BTN); return; }
        try {
            reportTable.print(JTable.PrintMode.FIT_WIDTH, new MessageFormat(lastReportTitle), new MessageFormat("Page {0}"));
            showStatus("\u2714  Sent to printer.", GREEN_OK);
        } catch (java.awt.print.PrinterException ex) { showStatus("Print failed: " + ex.getMessage(), RED_BTN); }
    }

    // ═════════════════════════════════════════════════════════════
    //  UI HELPERS
    // ═════════════════════════════════════════════════════════════

    private void setColumns(String[] cols) {
        tableModel.setColumnCount(0); tableModel.setRowCount(0);
        for (String c : cols) tableModel.addColumn(c);
    }

    private void styleTable(JTable table) {
        table.setFont(new Font("Tahoma", Font.PLAIN, 12));
        table.setRowHeight(28); table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(new Color(255, 228, 200));
        table.setSelectionForeground(BROWN_DARK);
        table.setBackground(WHITE); table.setFillsViewportHeight(true);

        JTableHeader th = table.getTableHeader();
        th.setFont(new Font("Tahoma", Font.BOLD, 11));
        th.setBackground(CREAM_MID); th.setForeground(BROWN_DARK);
        th.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, CREAM_MID));
        th.setReorderingAllowed(false);

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (!sel) c.setBackground(row % 2 == 0 ? WHITE : new Color(253, 248, 242));
                ((JLabel) c).setBorder(new EmptyBorder(0, 10, 0, 10));
                return c;
            }
        });
    }

    private void showStatus(String msg, Color color) {
        lblStatus.setText("  " + msg); lblStatus.setForeground(color);
    }

    private void setExportButtonsEnabled(boolean enabled) {
        btnExportCSV.setEnabled(enabled); btnExportPDF.setEnabled(enabled);
        btnExportDOC.setEnabled(enabled); btnPrint.setEnabled(enabled);
    }

    private JLabel filterLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Tahoma", Font.BOLD, 10)); l.setForeground(BROWN_MID);
        return l;
    }

    private JButton actionBtn(String text, Color bg, Color fg) {
        JButton b = new JButton(text);
        b.setFont(new Font("Tahoma", Font.BOLD, 11)); b.setBackground(bg); b.setForeground(fg);
        b.setFocusPainted(false); b.setBorder(new RoundedBorder(8));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JButton styledDialogBtn(String text, Color bg, Color fg) {
        JButton b = new JButton(text);
        b.setBackground(bg); b.setForeground(fg);
        b.setFont(new Font("Tahoma", Font.BOLD, 12)); b.setFocusPainted(false);
        b.setBorder(new RoundedBorder(8)); b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JSpinner makeDateSpinner(Date initialDate) {
        SpinnerDateModel model = new SpinnerDateModel(initialDate, null, null, Calendar.DAY_OF_MONTH);
        JSpinner spinner = new JSpinner(model);
        spinner.setEditor(new JSpinner.DateEditor(spinner, "yyyy-MM-dd"));
        spinner.setFont(new Font("Tahoma", Font.PLAIN, 12));
        spinner.setPreferredSize(new Dimension(120, 30));
        return spinner;
    }

    private JFileChooser fileChooser(String ext) {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("BobaBliss_Report_" + new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + "." + ext));
        return fc;
    }

    private File ensureExtension(File file, String ext) {
        return file.getName().toLowerCase().endsWith(ext) ? file : new File(file.getAbsolutePath() + ext);
    }

    private void openFileIfPossible(File file) {
        try { if (Desktop.isDesktopSupported()) Desktop.getDesktop().open(file); } catch (Exception ignored) {}
    }

    private String joinCsv(String[] parts) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.length; i++) { if (i > 0) sb.append(","); sb.append("\"").append(parts[i].replace("\"","\"\"")).append("\""); }
        return sb.toString();
    }

    private String escHtml(String s) { return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;"); }
    private String padRight(String s, int len) { if (s.length() >= len) return s.substring(0, len-1)+" "; return s + " ".repeat(len - s.length()); }
    private String repeat(String s, int times) { StringBuilder sb = new StringBuilder(); for (int i = 0; i < times; i++) sb.append(s); return sb.toString(); }

    private String formatMonth(String yyyyMM) {
        try { return new SimpleDateFormat("MMMM yyyy").format(new SimpleDateFormat("yyyy-MM").parse(yyyyMM)); }
        catch (ParseException e) { return yyyyMM; }
    }

    private Date firstDayOfMonth() {
        Calendar c = Calendar.getInstance(); c.set(Calendar.DAY_OF_MONTH, 1); return c.getTime();
    }
}