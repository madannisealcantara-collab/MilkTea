package Dannise;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.sql.*;
import java.text.*;
import java.util.*;
import java.util.Date;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

/**
 * OrderPanel — Orders Module for Boba Bliss.
 *
 * CHANGES:
 *  • Regular users: cashier is automatically set to their own username.
 *    No input needed — the session provides it.
 *  • Admin users: a "Place order for:" dropdown appears above the cart,
 *    populated from the customers table. Admin can pick any customer.
 *    The selected customer's name is stored as the cashier/owner of the order.
 *  • All previous upgrades retained:
 *    ① Sortable columns  ② Search/filter bar
 *    ③ Highlighted rows  ④ Aligned numeric values
 */
public class OrderPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    // ── Palette ───────────────────────────────────────────────────
    private static final Color BROWN_DARK   = new Color(62,  28,   5);
    private static final Color BROWN_MID    = new Color(123, 58,  16);
    private static final Color BROWN_ACCENT = new Color(197, 98,  42);
    private static final Color CREAM_LIGHT  = new Color(252, 245, 235);
    private static final Color CREAM_MID    = new Color(230, 215, 195);
    private static final Color GOLD         = new Color(255, 200, 140);
    private static final Color WHITE        = Color.WHITE;
    private static final Color RED_BTN      = new Color(180, 60,  60);
    private static final Color GREEN_OK     = new Color(50,  140, 80);
    private static final Color ROW_SELECTED = new Color(255, 213, 170);
    private static final Color ROW_EVEN     = WHITE;
    private static final Color ROW_ODD      = new Color(253, 248, 242);

    // ── Product holder ────────────────────────────────────────────
    private static class Product {
        int    id;
        String name;
        double price;
        int    stock;
        Product(int id, String name, double price, int stock) {
            this.id = id; this.name = name; this.price = price; this.stock = stock;
        }
    }

    // ── State ─────────────────────────────────────────────────────
    private final List<Product> productList = new ArrayList<>();
    private Product             selectedProduct = null;
    private int                 selectedQty     = 1;

    private JPanel      cardsPanel;
    private JScrollPane cardsScroll;
    private JLabel      lblSelected;
    private JLabel      lblQtyDisplay;
    private JButton     btnMinus, btnPlus;

    // Cart
    private DefaultTableModel cartModel;
    private JTable            cartTable;
    private JLabel            lblTotal;
    private JLabel            lblStatus;

    // Admin: customer selector
    private JComboBox<String> customerCombo;   // null when logged in as regular user
    private JLabel            lblCashierInfo;  // shows "Ordering as: Charmy" for regular users

    // History
    private DefaultTableModel  histModel;
    private JTable             histTable;
    private TableRowSorter<DefaultTableModel> histSorter;
    private DefaultTableModel  histDetailModel;
    private JTable             histDetailTable;
    private JTextField         searchField;

    @SuppressWarnings("unused")
    private final Frame parentFrame;

    // ═════════════════════════════════════════════════════════════
    //  CONSTRUCTOR
    // ═════════════════════════════════════════════════════════════

    public OrderPanel(Frame parentFrame) {
        this.parentFrame = parentFrame;
        setLayout(new BorderLayout(0, 0));
        setBackground(CREAM_LIGHT);
        add(buildHeader(), BorderLayout.NORTH);
        add(buildBody(),   BorderLayout.CENTER);
    }

    // ─────────────────────────────────────────────────────────────
    //  HEADER
    // ─────────────────────────────────────────────────────────────

    private JPanel buildHeader() {
        JPanel h = new JPanel(new BorderLayout());
        h.setBackground(WHITE);
        h.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, CREAM_MID),
            new EmptyBorder(14, 24, 14, 24)));
        JLabel title = new JLabel("📋  Order Management");
        title.setFont(new Font("Serif", Font.BOLD, 22));
        title.setForeground(BROWN_DARK);
        h.add(title, BorderLayout.WEST);
        JLabel sub = new JLabel("Place an order for any customer.");
        sub.setFont(new Font("Tahoma", Font.PLAIN, 11));
        sub.setForeground(BROWN_MID);
        h.add(sub, BorderLayout.EAST);
        return h;
    }

    // ─────────────────────────────────────────────────────────────
    //  BODY
    // ─────────────────────────────────────────────────────────────

    private JPanel buildBody() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Tahoma", Font.BOLD, 12));
        tabs.setBackground(CREAM_LIGHT);
        tabs.addTab("🛒  New Order",     buildNewOrderTab());
        tabs.addTab("📜  Order History", buildHistoryTab());

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(CREAM_LIGHT);
        wrap.setBorder(new EmptyBorder(16, 24, 16, 24));
        wrap.add(tabs, BorderLayout.CENTER);
        return wrap;
    }

    // ═════════════════════════════════════════════════════════════
    //  TAB 1 — NEW ORDER
    // ═════════════════════════════════════════════════════════════

    private JPanel buildNewOrderTab() {
        JPanel root = new JPanel();
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBackground(CREAM_LIGHT);
        root.setBorder(new EmptyBorder(12, 0, 0, 0));

        // Section label + refresh
        JPanel sectionHead = new JPanel(new BorderLayout());
        sectionHead.setBackground(CREAM_LIGHT);
        sectionHead.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        JLabel menuLbl = new JLabel("Select a Product");
        menuLbl.setFont(new Font("Serif", Font.BOLD, 16));
        menuLbl.setForeground(BROWN_DARK);
        sectionHead.add(menuLbl, BorderLayout.WEST);
        JButton btnRefresh = new JButton("\u27F3 Refresh Menu");
        btnRefresh.setFont(new Font("Tahoma", Font.PLAIN, 11));
        btnRefresh.setForeground(BROWN_ACCENT);
        btnRefresh.setBackground(CREAM_LIGHT);
        btnRefresh.setBorderPainted(false);
        btnRefresh.setFocusPainted(false);
        btnRefresh.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnRefresh.addActionListener(e -> loadProducts());
        sectionHead.add(btnRefresh, BorderLayout.EAST);

        // Cards grid
        cardsPanel  = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        cardsPanel.setBackground(CREAM_LIGHT);
        cardsScroll = new JScrollPane(cardsPanel);
        cardsScroll.setPreferredSize(new Dimension(0, 210));
        cardsScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 210));
        cardsScroll.setBorder(null);
        cardsScroll.getViewport().setBackground(CREAM_LIGHT);
        cardsScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        cardsScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);

        // Selected product bar
        JPanel selectBar = buildSelectBar();
        selectBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));

        // ── Cashier / customer bar ────────────────────────────────
        JPanel cashierBar = buildCashierBar();
        cashierBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));

        // Cart
        JPanel cartSection = buildCartSection();
        cartSection.setMaximumSize(new Dimension(Integer.MAX_VALUE, 310));

        root.add(sectionHead);
        root.add(Box.createVerticalStrut(8));
        root.add(cardsScroll);
        root.add(Box.createVerticalStrut(10));
        root.add(selectBar);
        root.add(Box.createVerticalStrut(6));
        root.add(cashierBar);          // ← NEW: admin selector / user info row
        root.add(Box.createVerticalStrut(6));
        root.add(cartSection);

        SwingUtilities.invokeLater(this::loadProducts);
        return root;
    }

    // ── Cashier bar: admin sees dropdown, regular user sees info label ──

    private JPanel buildCashierBar() {
        JPanel bar = new JPanel(new BorderLayout(12, 0));
        bar.setBackground(new Color(248, 243, 236));
        bar.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(8), new EmptyBorder(8, 14, 8, 14)));

        boolean isAdmin = SessionManager.getInstance().isAdmin();
        String  me      = SessionManager.getInstance().getUsername();

        if (isAdmin) {
            // Admin: dropdown populated from customers table
            JLabel lbl = new JLabel("Place order for:");
            lbl.setFont(new Font("Tahoma", Font.BOLD, 11));
            lbl.setForeground(BROWN_MID);
            bar.add(lbl, BorderLayout.WEST);

            customerCombo = new JComboBox<>();
            customerCombo.setFont(new Font("Tahoma", Font.PLAIN, 12));
            loadCustomerCombo();

            JButton btnReload = new JButton("\u27F3");
            btnReload.setFont(new Font("Tahoma", Font.PLAIN, 10));
            btnReload.setForeground(BROWN_ACCENT);
            btnReload.setBackground(new Color(248, 243, 236));
            btnReload.setBorderPainted(false);
            btnReload.setFocusPainted(false);
            btnReload.setToolTipText("Reload customer list");
            btnReload.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btnReload.addActionListener(e -> loadCustomerCombo());

            JPanel right = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
            right.setOpaque(false);
            right.add(customerCombo);
            right.add(btnReload);
            bar.add(right, BorderLayout.CENTER);

            JLabel hint = new JLabel("Admin — ordering on behalf of selected customer");
            hint.setFont(new Font("Tahoma", Font.ITALIC, 10));
            hint.setForeground(new Color(160, 120, 80));
            bar.add(hint, BorderLayout.EAST);

        } else {
            // Regular user: just show who they are
            lblCashierInfo = new JLabel("🧋  Ordering as:  " + me);
            lblCashierInfo.setFont(new Font("Tahoma", Font.BOLD, 12));
            lblCashierInfo.setForeground(BROWN_DARK);
            bar.add(lblCashierInfo, BorderLayout.WEST);

            JLabel hint = new JLabel("Orders will be linked to your account");
            hint.setFont(new Font("Tahoma", Font.ITALIC, 10));
            hint.setForeground(new Color(160, 120, 80));
            bar.add(hint, BorderLayout.EAST);
        }
        return bar;
    }

    /** Populates customerCombo from the customers table (admin only). */
    private void loadCustomerCombo() {
        if (customerCombo == null) return;
        String previous = (String) customerCombo.getSelectedItem();
        customerCombo.removeAllItems();
        try (Connection con = DBUtil.connect()) {
            if (con == null) return;
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT name FROM customers ORDER BY name ASC");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) customerCombo.addItem(rs.getString("name"));
            }
        } catch (Exception ex) { ex.printStackTrace(); }
        // Restore previous selection if it still exists
        if (previous != null) {
            for (int i = 0; i < customerCombo.getItemCount(); i++) {
                if (customerCombo.getItemAt(i).equals(previous)) {
                    customerCombo.setSelectedIndex(i);
                    break;
                }
            }
        }
    }

    /**
     * Returns the effective "cashier" (order owner) string:
     *  - admin  → whoever is selected in the dropdown
     *  - user   → their own username from the session
     */
    private String getEffectiveCashier() {
        if (SessionManager.getInstance().isAdmin() && customerCombo != null) {
            Object sel = customerCombo.getSelectedItem();
            return sel != null ? sel.toString() : SessionManager.getInstance().getUsername();
        }
        return SessionManager.getInstance().getUsername();
    }

    // ── Selected-product bar ──────────────────────────────────────

    private JPanel buildSelectBar() {
        JPanel bar = new JPanel(new BorderLayout(12, 0));
        bar.setBackground(WHITE);
        bar.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(10), new EmptyBorder(10, 16, 10, 16)));

        lblSelected = new JLabel("No product selected — click a card above.");
        lblSelected.setFont(new Font("Tahoma", Font.BOLD, 13));
        lblSelected.setForeground(BROWN_MID);
        bar.add(lblSelected, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);

        JLabel qtyLbl = new JLabel("QTY");
        qtyLbl.setFont(new Font("Tahoma", Font.BOLD, 10));
        qtyLbl.setForeground(BROWN_MID);

        btnMinus      = roundIconBtn("−");
        lblQtyDisplay = new JLabel("1", SwingConstants.CENTER);
        lblQtyDisplay.setFont(new Font("Tahoma", Font.BOLD, 14));
        lblQtyDisplay.setForeground(BROWN_DARK);
        lblQtyDisplay.setPreferredSize(new Dimension(32, 28));
        btnPlus = roundIconBtn("+");

        btnMinus.addActionListener(e -> { if (selectedQty > 1) { selectedQty--; lblQtyDisplay.setText(String.valueOf(selectedQty)); } });
        btnPlus.addActionListener(e  -> { selectedQty++; lblQtyDisplay.setText(String.valueOf(selectedQty)); });

        JButton btnAdd = new JButton("🛒  Add to Cart");
        btnAdd.setFont(new Font("Tahoma", Font.BOLD, 12));
        btnAdd.setBackground(BROWN_ACCENT);
        btnAdd.setForeground(WHITE);
        btnAdd.setFocusPainted(false);
        btnAdd.setBorder(new RoundedBorder(8));
        btnAdd.setPreferredSize(new Dimension(140, 34));
        btnAdd.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnAdd.addActionListener(e -> addToCart());

        right.add(qtyLbl); right.add(btnMinus); right.add(lblQtyDisplay);
        right.add(btnPlus); right.add(Box.createHorizontalStrut(8)); right.add(btnAdd);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    // ── Cart section ──────────────────────────────────────────────

    private JPanel buildCartSection() {
        JPanel section = new JPanel(new BorderLayout(0, 0));
        section.setBackground(WHITE);
        section.setBorder(new RoundedBorder(12));
        section.setPreferredSize(new Dimension(0, 310));

        JPanel cartHead = new JPanel(new BorderLayout());
        cartHead.setBackground(BROWN_DARK);
        cartHead.setBorder(new EmptyBorder(8, 14, 8, 14));
        JLabel cl = new JLabel("Cart");
        cl.setFont(new Font("Serif", Font.BOLD, 14));
        cl.setForeground(GOLD);
        cartHead.add(cl, BorderLayout.WEST);
        lblTotal = new JLabel("Total:  ₱0.00");
        lblTotal.setFont(new Font("Tahoma", Font.BOLD, 13));
        lblTotal.setForeground(GOLD);
        cartHead.add(lblTotal, BorderLayout.EAST);
        section.add(cartHead, BorderLayout.NORTH);

        String[] cols = { "Product", "Unit Price (₱)", "Qty", "Subtotal (₱)" };
        cartModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        cartTable = new JTable(cartModel);
        styleTable(cartTable);
        cartTable.getColumnModel().getColumn(0).setPreferredWidth(240);
        cartTable.getColumnModel().getColumn(1).setPreferredWidth(110);
        cartTable.getColumnModel().getColumn(2).setPreferredWidth(55);
        cartTable.getColumnModel().getColumn(3).setPreferredWidth(110);

        JScrollPane scroll = new JScrollPane(cartTable);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(WHITE);
        section.add(scroll, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(new Color(250, 245, 238));
        bottom.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, CREAM_MID),
            new EmptyBorder(10, 14, 10, 14)));

        lblStatus = new JLabel("  Select a product and click Add to Cart.");
        lblStatus.setFont(new Font("Tahoma", Font.ITALIC, 10));
        lblStatus.setForeground(BROWN_MID);
        bottom.add(lblStatus, BorderLayout.WEST);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnRow.setOpaque(false);
        JButton btnRemove = actionBtn("✕ Remove Item", RED_BTN,   WHITE);
        JButton btnClear  = actionBtn("↺ Clear Cart",  CREAM_MID, BROWN_DARK);
        JButton btnPlace  = actionBtn("✔ Place Order", GREEN_OK,  WHITE);
        btnRemove.setPreferredSize(new Dimension(128, 32));
        btnClear.setPreferredSize(new Dimension(108, 32));
        btnPlace.setPreferredSize(new Dimension(118, 32));

        btnRemove.addActionListener(e -> removeSelectedItem());
        btnClear.addActionListener(e  -> clearCart());
        btnPlace.addActionListener(e  -> placeOrder());

        btnRow.add(btnRemove); btnRow.add(btnClear); btnRow.add(btnPlace);
        bottom.add(btnRow, BorderLayout.EAST);
        section.add(bottom, BorderLayout.SOUTH);
        return section;
    }

    // ═════════════════════════════════════════════════════════════
    //  LOAD PRODUCTS → build cards
    // ═════════════════════════════════════════════════════════════

    private void loadProducts() {
        productList.clear();
        cardsPanel.removeAll();
        try (Connection con = DBUtil.connect()) {
            if (con == null) return;
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT id, name, price, stock FROM products ORDER BY name ASC");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    productList.add(new Product(rs.getInt("id"), rs.getString("name"),
                                                rs.getDouble("price"), rs.getInt("stock")));
            }
        } catch (Exception ex) { ex.printStackTrace(); }

        if (productList.isEmpty()) {
            JLabel empty = new JLabel("No products found. Add products first.");
            empty.setFont(new Font("Tahoma", Font.ITALIC, 12));
            empty.setForeground(BROWN_MID);
            cardsPanel.add(empty);
        } else {
            for (Product p : productList) cardsPanel.add(buildProductCard(p));
        }
        cardsPanel.revalidate(); cardsPanel.repaint();
        selectedProduct = null; selectedQty = 1;
        lblQtyDisplay.setText("1");
        lblSelected.setText("No product selected — click a card above.");
        lblSelected.setForeground(BROWN_MID);
    }

    private JPanel buildProductCard(Product p) {
        boolean outOfStock = p.stock <= 0;
        JPanel card = new JPanel(null) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 14, 14));
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setPreferredSize(new Dimension(150, 170));
        card.setBackground(outOfStock ? new Color(220, 210, 200) : WHITE);
        card.setBorder(BorderFactory.createLineBorder(CREAM_MID, 1, true));
        card.setCursor(outOfStock ? Cursor.getDefaultCursor()
                                  : Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel icon  = new JLabel("🧋", SwingConstants.CENTER);
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));
        icon.setBounds(0, 14, 150, 40); card.add(icon);

        JLabel name = new JLabel("<html><center>" + p.name + "</center></html>", SwingConstants.CENTER);
        name.setFont(new Font("Tahoma", Font.BOLD, 12));
        name.setForeground(outOfStock ? new Color(160, 130, 100) : BROWN_DARK);
        name.setBounds(8, 58, 134, 34); card.add(name);

        JLabel price = new JLabel("₱" + String.format("%.0f", p.price), SwingConstants.CENTER);
        price.setFont(new Font("Tahoma", Font.BOLD, 14));
        price.setForeground(outOfStock ? BROWN_MID : BROWN_ACCENT);
        price.setBounds(0, 96, 150, 22); card.add(price);

        JLabel stock = new JLabel(outOfStock ? "Out of Stock" : "Stock: " + p.stock, SwingConstants.CENTER);
        stock.setFont(new Font("Tahoma", Font.PLAIN, 10));
        stock.setForeground(outOfStock ? RED_BTN : new Color(100, 140, 80));
        stock.setBounds(0, 120, 150, 16); card.add(stock);

        JLabel overlay = new JLabel("✔ Selected", SwingConstants.CENTER);
        overlay.setFont(new Font("Tahoma", Font.BOLD, 10));
        overlay.setForeground(WHITE); overlay.setOpaque(true);
        overlay.setBackground(BROWN_ACCENT);
        overlay.setBounds(0, 148, 150, 22); overlay.setVisible(false);
        card.add(overlay);

        if (!outOfStock) {
            MouseAdapter ma = new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) { selectProductCard(p, card, overlay); }
                @Override public void mouseEntered(MouseEvent e) { if (selectedProduct != p) { card.setBackground(new Color(255, 240, 220)); card.repaint(); } }
                @Override public void mouseExited(MouseEvent e)  { if (selectedProduct != p) { card.setBackground(WHITE); card.repaint(); } }
            };
            card.addMouseListener(ma); icon.addMouseListener(ma);
            name.addMouseListener(ma); price.addMouseListener(ma); stock.addMouseListener(ma);
        }
        return card;
    }

    private final Map<Product, JPanel> cardPanelMap   = new HashMap<>();
    private final Map<Product, JLabel> cardOverlayMap = new HashMap<>();

    private void selectProductCard(Product p, JPanel card, JLabel overlay) {
        if (selectedProduct != null) {
            JPanel prev    = cardPanelMap.get(selectedProduct);
            JLabel prevOvl = cardOverlayMap.get(selectedProduct);
            if (prev != null)    { prev.setBackground(WHITE); prev.repaint(); }
            if (prevOvl != null)   prevOvl.setVisible(false);
        }
        selectedProduct = p; selectedQty = 1; lblQtyDisplay.setText("1");
        cardPanelMap.put(p, card); cardOverlayMap.put(p, overlay);
        card.setBackground(new Color(255, 228, 190)); card.repaint(); overlay.setVisible(true);
        lblSelected.setText(p.name + "  ·  ₱" + String.format("%.2f", p.price));
        lblSelected.setForeground(BROWN_DARK);
    }

    // ═════════════════════════════════════════════════════════════
    //  CART OPERATIONS
    // ═════════════════════════════════════════════════════════════

    private void addToCart() {
        if (selectedProduct == null) { showStatus("Select a product from the menu first.", RED_BTN); return; }
        Product p   = selectedProduct;
        int     qty = selectedQty;
        if (qty > p.stock) { showStatus("Not enough stock. Available: " + p.stock, RED_BTN); return; }

        for (int r = 0; r < cartModel.getRowCount(); r++) {
            if (cartModel.getValueAt(r, 0).toString().equals(p.name)) {
                int newQty = Integer.parseInt(cartModel.getValueAt(r, 2).toString()) + qty;
                if (newQty > p.stock) { showStatus("Total qty exceeds stock (" + p.stock + ").", RED_BTN); return; }
                cartModel.setValueAt(newQty, r, 2);
                cartModel.setValueAt(String.format("%.2f", newQty * p.price), r, 3);
                recalcTotal(); showStatus("Updated qty for \"" + p.name + "\".", GREEN_OK); return;
            }
        }
        cartModel.addRow(new Object[]{
            p.name, String.format("%.2f", p.price), qty, String.format("%.2f", qty * p.price)
        });
        recalcTotal(); showStatus("Added \"" + p.name + "\" × " + qty + " to cart.", GREEN_OK);
    }

    private void removeSelectedItem() {
        int row = cartTable.getSelectedRow();
        if (row < 0) { showStatus("Select an item in the cart to remove.", RED_BTN); return; }
        String name = cartModel.getValueAt(row, 0).toString();
        cartModel.removeRow(row); recalcTotal();
        showStatus("Removed \"" + name + "\" from cart.", BROWN_MID);
    }

    private void clearCart() {
        if (cartModel.getRowCount() == 0) return;
        int c = JOptionPane.showOptionDialog(this, "Clear the entire cart?", "Confirm Clear",
            JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE,
            null, new String[]{ "Yes, Clear", "Cancel" }, "Cancel");
        if (c == 0) { cartModel.setRowCount(0); recalcTotal(); showStatus("Cart cleared.", BROWN_MID); }
    }

    private void recalcTotal() {
        double total = 0;
        for (int r = 0; r < cartModel.getRowCount(); r++)
            total += Double.parseDouble(cartModel.getValueAt(r, 3).toString());
        lblTotal.setText("Total:  ₱" + String.format("%,.2f", total));
    }

    // ═════════════════════════════════════════════════════════════
    //  PLACE ORDER
    // ═════════════════════════════════════════════════════════════

    private void placeOrder() {
        if (cartModel.getRowCount() == 0) { showStatus("Cart is empty — add products first.", RED_BTN); return; }

        // Guard: session must be active
        if (!SessionManager.getInstance().isLoggedIn()) {
            showStatus("No active session.", RED_BTN); return;
        }

        // Admin must have selected a customer
        if (SessionManager.getInstance().isAdmin()) {
            if (customerCombo == null || customerCombo.getSelectedItem() == null) {
                showStatus("Please select a customer from the dropdown.", RED_BTN); return;
            }
        }

        String cashier = getEffectiveCashier();   // ← auto for users, dropdown for admin

        double total = 0;
        for (int r = 0; r < cartModel.getRowCount(); r++)
            total += Double.parseDouble(cartModel.getValueAt(r, 3).toString());

        String orderId = "ORD-" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());

        // Confirmation dialog shows who the order is for
        String forLine = SessionManager.getInstance().isAdmin()
            ? "For customer: " + cashier + "\n"
            : "";
        int confirm = JOptionPane.showOptionDialog(this,
            "Place order  " + orderId + "\n" + forLine +
            "Items : " + cartModel.getRowCount() + "\n" +
            "Total : ₱" + String.format("%,.2f", total),
            "Confirm Order", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE,
            null, new String[]{ "Yes, Place Order", "Cancel" }, "Cancel");
        if (confirm != 0) return;

        try (Connection con = DBUtil.connect()) {
            if (con == null) { showStatus("DB connection failed.", RED_BTN); return; }
            con.setAutoCommit(false);

            // Insert order — cashier stores the effective customer name
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO orders (order_id, cashier, order_date, total, status) " +
                    "VALUES (?, ?, NOW(), ?, 'Completed')")) {
                ps.setString(1, orderId);
                ps.setString(2, cashier);   // "Charmy" for Charmy, chosen name for admin
                ps.setDouble(3, total);
                ps.executeUpdate();
            }

            // Insert order details + deduct stock
            for (int r = 0; r < cartModel.getRowCount(); r++) {
                String pName  = cartModel.getValueAt(r, 0).toString();
                double uPrice = Double.parseDouble(cartModel.getValueAt(r, 1).toString());
                int    qty    = Integer.parseInt(cartModel.getValueAt(r, 2).toString());
                double sub    = Double.parseDouble(cartModel.getValueAt(r, 3).toString());

                int pId = -1;
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT id FROM products WHERE name = ?")) {
                    ps.setString(1, pName);
                    ResultSet rs = ps.executeQuery();
                    if (rs.next()) pId = rs.getInt("id");
                }
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO order_details (order_id, product_id, product_name, " +
                        "unit_price, quantity, subtotal) VALUES (?, ?, ?, ?, ?, ?)")) {
                    ps.setString(1, orderId); ps.setInt(2, pId);
                    ps.setString(3, pName);  ps.setDouble(4, uPrice);
                    ps.setInt(5, qty);        ps.setDouble(6, sub);
                    ps.executeUpdate();
                }
                if (pId != -1) {
                    try (PreparedStatement ps = con.prepareStatement(
                            "UPDATE products SET stock = stock - ? WHERE id = ?")) {
                        ps.setInt(1, qty); ps.setInt(2, pId); ps.executeUpdate();
                    }
                }
            }

            con.commit(); con.setAutoCommit(true);

            JOptionPane.showMessageDialog(this,
                "✔  Order placed!\nOrder ID: " + orderId +
                (SessionManager.getInstance().isAdmin() ? "\nFor: " + cashier : ""),
                "Order Placed", JOptionPane.INFORMATION_MESSAGE);

            cartModel.setRowCount(0); recalcTotal(); loadProducts(); loadHistory();
            showStatus("✔  Order " + orderId + " placed for " + cashier + ".", GREEN_OK);

        } catch (Exception ex) {
            ex.printStackTrace();
            showStatus("Order failed: " + ex.getMessage(), RED_BTN);
        }
    }

    // ═════════════════════════════════════════════════════════════
    //  TAB 2 — ORDER HISTORY  (sortable + filterable + highlighted)
    // ═════════════════════════════════════════════════════════════

    private JPanel buildHistoryTab() {
        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setBackground(CREAM_LIGHT);
        p.setBorder(new EmptyBorder(12, 0, 0, 0));

        JPanel topCard = new JPanel(new BorderLayout());
        topCard.setBackground(WHITE);
        topCard.setBorder(new RoundedBorder(14));

        // Header
        JPanel topHead = new JPanel(new BorderLayout());
        topHead.setBackground(BROWN_DARK);
        topHead.setBorder(new EmptyBorder(10, 14, 10, 14));
        JLabel tl = new JLabel("📜  All Orders");
        tl.setFont(new Font("Serif", Font.BOLD, 14));
        tl.setForeground(GOLD);
        topHead.add(tl, BorderLayout.WEST);
        JButton ref = refreshBtn();
        ref.addActionListener(e -> { searchField.setText(""); loadHistory(); });
        topHead.add(ref, BorderLayout.EAST);
        topCard.add(topHead, BorderLayout.NORTH);

        // ② Filter bar
        JPanel filterBar = new JPanel(new BorderLayout(8, 0));
        filterBar.setBackground(new Color(248, 243, 236));
        filterBar.setBorder(new EmptyBorder(8, 14, 8, 14));
        JLabel searchIcon = new JLabel("🔍");
        searchIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        filterBar.add(searchIcon, BorderLayout.WEST);

        searchField = new JTextField();
        searchField.setFont(new Font("Tahoma", Font.PLAIN, 12));
        searchField.setBorder(new RoundedBorder(6));
        searchField.setToolTipText("Filter by Order ID, Customer, or Status");
        searchField.setText("Search orders…");
        searchField.setForeground(new Color(180, 150, 110));
        searchField.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                if (searchField.getText().equals("Search orders…")) {
                    searchField.setText(""); searchField.setForeground(BROWN_DARK);
                }
            }
            @Override public void focusLost(FocusEvent e) {
                if (searchField.getText().isEmpty()) {
                    searchField.setText("Search orders…");
                    searchField.setForeground(new Color(180, 150, 110));
                }
            }
        });
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e)  { applyFilter(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e)  { applyFilter(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { applyFilter(); }
        });
        filterBar.add(searchField, BorderLayout.CENTER);

        JLabel hint = new JLabel("Filters: Order ID · Customer · Status");
        hint.setFont(new Font("Tahoma", Font.ITALIC, 10));
        hint.setForeground(new Color(160, 120, 80));
        filterBar.add(hint, BorderLayout.EAST);
        topCard.add(filterBar, BorderLayout.CENTER);

        // ① Table + sorter
        // Col: 0=Order ID, 1=Customer, 2=Date, 3=Total(₱), 4=Status
        String[] hCols = { "Order ID", "Customer", "Date", "Total (₱)", "Status" };
        histModel = new DefaultTableModel(hCols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            @Override public Class<?> getColumnClass(int col) {
                return col == 3 ? Double.class : String.class;
            }
        };
        histSorter = new TableRowSorter<>(histModel);
        histTable  = new JTable(histModel);
        histTable.setRowSorter(histSorter);

        // ③④ Renderer: highlight + numeric alignment
        histTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (sel) { setBackground(ROW_SELECTED); setForeground(BROWN_DARK); }
                else     { setBackground(row % 2 == 0 ? ROW_EVEN : ROW_ODD); setForeground(BROWN_DARK); }
                setHorizontalAlignment(col == 3 ? SwingConstants.RIGHT : SwingConstants.LEFT);
                setBorder(new EmptyBorder(0, col == 3 ? 0 : 10, 0, col == 3 ? 10 : 0));
                return this;
            }
        });
        histTable.setDefaultRenderer(Double.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                if (v instanceof Double) v = String.format("%,.2f", (Double) v);
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (sel) { setBackground(ROW_SELECTED); setForeground(BROWN_DARK); }
                else     { setBackground(row % 2 == 0 ? ROW_EVEN : ROW_ODD); setForeground(BROWN_DARK); }
                setHorizontalAlignment(SwingConstants.RIGHT);
                setBorder(new EmptyBorder(0, 0, 0, 10));
                return this;
            }
        });

        styleHistTable(histTable);
        histTable.getColumnModel().getColumn(0).setPreferredWidth(140);
        histTable.getColumnModel().getColumn(1).setPreferredWidth(110);
        histTable.getColumnModel().getColumn(2).setPreferredWidth(150);
        histTable.getColumnModel().getColumn(3).setPreferredWidth(90);
        histTable.getColumnModel().getColumn(4).setPreferredWidth(90);

        histTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && histTable.getSelectedRow() >= 0) {
                int modelRow = histTable.convertRowIndexToModel(histTable.getSelectedRow());
                loadOrderDetails(histModel.getValueAt(modelRow, 0).toString());
            }
        });

        JScrollPane hs = new JScrollPane(histTable);
        hs.setBorder(null); hs.getViewport().setBackground(WHITE);
        topCard.add(hs, BorderLayout.SOUTH);

        JLabel hf = new JLabel("  Click a column header to sort  ·  Click a row to view its items below.");
        hf.setFont(new Font("Tahoma", Font.ITALIC, 10));
        hf.setForeground(new Color(160, 120, 80));
        hf.setBorder(new EmptyBorder(5, 8, 5, 8));
        JPanel footerWrap = new JPanel(new BorderLayout());
        footerWrap.setBackground(WHITE);
        footerWrap.add(hf, BorderLayout.WEST);
        topCard.remove(hs);
        topCard.add(hs, BorderLayout.CENTER);
        topCard.add(footerWrap, BorderLayout.SOUTH);

        // Bottom: order detail
        JPanel botCard = new JPanel(new BorderLayout());
        botCard.setBackground(WHITE);
        botCard.setBorder(new RoundedBorder(14));
        botCard.setPreferredSize(new Dimension(0, 190));

        JPanel botHead = new JPanel(new BorderLayout());
        botHead.setBackground(BROWN_MID);
        botHead.setBorder(new EmptyBorder(8, 14, 8, 14));
        JLabel bl = new JLabel("📦  Order Items");
        bl.setFont(new Font("Serif", Font.BOLD, 13));
        bl.setForeground(GOLD);
        botHead.add(bl, BorderLayout.WEST);
        botCard.add(botHead, BorderLayout.NORTH);

        String[] dCols = { "Product", "Unit Price (₱)", "Qty", "Subtotal (₱)" };
        histDetailModel = new DefaultTableModel(dCols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        histDetailTable = new JTable(histDetailModel);
        histDetailTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (sel) { setBackground(ROW_SELECTED); setForeground(BROWN_DARK); }
                else     { setBackground(row % 2 == 0 ? ROW_EVEN : ROW_ODD); setForeground(BROWN_DARK); }
                boolean isNumeric = col >= 1;
                setHorizontalAlignment(isNumeric ? SwingConstants.RIGHT : SwingConstants.LEFT);
                setBorder(new EmptyBorder(0, isNumeric ? 0 : 10, 0, isNumeric ? 10 : 0));
                return this;
            }
        });
        styleHistTable(histDetailTable);

        JScrollPane ds = new JScrollPane(histDetailTable);
        ds.setBorder(null); ds.getViewport().setBackground(WHITE);
        botCard.add(ds, BorderLayout.CENTER);

        SwingUtilities.invokeLater(this::loadHistory);
        p.add(topCard, BorderLayout.CENTER);
        p.add(botCard, BorderLayout.SOUTH);
        return p;
    }

    private void applyFilter() {
        String text = searchField.getText().trim();
        if (text.isEmpty() || text.equals("Search orders…")) { histSorter.setRowFilter(null); return; }
        try { histSorter.setRowFilter(RowFilter.regexFilter("(?i)" + text, 0, 1, 4)); }
        catch (java.util.regex.PatternSyntaxException ex) { /* ignore mid-typing */ }
    }

    private void loadHistory() {
        histModel.setRowCount(0);
        histDetailModel.setRowCount(0);
        try (Connection con = DBUtil.connect()) {
            if (con == null) return;
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT order_id, cashier, order_date, total, status " +
                    "FROM orders ORDER BY order_date DESC");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    histModel.addRow(new Object[]{
                        rs.getString("order_id"),
                        rs.getString("cashier"),      // cashier column holds the customer name
                        rs.getString("order_date"),
                        rs.getDouble("total"),
                        rs.getString("status")
                    });
                }
            }
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    private void loadOrderDetails(String orderId) {
        histDetailModel.setRowCount(0);
        try (Connection con = DBUtil.connect()) {
            if (con == null) return;
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT product_name, unit_price, quantity, subtotal " +
                    "FROM order_details WHERE order_id = ?")) {
                ps.setString(1, orderId);
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    histDetailModel.addRow(new Object[]{
                        rs.getString("product_name"),
                        String.format("%.2f", rs.getDouble("unit_price")),
                        rs.getInt("quantity"),
                        String.format("%.2f", rs.getDouble("subtotal"))
                    });
                }
            }
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    // ═════════════════════════════════════════════════════════════
    //  UI HELPERS
    // ═════════════════════════════════════════════════════════════

    private void showStatus(String msg, Color color) {
        lblStatus.setText("  " + msg); lblStatus.setForeground(color);
    }

    private JButton roundIconBtn(String text) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground()); g2.fillOval(0, 0, getWidth(), getHeight()); g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(new Font("Tahoma", Font.BOLD, 16)); b.setForeground(WHITE);
        b.setBackground(BROWN_ACCENT); b.setPreferredSize(new Dimension(30, 30));
        b.setContentAreaFilled(false); b.setBorderPainted(false); b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JButton actionBtn(String text, Color bg, Color fg) {
        JButton b = new JButton(text);
        b.setFont(new Font("Tahoma", Font.BOLD, 11));
        b.setBackground(bg); b.setForeground(fg);
        b.setFocusPainted(false); b.setBorder(new RoundedBorder(8));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JButton refreshBtn() {
        JButton b = new JButton("⟳ Refresh");
        b.setFont(new Font("Tahoma", Font.PLAIN, 11));
        b.setForeground(GOLD); b.setBackground(BROWN_DARK);
        b.setBorderPainted(false); b.setContentAreaFilled(false); b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void styleHistTable(JTable table) {
        table.setFont(new Font("Tahoma", Font.PLAIN, 12));
        table.setRowHeight(28); table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(ROW_SELECTED);
        table.setSelectionForeground(BROWN_DARK);
        table.setBackground(WHITE); table.setFillsViewportHeight(true);
        JTableHeader th = table.getTableHeader();
        th.setFont(new Font("Tahoma", Font.BOLD, 11));
        th.setBackground(CREAM_MID); th.setForeground(BROWN_DARK);
        th.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, CREAM_MID));
        th.setReorderingAllowed(false);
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
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (!sel) c.setBackground(row % 2 == 0 ? WHITE : new Color(253, 248, 242));
                ((JLabel) c).setBorder(new EmptyBorder(0, 10, 0, 10));
                return c;
            }
        });
    }
}