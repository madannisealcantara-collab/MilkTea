package Dannise;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

@SuppressWarnings("unused")
public class Dashboard extends JFrame {

    private static final long serialVersionUID = 1L;

    // ── Dark Mode State ───────────────────────────────────────────
    private boolean darkMode = false;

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
    private static final Color DARK_BG        = new Color(18,  18,  18);
    private static final Color DARK_SURFACE   = new Color(30,  30,  30);
    private static final Color DARK_SURFACE2  = new Color(42,  42,  42);
    private static final Color DARK_BORDER    = new Color(60,  60,  60);
    private static final Color DARK_TEXT      = new Color(220, 220, 220);
    private static final Color DARK_SUBTEXT   = new Color(160, 160, 160);
    private static final Color DARK_ACCENT    = new Color(210, 110, 50);
    private static final Color DARK_SIDEBAR   = new Color(25,  25,  25);
    private static final Color DARK_GOLD      = new Color(255, 190, 100);

    // ── Card names ────────────────────────────────────────────────
    private static final String CARD_HOME      = "HOME";
    private static final String CARD_ORDERS    = "ORDERS";
    private static final String CARD_PRODUCTS  = "PRODUCTS";
    private static final String CARD_CUSTOMERS = "CUSTOMERS";
    private static final String CARD_REPORTS   = "REPORTS";

    // ── State ─────────────────────────────────────────────────────
    private CardLayout        cardLayout;
    private JPanel            contentArea;
    private JLabel            lblDateTime;
    private JButton           activeBtn;
    private javax.swing.Timer clockTimer;
    private JButton           btnThemeToggle;
    private JPanel            topBar;
    private JPanel            sidebar;
    private ReportPanel       reportPanel;
    private OrderPanel        orderPanel;

    // Products
    private JTextField        prodTxtName, prodTxtPrice, prodTxtStock;
    private JLabel            prodErrName, prodErrPrice, prodErrStock, prodErrGeneral;
    private JTable            prodTable;
    private DefaultTableModel prodTableModel;
    private int               prodSelectedId = -1;

    // Customers
    private JTextField        custTxtName, custTxtContact, custTxtAddress;
    private JLabel            custErrName, custErrContact, custErrAddress, custErrGeneral;
    private JTable            custTable;
    private DefaultTableModel custTableModel;
    private int               custSelectedId = -1;
    private JTable            custOrderTable;
    private DefaultTableModel custOrderModel;

    // ── Theme helpers ─────────────────────────────────────────────
    public Color bg()        { return darkMode ? DARK_BG        : CREAM_LIGHT; }
    public Color surface()   { return darkMode ? DARK_SURFACE   : WHITE;       }
    public Color surface2()  { return darkMode ? DARK_SURFACE2  : CREAM_MID;   }
    public Color border()    { return darkMode ? DARK_BORDER    : CREAM_MID;   }
    public Color text()      { return darkMode ? DARK_TEXT      : BROWN_DARK;  }
    public Color subtext()   { return darkMode ? DARK_SUBTEXT   : BROWN_MID;   }
    public Color accent()    { return darkMode ? DARK_ACCENT    : BROWN_ACCENT;}
    public Color sidebarBg() { return darkMode ? DARK_SIDEBAR   : BROWN_DARK;  }
    public Color gold()      { return darkMode ? DARK_GOLD      : GOLD;        }
    public boolean isDark()  { return darkMode; }

    // ═════════════════════════════════════════════════════════════
    //  CONSTRUCTOR
    // ═════════════════════════════════════════════════════════════

    public Dashboard() {
        String username = SessionManager.getInstance().getUsername();
        if (username == null) username = "Guest";

        setTitle("Boba Bliss \u2013 Dashboard");
        setSize(1100, 700);
        setMinimumSize(new Dimension(950, 600));
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(0, 0));

        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { confirmLogout(); }
        });

        topBar = buildTopBar();
        add(topBar,                 BorderLayout.NORTH);
        add(buildContent(username), BorderLayout.CENTER);
        sidebar = buildSidebar(username);
        add(sidebar,                BorderLayout.WEST);

        startClock();
        setVisible(true);
    }

    // ═════════════════════════════════════════════════════════════
    //  THEME TOGGLE
    // ═════════════════════════════════════════════════════════════

    private void toggleTheme() {
        darkMode = !darkMode;
        applyTheme();
    }

    private void applyTheme() {
        // Update toggle button
        btnThemeToggle.setText(darkMode ? "\u2600 Light" : "\uD83C\uDF19 Dark");
        btnThemeToggle.setBackground(darkMode ? DARK_SURFACE2 : CREAM_MID);
        btnThemeToggle.setForeground(darkMode ? DARK_TEXT     : BROWN_DARK);

        // Top bar
        topBar.setBackground(surface());
        for (Component c : topBar.getComponents()) {
            c.setBackground(surface());
            if (c instanceof JLabel) ((JLabel)c).setForeground(text());
        }
        lblDateTime.setForeground(subtext());

        // Content area
        contentArea.setBackground(bg());
        repaintAllCards();

        // Sidebar
        applyThemeToSidebar();

        // Notify sub-panels
        if (reportPanel != null) reportPanel.applyTheme(this);

        SwingUtilities.updateComponentTreeUI(this);
        repaint();
    }

    private void applyThemeToSidebar() {
        sidebar.setBackground(sidebarBg());
        for (Component comp : sidebar.getComponents()) {
            if (comp instanceof JPanel) {
                JPanel p = (JPanel) comp;
                p.setBackground(darkMode ? new Color(15, 15, 15) : new Color(45, 20, 3));
                for (Component inner : p.getComponents()) {
                    inner.setBackground(darkMode ? new Color(15, 15, 15) : new Color(45, 20, 3));
                    if (inner instanceof JLabel) {
                        JLabel lbl = (JLabel) inner;
                        String txt = lbl.getText();
                        // Role label
                        if (txt.equals("Staff")) lbl.setForeground(darkMode ? DARK_SUBTEXT : new Color(197, 140, 90));
                        else lbl.setForeground(gold());
                    }
                }
            } else if (comp instanceof JButton) {
                JButton btn = (JButton) comp;
                if (btn == activeBtn) {
                    btn.setBackground(accent());
                    btn.setForeground(WHITE);
                } else if (btn.getBackground().equals(new Color(140, 40, 40))) {
                    // logout — keep red
                } else {
                    btn.setBackground(sidebarBg());
                    btn.setForeground(darkMode ? DARK_SUBTEXT : new Color(210, 185, 155));
                }
            }
        }
        sidebar.repaint();
    }

    private void repaintAllCards() {
        for (Component c : contentArea.getComponents()) {
            if (c instanceof JPanel) {
                applyThemeToPanel((JPanel) c);
            }
        }
    }

    private void applyThemeToPanel(JPanel panel) {
        panel.setBackground(bg());
        for (Component c : panel.getComponents()) {
            if (c instanceof JPanel)     applyThemeToPanel((JPanel) c);
            else if (c instanceof JLabel) {
                JLabel l = (JLabel) c;
                // only update plain labels, not error labels (they manage their own color)
                if (!l.getForeground().equals(RED_BTN) && !l.getForeground().equals(GREEN_OK))
                    l.setForeground(text());
            }
            else if (c instanceof JScrollPane) {
                JScrollPane sp = (JScrollPane) c;
                sp.getViewport().setBackground(surface());
                Component view = sp.getViewport().getView();
                if (view instanceof JTable) applyThemeToTable((JTable) view);
            }
            else if (c instanceof JTable) applyThemeToTable((JTable) c);
        }
    }

    private void applyThemeToTable(JTable table) {
        table.setBackground(surface());
        table.setForeground(text());
        table.setGridColor(border());
        table.getTableHeader().setBackground(surface2());
        table.getTableHeader().setForeground(text());
        table.setSelectionBackground(darkMode ? new Color(80, 50, 20) : new Color(255, 228, 200));
        table.setSelectionForeground(text());
    }

    // ═════════════════════════════════════════════════════════════
    //  TOP BAR
    // ═════════════════════════════════════════════════════════════

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(WHITE);
        bar.setPreferredSize(new Dimension(0, 52));
        bar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, CREAM_MID));

        JLabel appName = new JLabel("  \uD83E\uDDB6  Boba Bliss  \u00B7  Milk Tea Ordering System");
        appName.setFont(new Font("Serif", Font.BOLD, 16));
        appName.setForeground(BROWN_DARK);
        bar.add(appName, BorderLayout.WEST);

        // Right side: date-time + theme toggle
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightPanel.setOpaque(false);

        // Theme toggle button
        btnThemeToggle = new JButton("\uD83C\uDF19 Dark");
        btnThemeToggle.setFont(new Font("Segoe UI Emoji", Font.BOLD, 11));
        btnThemeToggle.setBackground(CREAM_MID);
        btnThemeToggle.setForeground(BROWN_DARK);
        btnThemeToggle.setFocusPainted(false);
        btnThemeToggle.setBorder(new RoundedBorder(20));
        btnThemeToggle.setPreferredSize(new Dimension(90, 30));
        btnThemeToggle.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnThemeToggle.addActionListener(e -> toggleTheme());
        // Hover effect
        btnThemeToggle.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                btnThemeToggle.setBackground(darkMode ? DARK_ACCENT : BROWN_ACCENT);
                btnThemeToggle.setForeground(WHITE);
            }
            @Override public void mouseExited(MouseEvent e) {
                btnThemeToggle.setBackground(darkMode ? DARK_SURFACE2 : CREAM_MID);
                btnThemeToggle.setForeground(darkMode ? DARK_TEXT : BROWN_DARK);
            }
        });

        lblDateTime = new JLabel("", SwingConstants.RIGHT);
        lblDateTime.setFont(new Font("Tahoma", Font.PLAIN, 12));
        lblDateTime.setForeground(BROWN_MID);
        lblDateTime.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        lblDateTime.setToolTipText("Click to open calendar");
        lblDateTime.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { showCalendar(); }
            @Override public void mouseEntered(MouseEvent e) { lblDateTime.setForeground(accent()); }
            @Override public void mouseExited(MouseEvent e)  { lblDateTime.setForeground(subtext()); }
        });

        rightPanel.add(btnThemeToggle);
        rightPanel.add(lblDateTime);
        rightPanel.add(Box.createHorizontalStrut(8));
        bar.add(rightPanel, BorderLayout.EAST);
        return bar;
    }

    // ═════════════════════════════════════════════════════════════
    //  SIDEBAR
    // ═════════════════════════════════════════════════════════════

    private JPanel buildSidebar(String username) {
        JPanel sb = new JPanel();
        sb.setLayout(new BoxLayout(sb, BoxLayout.Y_AXIS));
        sb.setBackground(BROWN_DARK);
        sb.setPreferredSize(new Dimension(200, 0));

        JPanel userBlock = new JPanel();
        userBlock.setLayout(new BoxLayout(userBlock, BoxLayout.Y_AXIS));
        userBlock.setBackground(new Color(45, 20, 3));
        userBlock.setMaximumSize(new Dimension(200, 100));
        userBlock.setAlignmentX(Component.CENTER_ALIGNMENT);
        userBlock.setBorder(new EmptyBorder(20, 0, 20, 0));

        JLabel avatar = new JLabel("\uD83D\uDC64", SwingConstants.CENTER);
        avatar.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 30));
        avatar.setAlignmentX(Component.CENTER_ALIGNMENT);
        userBlock.add(avatar);

        JLabel lblUser = new JLabel(username, SwingConstants.CENTER);
        lblUser.setFont(new Font("Tahoma", Font.BOLD, 13));
        lblUser.setForeground(GOLD);
        lblUser.setAlignmentX(Component.CENTER_ALIGNMENT);
        userBlock.add(lblUser);

        JLabel lblRole = new JLabel("Staff", SwingConstants.CENTER);
        lblRole.setFont(new Font("Tahoma", Font.PLAIN, 10));
        lblRole.setForeground(new Color(197, 140, 90));
        lblRole.setAlignmentX(Component.CENTER_ALIGNMENT);
        userBlock.add(lblRole);

        sb.add(userBlock);
        sb.add(Box.createVerticalStrut(10));

        String[][] navItems = {
            { "\uD83C\uDFE0", "Home",      CARD_HOME      },
            { "\uD83D\uDCCB", "Orders",    CARD_ORDERS    },
            { "\uD83E\uDDB6", "Products",  CARD_PRODUCTS  },
            { "\uD83D\uDC65", "Customers", CARD_CUSTOMERS },
            { "\uD83D\uDCCA", "Reports",   CARD_REPORTS   },
        };

        JButton firstBtn = null;
        for (String[] item : navItems) {
            JButton btn = makeNavButton(item[0], item[1], item[2]);
            sb.add(btn);
            sb.add(Box.createVerticalStrut(2));
            if (firstBtn == null) firstBtn = btn;
        }

        sb.add(Box.createVerticalGlue());

        JButton btnLogout = makeNavButton("\uD83D\uDEAA", "Logout", "LOGOUT");
        btnLogout.setBackground(new Color(140, 40, 40));
        btnLogout.addActionListener(e -> confirmLogout());
        sb.add(btnLogout);
        sb.add(Box.createVerticalStrut(12));

        if (firstBtn != null) firstBtn.doClick();
        return sb;
    }

    private JButton makeNavButton(String icon, String label, String card) {
        JButton btn = new JButton(icon + "  " + label) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getBackground().equals(accent())) {
                    g2.setColor(accent());
                    g2.fill(new RoundRectangle2D.Float(4, 2, getWidth()-8, getHeight()-4, 10, 10));
                }
                super.paintComponent(g);
                g2.dispose();
            }
        };
        btn.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        btn.setForeground(new Color(210, 185, 155));
        btn.setBackground(BROWN_DARK);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(new EmptyBorder(10, 18, 10, 18));
        btn.setMaximumSize(new Dimension(200, 46));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                if (btn != activeBtn) btn.setForeground(WHITE);
            }
            @Override public void mouseExited(MouseEvent e) {
                if (btn != activeBtn) btn.setForeground(darkMode ? DARK_SUBTEXT : new Color(210, 185, 155));
            }
        });

        if (!card.equals("LOGOUT")) {
            btn.addActionListener(e -> switchCard(card, btn));
        }
        return btn;
    }

    private void switchCard(String card, JButton btn) {
        if (activeBtn != null) {
            activeBtn.setBackground(sidebarBg());
            activeBtn.setForeground(darkMode ? DARK_SUBTEXT : new Color(210, 185, 155));
            activeBtn.setContentAreaFilled(false);
        }
        activeBtn = btn;
        btn.setBackground(accent());
        btn.setForeground(WHITE);
        btn.setContentAreaFilled(false);
        cardLayout.show(contentArea, card);
        btn.repaint();
    }

    // ═════════════════════════════════════════════════════════════
    //  CONTENT AREA
    // ═════════════════════════════════════════════════════════════

    private JPanel buildContent(String username) {
        cardLayout  = new CardLayout();
        contentArea = new JPanel(cardLayout);
        contentArea.setBackground(CREAM_LIGHT);

        orderPanel  = new OrderPanel(this);
        reportPanel = new ReportPanel(this);

        contentArea.add(buildHomePanel(username), CARD_HOME);
        contentArea.add(orderPanel,               CARD_ORDERS);
        contentArea.add(buildProductsPanel(),     CARD_PRODUCTS);
        contentArea.add(buildCustomersPanel(),    CARD_CUSTOMERS);
        contentArea.add(reportPanel,              CARD_REPORTS);

        return contentArea;
    }

    // ═════════════════════════════════════════════════════════════
    //  HOME PANEL
    // ═════════════════════════════════════════════════════════════

    private JPanel buildHomePanel(String username) {
        JPanel p = new JPanel(null);
        p.setBackground(CREAM_LIGHT);

        JLabel welcome = new JLabel("Welcome back, " + username + "! \uD83D\uDC4B");
        welcome.setFont(new Font("Serif", Font.BOLD, 26));
        welcome.setForeground(BROWN_DARK);
        welcome.setBounds(36, 36, 700, 38);
        p.add(welcome);

        JLabel sub = new JLabel("Here's what's happening at Boba Bliss today.");
        sub.setFont(new Font("Tahoma", Font.PLAIN, 13));
        sub.setForeground(BROWN_MID);
        sub.setBounds(38, 76, 600, 20);
        p.add(sub);

        JSeparator sep = new JSeparator();
        sep.setForeground(CREAM_MID);
        sep.setBounds(36, 108, 750, 2);
        p.add(sep);

        String[][] stats = {
            { "\uD83D\uDCCB", "Orders Today",    "\u2014" },
            { "\uD83E\uDDB6", "Items in Menu",   "\u2014" },
            { "\uD83D\uDC65", "Total Customers", "\u2014" },
            { "\uD83D\uDCB0", "Revenue Today",   "\u2014" },
        };
        int sx = 36, sy = 128;
        for (String[] s : stats) {
            p.add(buildStatCard(s[0], s[1], s[2], sx, sy));
            sx += 182;
        }

        JLabel qaTitle = new JLabel("Quick Actions");
        qaTitle.setFont(new Font("Tahoma", Font.BOLD, 13));
        qaTitle.setForeground(BROWN_DARK);
        qaTitle.setBounds(36, 258, 200, 20);
        p.add(qaTitle);

        String[][] actions = {
            { "New Order",    CARD_ORDERS    },
            { "Add Product",  CARD_PRODUCTS  },
            { "Add Customer", CARD_CUSTOMERS },
            { "View Reports", CARD_REPORTS   },
        };
        int ax = 36;
        for (String[] a : actions) {
            JButton qb = new JButton(a[0]);
            qb.setBounds(ax, 284, 150, 36);
            qb.setFont(new Font("Tahoma", Font.BOLD, 11));
            qb.setBackground(BROWN_ACCENT);
            qb.setForeground(WHITE);
            qb.setFocusPainted(false);
            qb.setBorder(new RoundedBorder(8));
            qb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            String card = a[1];
            qb.addActionListener(e -> cardLayout.show(contentArea, card));
            p.add(qb);
            ax += 162;
        }

        JTextArea info = new JTextArea(
            "  \uD83D\uDCA1  Tip: Click the date & time in the top-right corner to open the calendar.\n" +
            "  Use the sidebar to navigate between modules.\n" +
            "  All sessions are tracked securely \u2014 remember to logout when done."
        );
        info.setEditable(false);
        info.setFont(new Font("Tahoma", Font.PLAIN, 12));
        info.setForeground(BROWN_MID);
        info.setBackground(new Color(255, 248, 238));
        info.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(10), new EmptyBorder(10, 8, 10, 8)));
        info.setBounds(36, 344, 740, 72);
        p.add(info);

        return p;
    }

    private JPanel buildStatCard(String icon, String label, String value, int x, int y) {
        JPanel card = new JPanel(null);
        card.setBounds(x, y, 168, 112);
        card.setBackground(WHITE);
        card.setBorder(new RoundedBorder(12));

        JLabel ico = new JLabel(icon, SwingConstants.LEFT);
        ico.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 26));
        ico.setBounds(14, 12, 40, 34);
        card.add(ico);

        JLabel val = new JLabel(value, SwingConstants.LEFT);
        val.setFont(new Font("Serif", Font.BOLD, 28));
        val.setForeground(BROWN_DARK);
        val.setBounds(14, 46, 140, 34);
        card.add(val);

        JLabel lbl = new JLabel(label, SwingConstants.LEFT);
        lbl.setFont(new Font("Tahoma", Font.PLAIN, 11));
        lbl.setForeground(new Color(150, 110, 70));
        lbl.setBounds(14, 82, 140, 16);
        card.add(lbl);

        return card;
    }

    // ═════════════════════════════════════════════════════════════
    //  PRODUCTS PANEL
    // ═════════════════════════════════════════════════════════════

    private JPanel buildProductsPanel() {
        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(CREAM_LIGHT);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, CREAM_MID),
            new EmptyBorder(14, 24, 14, 24)));
        JLabel hTitle = new JLabel("\uD83E\uDDB6  Product Management");
        hTitle.setFont(new Font("Serif", Font.BOLD, 22));
        hTitle.setForeground(BROWN_DARK);
        header.add(hTitle, BorderLayout.WEST);
        JLabel hSub = new JLabel("Add, update, or remove menu items from your catalogue.");
        hSub.setFont(new Font("Tahoma", Font.PLAIN, 11));
        hSub.setForeground(BROWN_MID);
        header.add(hSub, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(16, 0));
        center.setBackground(CREAM_LIGHT);
        center.setBorder(new EmptyBorder(20, 24, 20, 24));
        center.add(buildProdFormCard(),  BorderLayout.WEST);
        center.add(buildProdTableCard(), BorderLayout.CENTER);
        root.add(center, BorderLayout.CENTER);

        SwingUtilities.invokeLater(this::prodLoadAll);
        return root;
    }

    private JPanel buildProdFormCard() {
        JPanel card = new JPanel(null);
        card.setPreferredSize(new Dimension(280, 0));
        card.setBackground(WHITE);
        card.setBorder(new RoundedBorder(14));

        int y = 20;
        JLabel heading = new JLabel("Product Details");
        heading.setFont(new Font("Serif", Font.BOLD, 16));
        heading.setForeground(BROWN_DARK);
        heading.setBounds(18, y, 244, 24);
        card.add(heading);
        y += 34;

        JSeparator sep = new JSeparator();
        sep.setForeground(CREAM_MID);
        sep.setBounds(18, y, 244, 2);
        card.add(sep);
        y += 12;

        card.add(fieldLabel("PRODUCT NAME", 18, y));
        prodTxtName = styledField(18, y + 16, 244);
        card.add(prodTxtName);
        prodErrName = errLabel(18, y + 48);
        card.add(prodErrName);
        y += 66;

        card.add(fieldLabel("PRICE (\u20B1)", 18, y));
        prodTxtPrice = styledField(18, y + 16, 244);
        card.add(prodTxtPrice);
        prodErrPrice = errLabel(18, y + 48);
        card.add(prodErrPrice);
        y += 66;

        card.add(fieldLabel("STOCK QTY", 18, y));
        prodTxtStock = styledField(18, y + 16, 244);
        card.add(prodTxtStock);
        prodErrStock = errLabel(18, y + 48);
        card.add(prodErrStock);
        y += 66;

        prodErrGeneral = new JLabel();
        prodErrGeneral.setFont(new Font("Tahoma", Font.BOLD, 10));
        prodErrGeneral.setForeground(RED_BTN);
        prodErrGeneral.setBounds(18, y, 244, 16);
        card.add(prodErrGeneral);
        y += 22;

        JButton btnAdd    = actionBtn("+ Add",        GREEN_OK,     WHITE);
        JButton btnUpdate = actionBtn("\u270E Update", BROWN_ACCENT, WHITE);
        JButton btnDelete = actionBtn("\u2715 Delete", RED_BTN,      WHITE);
        JButton btnClear  = actionBtn("\u27F3 Clear",  CREAM_MID,    BROWN_DARK);

        btnAdd.setBounds(18, y, 112, 36);    btnUpdate.setBounds(138, y, 124, 36);
        y += 44;
        btnDelete.setBounds(18, y, 112, 36); btnClear.setBounds(138, y, 124, 36);
        y += 52;

        card.add(btnAdd); card.add(btnUpdate); card.add(btnDelete); card.add(btnClear);
        card.setPreferredSize(new Dimension(280, y));

        btnAdd.addActionListener(e    -> prodGuardedAction("Add",    this::prodDoAdd));
        btnUpdate.addActionListener(e -> prodGuardedAction("Update", this::prodDoUpdate));
        btnDelete.addActionListener(e -> prodGuardedAction("Delete", this::prodDoDelete));
        btnClear.addActionListener(e  -> prodClearForm());
        return card;
    }

    private JPanel buildProdTableCard() {
        JPanel card = new JPanel(new BorderLayout(0, 0));
        card.setBackground(WHITE);
        card.setBorder(new RoundedBorder(14));

        JPanel tableHead = new JPanel(new BorderLayout());
        tableHead.setBackground(BROWN_DARK);
        tableHead.setBorder(new EmptyBorder(10, 16, 10, 16));
        JLabel tl = new JLabel("Product Catalogue");
        tl.setFont(new Font("Serif", Font.BOLD, 15));
        tl.setForeground(GOLD);
        tableHead.add(tl, BorderLayout.WEST);
        JButton ref = refreshBtn();
        ref.addActionListener(e -> prodLoadAll());
        tableHead.add(ref, BorderLayout.EAST);
        card.add(tableHead, BorderLayout.NORTH);

        String[] cols = { "ID", "Product Name", "Price (\u20B1)", "Stock" };
        prodTableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            @Override public Class<?> getColumnClass(int c) {
                return c == 0 ? Integer.class : c == 2 ? Double.class
                     : c == 3 ? Integer.class : String.class;
            }
        };

        prodTable = new JTable(prodTableModel);
        styleTable(prodTable);
        prodTable.getColumnModel().getColumn(0).setMinWidth(0);
        prodTable.getColumnModel().getColumn(0).setMaxWidth(0);
        prodTable.getColumnModel().getColumn(0).setWidth(0);
        prodTable.getColumnModel().getColumn(1).setPreferredWidth(220);
        prodTable.getColumnModel().getColumn(2).setPreferredWidth(110);
        prodTable.getColumnModel().getColumn(3).setPreferredWidth(90);

        prodTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && prodTable.getSelectedRow() >= 0) {
                int row = prodTable.getSelectedRow();
                prodSelectedId = (int) prodTableModel.getValueAt(row, 0);
                prodTxtName.setText(prodTableModel.getValueAt(row, 1).toString());
                prodTxtPrice.setText(prodTableModel.getValueAt(row, 2).toString());
                prodTxtStock.setText(prodTableModel.getValueAt(row, 3).toString());
                prodClearErrors();
            }
        });

        JScrollPane scroll = new JScrollPane(prodTable);
        scroll.setBorder(null); scroll.getViewport().setBackground(WHITE);
        card.add(scroll, BorderLayout.CENTER);

        JLabel footer = new JLabel("  Click a row to select a product.");
        footer.setFont(new Font("Tahoma", Font.ITALIC, 10));
        footer.setForeground(new Color(160, 120, 80));
        footer.setBorder(new EmptyBorder(6, 8, 6, 8));
        card.add(footer, BorderLayout.SOUTH);
        return card;
    }

    // ═════════════════════════════════════════════════════════════
    //  CUSTOMERS PANEL
    // ═════════════════════════════════════════════════════════════

    private JPanel buildCustomersPanel() {
        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(CREAM_LIGHT);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, CREAM_MID),
            new EmptyBorder(14, 24, 14, 24)));
        JLabel hTitle = new JLabel("\uD83D\uDC65  Customer Management");
        hTitle.setFont(new Font("Serif", Font.BOLD, 22));
        hTitle.setForeground(BROWN_DARK);
        header.add(hTitle, BorderLayout.WEST);
        JLabel hSub = new JLabel("Add, update, or remove customers and view their orders.");
        hSub.setFont(new Font("Tahoma", Font.PLAIN, 11));
        hSub.setForeground(BROWN_MID);
        header.add(hSub, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(16, 0));
        center.setBackground(CREAM_LIGHT);
        center.setBorder(new EmptyBorder(20, 24, 20, 24));
        center.add(buildCustFormCard(),   BorderLayout.WEST);
        center.add(buildCustRightPanel(), BorderLayout.CENTER);
        root.add(center, BorderLayout.CENTER);

        SwingUtilities.invokeLater(this::custLoadAll);
        return root;
    }

    private JPanel buildCustFormCard() {
        JPanel card = new JPanel(null);
        card.setPreferredSize(new Dimension(280, 0));
        card.setBackground(WHITE);
        card.setBorder(new RoundedBorder(14));

        int y = 20;
        JLabel heading = new JLabel("Customer Details");
        heading.setFont(new Font("Serif", Font.BOLD, 16));
        heading.setForeground(BROWN_DARK);
        heading.setBounds(18, y, 244, 24);
        card.add(heading);
        y += 34;

        JSeparator sep = new JSeparator();
        sep.setForeground(CREAM_MID);
        sep.setBounds(18, y, 244, 2);
        card.add(sep);
        y += 12;

        card.add(fieldLabel("FULL NAME", 18, y));
        custTxtName = styledField(18, y + 16, 244);
        card.add(custTxtName);
        custErrName = errLabel(18, y + 48);
        card.add(custErrName);
        y += 66;

        card.add(fieldLabel("CONTACT NO.", 18, y));
        custTxtContact = styledField(18, y + 16, 244);
        card.add(custTxtContact);
        custErrContact = errLabel(18, y + 48);
        card.add(custErrContact);
        y += 66;

        card.add(fieldLabel("ADDRESS", 18, y));
        custTxtAddress = styledField(18, y + 16, 244);
        card.add(custTxtAddress);
        custErrAddress = errLabel(18, y + 48);
        card.add(custErrAddress);
        y += 66;

        custErrGeneral = new JLabel();
        custErrGeneral.setFont(new Font("Tahoma", Font.BOLD, 10));
        custErrGeneral.setForeground(RED_BTN);
        custErrGeneral.setBounds(18, y, 244, 16);
        card.add(custErrGeneral);
        y += 22;

        JButton btnAdd    = actionBtn("+ Add",        GREEN_OK,     WHITE);
        JButton btnUpdate = actionBtn("\u270E Update", BROWN_ACCENT, WHITE);
        JButton btnDelete = actionBtn("\u2715 Delete", RED_BTN,      WHITE);
        JButton btnClear  = actionBtn("\u27F3 Clear",  CREAM_MID,    BROWN_DARK);

        btnAdd.setBounds(18, y, 112, 36);    btnUpdate.setBounds(138, y, 124, 36);
        y += 44;
        btnDelete.setBounds(18, y, 112, 36); btnClear.setBounds(138, y, 124, 36);
        y += 52;

        card.add(btnAdd); card.add(btnUpdate); card.add(btnDelete); card.add(btnClear);
        card.setPreferredSize(new Dimension(280, y));

        btnAdd.addActionListener(e    -> custGuardedAction("Add",    this::custDoAdd));
        btnUpdate.addActionListener(e -> custGuardedAction("Update", this::custDoUpdate));
        btnDelete.addActionListener(e -> custGuardedAction("Delete", this::custDoDelete));
        btnClear.addActionListener(e  -> custClearForm());
        return card;
    }

    private JPanel buildCustRightPanel() {
        JPanel right = new JPanel(new BorderLayout(0, 12));
        right.setBackground(CREAM_LIGHT);

        JPanel custCard = new JPanel(new BorderLayout(0, 0));
        custCard.setBackground(WHITE);
        custCard.setBorder(new RoundedBorder(14));

        JPanel tHead = new JPanel(new BorderLayout());
        tHead.setBackground(BROWN_DARK);
        tHead.setBorder(new EmptyBorder(10, 16, 10, 16));
        JLabel tl = new JLabel("Customer List");
        tl.setFont(new Font("Serif", Font.BOLD, 15));
        tl.setForeground(GOLD);
        tHead.add(tl, BorderLayout.WEST);
        JButton ref = refreshBtn();
        ref.addActionListener(e -> custLoadAll());
        tHead.add(ref, BorderLayout.EAST);
        custCard.add(tHead, BorderLayout.NORTH);

        String[] custCols = { "ID", "Name", "Contact", "Address" };
        custTableModel = new DefaultTableModel(custCols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            @Override public Class<?> getColumnClass(int c) {
                return c == 0 ? Integer.class : String.class;
            }
        };

        custTable = new JTable(custTableModel);
        styleTable(custTable);
        custTable.getColumnModel().getColumn(0).setMinWidth(0);
        custTable.getColumnModel().getColumn(0).setMaxWidth(0);
        custTable.getColumnModel().getColumn(0).setWidth(0);
        custTable.getColumnModel().getColumn(1).setPreferredWidth(160);
        custTable.getColumnModel().getColumn(2).setPreferredWidth(110);
        custTable.getColumnModel().getColumn(3).setPreferredWidth(240);

        custTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && custTable.getSelectedRow() >= 0) {
                int row = custTable.getSelectedRow();
                custSelectedId = (int) custTableModel.getValueAt(row, 0);
                custTxtName.setText(custTableModel.getValueAt(row, 1).toString());
                custTxtContact.setText(custTableModel.getValueAt(row, 2).toString());
                custTxtAddress.setText(custTableModel.getValueAt(row, 3).toString());
                custClearErrors();
                custLoadOrders(custSelectedId);
            }
        });

        JScrollPane cs = new JScrollPane(custTable);
        cs.setBorder(null); cs.getViewport().setBackground(WHITE);
        custCard.add(cs, BorderLayout.CENTER);

        JLabel cf = new JLabel("  Click a row to select a customer and view their orders.");
        cf.setFont(new Font("Tahoma", Font.ITALIC, 10));
        cf.setForeground(new Color(160, 120, 80));
        cf.setBorder(new EmptyBorder(6, 8, 6, 8));
        custCard.add(cf, BorderLayout.SOUTH);

        JPanel ordCard = new JPanel(new BorderLayout(0, 0));
        ordCard.setBackground(WHITE);
        ordCard.setBorder(new RoundedBorder(14));
        ordCard.setPreferredSize(new Dimension(0, 195));

        JPanel oHead = new JPanel(new BorderLayout());
        oHead.setBackground(BROWN_MID);
        oHead.setBorder(new EmptyBorder(8, 16, 8, 16));
        JLabel ol = new JLabel("\uD83D\uDCCB  Orders Linked to Selected Customer");
        ol.setFont(new Font("Serif", Font.BOLD, 13));
        ol.setForeground(GOLD);
        oHead.add(ol, BorderLayout.WEST);
        ordCard.add(oHead, BorderLayout.NORTH);

        String[] ordCols = { "Order ID", "Date", "Total (\u20B1)", "Status" };
        custOrderModel = new DefaultTableModel(ordCols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        custOrderTable = new JTable(custOrderModel);
        styleTable(custOrderTable);
        custOrderTable.getColumnModel().getColumn(0).setPreferredWidth(70);
        custOrderTable.getColumnModel().getColumn(1).setPreferredWidth(140);
        custOrderTable.getColumnModel().getColumn(2).setPreferredWidth(100);
        custOrderTable.getColumnModel().getColumn(3).setPreferredWidth(100);

        JScrollPane os = new JScrollPane(custOrderTable);
        os.setBorder(null); os.getViewport().setBackground(WHITE);
        ordCard.add(os, BorderLayout.CENTER);

        JLabel of = new JLabel("  Select a customer above to view their order history.");
        of.setFont(new Font("Tahoma", Font.ITALIC, 10));
        of.setForeground(new Color(160, 120, 80));
        of.setBorder(new EmptyBorder(5, 8, 5, 8));
        ordCard.add(of, BorderLayout.SOUTH);

        right.add(custCard, BorderLayout.CENTER);
        right.add(ordCard,  BorderLayout.SOUTH);
        return right;
    }

    // ── Password guard / CRUD methods (unchanged) ─────────────────

    private void custGuardedAction(String actionName, Runnable action) {
        String username = SessionManager.getInstance().getUsername();
        if (username == null) { custErrGeneral.setText("No active session."); return; }
        if (showPasswordDialog("Confirm: " + actionName, username,
                               "Enter your password to " + actionName.toLowerCase() + ":")) {
            action.run();
        }
    }

    private void prodGuardedAction(String actionName, Runnable action) {
        String username = SessionManager.getInstance().getUsername();
        if (username == null) { prodErrGeneral.setText("No active session."); return; }
        if (showPasswordDialog("Confirm: " + actionName, username,
                               "Enter your password to " + actionName.toLowerCase() + ":")) {
            action.run();
        }
    }

    private boolean showPasswordDialog(String title, String username, String prompt) {
        JDialog dlg = new JDialog(this, title, true);
        dlg.setSize(340, 210); dlg.setResizable(false);
        dlg.setLocationRelativeTo(this);
        dlg.getContentPane().setLayout(null);
        dlg.getContentPane().setBackground(bg());

        JLabel lbl = new JLabel(prompt, SwingConstants.CENTER);
        lbl.setFont(new Font("Tahoma", Font.BOLD, 12)); lbl.setForeground(text());
        lbl.setBounds(20, 20, 300, 20); dlg.add(lbl);

        JLabel sublbl = new JLabel("Logged in as:  " + username, SwingConstants.CENTER);
        sublbl.setFont(new Font("Tahoma", Font.PLAIN, 10)); sublbl.setForeground(subtext());
        sublbl.setBounds(20, 44, 300, 16); dlg.add(sublbl);

        JPasswordField pwField = new JPasswordField();
        pwField.setBounds(40, 70, 260, 30);
        pwField.setFont(new Font("Tahoma", Font.PLAIN, 13));
        pwField.setBorder(new RoundedBorder(8));
        if (darkMode) { pwField.setBackground(DARK_SURFACE2); pwField.setForeground(DARK_TEXT); }
        dlg.add(pwField);

        JLabel errLbl = new JLabel("", SwingConstants.CENTER);
        errLbl.setFont(new Font("Tahoma", Font.PLAIN, 10)); errLbl.setForeground(RED_BTN);
        errLbl.setBounds(20, 103, 300, 14); dlg.add(errLbl);

        JButton btnConfirm = actionBtn("Confirm", accent(), WHITE);
        JButton btnCancel  = actionBtn("Cancel",  darkMode ? DARK_SURFACE2 : CREAM_MID,
                                                  darkMode ? DARK_TEXT : BROWN_DARK);
        btnConfirm.setBounds(55, 124, 100, 34);
        btnCancel.setBounds(165, 124, 100, 34);
        dlg.add(btnConfirm); dlg.add(btnCancel);

        final boolean[] confirmed = { false };
        Runnable verify = () -> {
            String entered = new String(pwField.getPassword());
            if (entered.isEmpty()) { errLbl.setText("Password is required."); return; }
            String hashed = PasswordUtil.hash(entered);
            try (Connection con = DBUtil.connect()) {
                if (con == null) { errLbl.setText("DB connection failed."); return; }
                try (PreparedStatement pst = con.prepareStatement(
                        "SELECT username FROM users WHERE username = ? AND password = ?")) {
                    pst.setString(1, username); pst.setString(2, hashed);
                    ResultSet rs = pst.executeQuery();
                    if (rs.next()) { confirmed[0] = true; dlg.dispose(); }
                    else { errLbl.setText("Incorrect password."); pwField.setText(""); pwField.requestFocusInWindow(); }
                }
            } catch (Exception ex) { errLbl.setText("DB error: " + ex.getMessage()); ex.printStackTrace(); }
        };

        btnConfirm.addActionListener(e -> verify.run());
        btnCancel.addActionListener(e  -> dlg.dispose());
        pwField.addActionListener(e    -> verify.run());
        pwField.requestFocusInWindow();
        dlg.setVisible(true);
        return confirmed[0];
    }

    private boolean custValidate() {
        custClearErrors(); boolean valid = true;
        String name = custTxtName.getText().trim(), contact = custTxtContact.getText().trim(), address = custTxtAddress.getText().trim();
        if (name.isEmpty())    { custErrName.setText("  Full name is required."); valid = false; }
        else if (name.length() > 100) { custErrName.setText("  Max 100 characters."); valid = false; }
        if (contact.isEmpty()) { custErrContact.setText("  Contact number is required."); valid = false; }
        else if (!contact.matches("[0-9+\\-\\s]{7,20}")) { custErrContact.setText("  Enter a valid contact number."); valid = false; }
        if (address.isEmpty()) { custErrAddress.setText("  Address is required."); valid = false; }
        else if (address.length() > 255) { custErrAddress.setText("  Max 255 characters."); valid = false; }
        return valid;
    }

    private void custDoAdd() {
        if (!custValidate()) return;
        String name = custTxtName.getText().trim(), contact = custTxtContact.getText().trim(), address = custTxtAddress.getText().trim();
        try (Connection con = DBUtil.connect()) {
            if (con == null) { custErrGeneral.setText("DB connection failed."); return; }
            try (PreparedStatement pst = con.prepareStatement("INSERT INTO customers (name, contact, address) VALUES (?, ?, ?)")) {
                pst.setString(1, name); pst.setString(2, contact); pst.setString(3, address); pst.executeUpdate();
            }
            custShowSuccess("Customer \"" + name + "\" added."); custClearForm(); custLoadAll();
        } catch (Exception ex) { ex.printStackTrace(); custErrGeneral.setText("DB error: " + ex.getMessage()); }
    }

    private void custDoUpdate() {
        if (custSelectedId == -1) { custErrGeneral.setText("Select a customer first."); return; }
        if (!custValidate()) return;
        String name = custTxtName.getText().trim(), contact = custTxtContact.getText().trim(), address = custTxtAddress.getText().trim();
        try (Connection con = DBUtil.connect()) {
            if (con == null) { custErrGeneral.setText("DB connection failed."); return; }
            try (PreparedStatement pst = con.prepareStatement("UPDATE customers SET name=?, contact=?, address=? WHERE id=?")) {
                pst.setString(1, name); pst.setString(2, contact); pst.setString(3, address); pst.setInt(4, custSelectedId); pst.executeUpdate();
            }
            custShowSuccess("Customer updated."); custClearForm(); custLoadAll();
        } catch (Exception ex) { ex.printStackTrace(); custErrGeneral.setText("DB error: " + ex.getMessage()); }
    }

    private void custDoDelete() {
        if (custSelectedId == -1) { custErrGeneral.setText("Select a customer first."); return; }
        int ok = JOptionPane.showOptionDialog(this, "Delete customer: " + custTxtName.getText().trim() + "?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE, null, new String[]{ "Yes, Delete", "Cancel" }, "Cancel");
        if (ok != 0) return;
        try (Connection con = DBUtil.connect()) {
            if (con == null) { custErrGeneral.setText("DB connection failed."); return; }
            try (PreparedStatement pst = con.prepareStatement("DELETE FROM customers WHERE id=?")) { pst.setInt(1, custSelectedId); pst.executeUpdate(); }
            custShowSuccess("Customer deleted."); custClearForm(); custLoadAll(); custOrderModel.setRowCount(0);
        } catch (Exception ex) { ex.printStackTrace(); custErrGeneral.setText("DB error: " + ex.getMessage()); }
    }

    private void custLoadAll() {
        custTableModel.setRowCount(0);
        try (Connection con = DBUtil.connect()) {
            if (con == null) return;
            try (PreparedStatement pst = con.prepareStatement("SELECT id, name, contact, address FROM customers ORDER BY name ASC");
                 ResultSet rs = pst.executeQuery()) {
                while (rs.next()) custTableModel.addRow(new Object[]{ rs.getInt("id"), rs.getString("name"), rs.getString("contact"), rs.getString("address") });
            }
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    private void custLoadOrders(int customerId) {
        custOrderModel.setRowCount(0);
        try (Connection con = DBUtil.connect()) {
            if (con == null) return;
            try (PreparedStatement pst = con.prepareStatement("SELECT order_id, order_date, total, status FROM orders WHERE customer_id = ? ORDER BY order_date DESC")) {
                pst.setInt(1, customerId);
                ResultSet rs = pst.executeQuery();
                boolean found = false;
                while (rs.next()) { found = true; custOrderModel.addRow(new Object[]{ rs.getString("order_id"), rs.getString("order_date"), rs.getDouble("total"), rs.getString("status") }); }
                if (!found) custOrderModel.addRow(new Object[]{ "-", "No orders found", "-", "-" });
            }
        } catch (Exception ex) { custOrderModel.addRow(new Object[]{ "-", "Add customer_id to orders table to link", "-", "-" }); }
    }

    private void custClearForm() {
        custTxtName.setText(""); custTxtContact.setText(""); custTxtAddress.setText("");
        custSelectedId = -1; custTable.clearSelection(); custClearErrors();
        custOrderModel.setRowCount(0); custTxtName.requestFocusInWindow();
    }

    private void custClearErrors() {
        custErrName.setText(""); custErrContact.setText(""); custErrAddress.setText("");
        custErrGeneral.setText(""); custErrGeneral.setForeground(RED_BTN);
    }

    private void custShowSuccess(String msg) {
        custErrGeneral.setForeground(GREEN_OK); custErrGeneral.setText("\u2714  " + msg);
        new javax.swing.Timer(3000, e -> { custErrGeneral.setText(""); custErrGeneral.setForeground(RED_BTN); ((javax.swing.Timer)e.getSource()).stop(); }).start();
    }

    private boolean prodValidate() {
        prodClearErrors(); boolean valid = true;
        String name = prodTxtName.getText().trim(), price = prodTxtPrice.getText().trim(), stock = prodTxtStock.getText().trim();
        if (name.isEmpty())  { prodErrName.setText("  Product name is required."); valid = false; }
        else if (name.length() > 100) { prodErrName.setText("  Max 100 characters."); valid = false; }
        if (price.isEmpty()) { prodErrPrice.setText("  Price is required."); valid = false; }
        else { try { double p = Double.parseDouble(price); if (p < 0) { prodErrPrice.setText("  Price cannot be negative."); valid = false; } }
               catch (NumberFormatException ex) { prodErrPrice.setText("  Enter a valid number (e.g. 85.00)."); valid = false; } }
        if (stock.isEmpty()) { prodErrStock.setText("  Stock quantity is required."); valid = false; }
        else { try { int s = Integer.parseInt(stock); if (s < 0) { prodErrStock.setText("  Stock cannot be negative."); valid = false; } }
               catch (NumberFormatException ex) { prodErrStock.setText("  Enter a whole number."); valid = false; } }
        return valid;
    }

    private void prodDoAdd() {
        if (!prodValidate()) return;
        String name = prodTxtName.getText().trim(); double price = Double.parseDouble(prodTxtPrice.getText().trim()); int stock = Integer.parseInt(prodTxtStock.getText().trim());
        try (Connection con = DBUtil.connect()) {
            if (con == null) { prodErrGeneral.setText("DB connection failed."); return; }
            try (PreparedStatement chk = con.prepareStatement("SELECT id FROM products WHERE name=?")) { chk.setString(1, name); if (chk.executeQuery().next()) { prodErrName.setText("  Product name already exists."); return; } }
            try (PreparedStatement pst = con.prepareStatement("INSERT INTO products (name, price, stock) VALUES (?, ?, ?)")) { pst.setString(1, name); pst.setDouble(2, price); pst.setInt(3, stock); pst.executeUpdate(); }
            prodShowSuccess("Product \"" + name + "\" added."); prodClearForm(); prodLoadAll();
        } catch (Exception ex) { ex.printStackTrace(); prodErrGeneral.setText("DB error: " + ex.getMessage()); }
    }

    private void prodDoUpdate() {
        if (prodSelectedId == -1) { prodErrGeneral.setText("Select a product first."); return; }
        if (!prodValidate()) return;
        String name = prodTxtName.getText().trim(); double price = Double.parseDouble(prodTxtPrice.getText().trim()); int stock = Integer.parseInt(prodTxtStock.getText().trim());
        try (Connection con = DBUtil.connect()) {
            if (con == null) { prodErrGeneral.setText("DB connection failed."); return; }
            try (PreparedStatement chk = con.prepareStatement("SELECT id FROM products WHERE name=? AND id<>?")) { chk.setString(1, name); chk.setInt(2, prodSelectedId); if (chk.executeQuery().next()) { prodErrName.setText("  Another product has this name."); return; } }
            try (PreparedStatement pst = con.prepareStatement("UPDATE products SET name=?, price=?, stock=? WHERE id=?")) { pst.setString(1, name); pst.setDouble(2, price); pst.setInt(3, stock); pst.setInt(4, prodSelectedId); pst.executeUpdate(); }
            prodShowSuccess("Product updated."); prodClearForm(); prodLoadAll();
        } catch (Exception ex) { ex.printStackTrace(); prodErrGeneral.setText("DB error: " + ex.getMessage()); }
    }

    private void prodDoDelete() {
        if (prodSelectedId == -1) { prodErrGeneral.setText("Select a product first."); return; }
        int ok = JOptionPane.showOptionDialog(this, "Delete product: " + prodTxtName.getText().trim() + "? This cannot be undone.",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE, null, new String[]{ "Yes, Delete", "Cancel" }, "Cancel");
        if (ok != 0) return;
        try (Connection con = DBUtil.connect()) {
            if (con == null) { prodErrGeneral.setText("DB connection failed."); return; }
            try (PreparedStatement pst = con.prepareStatement("DELETE FROM products WHERE id=?")) { pst.setInt(1, prodSelectedId); pst.executeUpdate(); }
            prodShowSuccess("Product deleted."); prodClearForm(); prodLoadAll();
        } catch (Exception ex) { ex.printStackTrace(); prodErrGeneral.setText("DB error: " + ex.getMessage()); }
    }

    private void prodLoadAll() {
        prodTableModel.setRowCount(0);
        try (Connection con = DBUtil.connect()) {
            if (con == null) return;
            try (PreparedStatement pst = con.prepareStatement("SELECT id, name, price, stock FROM products ORDER BY name ASC"); ResultSet rs = pst.executeQuery()) {
                while (rs.next()) prodTableModel.addRow(new Object[]{ rs.getInt("id"), rs.getString("name"), rs.getDouble("price"), rs.getInt("stock") });
            }
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    private void prodClearForm() {
        prodTxtName.setText(""); prodTxtPrice.setText(""); prodTxtStock.setText("");
        prodSelectedId = -1; prodTable.clearSelection(); prodClearErrors(); prodTxtName.requestFocusInWindow();
    }

    private void prodClearErrors() {
        prodErrName.setText(""); prodErrPrice.setText(""); prodErrStock.setText("");
        prodErrGeneral.setText(""); prodErrGeneral.setForeground(RED_BTN);
    }

    private void prodShowSuccess(String msg) {
        prodErrGeneral.setForeground(GREEN_OK); prodErrGeneral.setText("\u2714  " + msg);
        new javax.swing.Timer(3000, e -> { prodErrGeneral.setText(""); prodErrGeneral.setForeground(RED_BTN); ((javax.swing.Timer)e.getSource()).stop(); }).start();
    }

    // ═════════════════════════════════════════════════════════════
    //  SHARED UI HELPERS
    // ═════════════════════════════════════════════════════════════

    private void styleTable(JTable table) {
        table.setFont(new Font("Tahoma", Font.PLAIN, 12));
        table.setRowHeight(30);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(new Color(255, 228, 200));
        table.setSelectionForeground(BROWN_DARK);
        table.setBackground(WHITE);
        table.setFillsViewportHeight(true);

        JTableHeader th = table.getTableHeader();
        th.setFont(new Font("Tahoma", Font.BOLD, 11));
        th.setBackground(CREAM_MID); th.setForeground(BROWN_DARK);
        th.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, CREAM_MID));
        th.setReorderingAllowed(false);

        DefaultTableCellRenderer rend = new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (!sel) c.setBackground(row % 2 == 0 ? WHITE : new Color(253, 248, 242));
                ((JLabel) c).setBorder(new EmptyBorder(0, 10, 0, 10));
                return c;
            }
        };
        table.setDefaultRenderer(Object.class,  rend);
        table.setDefaultRenderer(Double.class,  rend);
        table.setDefaultRenderer(Integer.class, rend);
    }

    private JButton refreshBtn() {
        JButton b = new JButton("\u27F3 Refresh");
        b.setFont(new Font("Tahoma", Font.PLAIN, 11));
        b.setForeground(GOLD); b.setBackground(BROWN_DARK);
        b.setBorderPainted(false); b.setContentAreaFilled(false);
        b.setFocusPainted(false); b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JLabel fieldLabel(String text, int x, int y) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Tahoma", Font.BOLD, 10));
        l.setForeground(BROWN_MID); l.setBounds(x, y, 244, 14);
        return l;
    }

    private JTextField styledField(int x, int y, int w) {
        JTextField f = new JTextField();
        f.setBounds(x, y, w, 30);
        f.setFont(new Font("Tahoma", Font.PLAIN, 13));
        f.setBorder(new RoundedBorder(8));
        return f;
    }

    private JLabel errLabel(int x, int y) {
        JLabel l = new JLabel();
        l.setFont(new Font("Tahoma", Font.PLAIN, 10));
        l.setForeground(RED_BTN); l.setBounds(x, y, 244, 14);
        return l;
    }

    private JButton actionBtn(String text, Color bg, Color fg) {
        JButton b = new JButton(text);
        b.setFont(new Font("Tahoma", Font.BOLD, 11));
        b.setBackground(bg); b.setForeground(fg);
        b.setFocusPainted(false); b.setBorder(new RoundedBorder(8));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    // ═════════════════════════════════════════════════════════════
    //  CLOCK
    // ═════════════════════════════════════════════════════════════

    private void startClock() {
        SimpleDateFormat fmt = new SimpleDateFormat("EEE, MMM d yyyy   hh:mm:ss aa");
        clockTimer = new javax.swing.Timer(1000, e ->
            lblDateTime.setText("\uD83D\uDDD3  " + fmt.format(new Date()) + "   "));
        clockTimer.setInitialDelay(0);
        clockTimer.start();
    }

    // ═════════════════════════════════════════════════════════════
    //  CALENDAR DIALOG
    // ═════════════════════════════════════════════════════════════

    private void showCalendar() {
        JDialog dlg = new JDialog(this, "Calendar", true);
        dlg.setSize(340, 320); dlg.setResizable(false);
        dlg.setLocationRelativeTo(this);
        dlg.getContentPane().setBackground(bg());
        dlg.setLayout(new BorderLayout(0, 0));

        final Calendar[] cal = { Calendar.getInstance() };

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(sidebarBg());
        header.setBorder(new EmptyBorder(8, 12, 8, 12));
        JButton btnPrev = makeCalNavBtn("\u25C0");
        JButton btnNext = makeCalNavBtn("\u25B6");
        JLabel lblMonth = new JLabel("", SwingConstants.CENTER);
        lblMonth.setFont(new Font("Serif", Font.BOLD, 15)); lblMonth.setForeground(gold());
        header.add(btnPrev, BorderLayout.WEST);
        header.add(lblMonth, BorderLayout.CENTER);
        header.add(btnNext, BorderLayout.EAST);
        dlg.add(header, BorderLayout.NORTH);

        JPanel gridWrap = new JPanel(new BorderLayout());
        gridWrap.setBackground(bg());
        gridWrap.setBorder(new EmptyBorder(6, 10, 10, 10));

        JPanel dowRow = new JPanel(new GridLayout(1, 7, 4, 0));
        dowRow.setBackground(bg());
        for (String d : new String[]{"Su","Mo","Tu","We","Th","Fr","Sa"}) {
            JLabel dl = new JLabel(d, SwingConstants.CENTER);
            dl.setFont(new Font("Tahoma", Font.BOLD, 10)); dl.setForeground(subtext());
            dowRow.add(dl);
        }
        gridWrap.add(dowRow, BorderLayout.NORTH);

        JPanel[] gridHolder = { null };
        Runnable renderGrid = () -> {
            if (gridHolder[0] != null) gridWrap.remove(gridHolder[0]);
            JPanel grid = new JPanel(new GridLayout(6, 7, 4, 4));
            grid.setBackground(bg()); grid.setBorder(new EmptyBorder(6, 0, 0, 0));
            gridHolder[0] = grid;
            Calendar c = (Calendar) cal[0].clone();
            c.set(Calendar.DAY_OF_MONTH, 1);
            int startDow = c.get(Calendar.DAY_OF_WEEK) - 1;
            int daysInMonth = c.getActualMaximum(Calendar.DAY_OF_MONTH);
            Calendar now = Calendar.getInstance();
            int today = (now.get(Calendar.YEAR) == c.get(Calendar.YEAR) && now.get(Calendar.MONTH) == c.get(Calendar.MONTH)) ? now.get(Calendar.DAY_OF_MONTH) : -1;
            int dayNum = 1;
            for (int cell = 0; cell < 42; cell++) {
                if (cell < startDow || dayNum > daysInMonth) { grid.add(new JLabel()); }
                else {
                    JLabel dl = new JLabel(String.valueOf(dayNum), SwingConstants.CENTER);
                    dl.setFont(new Font("Tahoma", dayNum == today ? Font.BOLD : Font.PLAIN, 12));
                    dl.setOpaque(true);
                    if (dayNum == today) { dl.setBackground(accent()); dl.setForeground(WHITE); }
                    else { dl.setBackground(surface()); dl.setForeground(text()); }
                    dl.setBorder(BorderFactory.createLineBorder(border(), 1, true));
                    grid.add(dl); dayNum++;
                }
            }
            lblMonth.setText(new SimpleDateFormat("MMMM  yyyy").format(cal[0].getTime()));
            gridWrap.add(grid, BorderLayout.CENTER); gridWrap.revalidate(); gridWrap.repaint();
        };

        btnPrev.addActionListener(e -> { cal[0].add(Calendar.MONTH, -1); renderGrid.run(); });
        btnNext.addActionListener(e -> { cal[0].add(Calendar.MONTH,  1); renderGrid.run(); });
        renderGrid.run();
        dlg.add(gridWrap, BorderLayout.CENTER);

        JButton btnClose = actionBtn("Close", accent(), WHITE);
        btnClose.addActionListener(e -> dlg.dispose());
        JPanel foot = new JPanel(); foot.setBackground(bg());
        foot.setBorder(new EmptyBorder(0, 0, 8, 0)); foot.add(btnClose);
        dlg.add(foot, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    private JButton makeCalNavBtn(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("Tahoma", Font.BOLD, 13)); b.setForeground(gold());
        b.setBackground(sidebarBg()); b.setBorderPainted(false);
        b.setContentAreaFilled(false); b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    // ═════════════════════════════════════════════════════════════
    //  LOGOUT
    // ═════════════════════════════════════════════════════════════

    private void confirmLogout() {
        String username = SessionManager.getInstance().getUsername();
        int choice = JOptionPane.showOptionDialog(this,
            "You are logged in as:  " + username + "\n\nAre you sure you want to logout?\nAny unsaved work will be lost.",
            "Confirm Logout", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE,
            null, new String[]{ "Yes, Logout", "Cancel" }, "Cancel");
        if (choice == 0) {
            clockTimer.stop();
            SessionManager.getInstance().clear();
            dispose();
            SwingUtilities.invokeLater(() -> new LogIn().showLogin());
        }
    }

    public static void main(String[] args) {
        SessionManager.getInstance().setUsername("testUser");
        SwingUtilities.invokeLater(Dashboard::new);
    }
}