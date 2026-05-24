package Dannise;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;
import java.sql.*;

/**
 * REGISTER — account creation screen.
 *
 * CHANGES:
 *  • After inserting into `users`, also inserts a matching row into
 *    `customers` (username → name, mobile → contact, "N/A" → address).
 *    This keeps both tables in sync from the moment of registration.
 *  • Uses a transaction so both inserts succeed or both roll back.
 */
@SuppressWarnings("unused")
public class REGISTER extends JFrame {

    private static final long serialVersionUID = 1L;

    private JTextField     txtUsername;
    private JPasswordField txtPassword;
    private JPasswordField txtConfirm;
    private JTextField     txtMobile;
    private JTextField     txtSQ1;
    private JTextField     txtSQ2;
    private JTextField     txtSQ3;
    private JButton        btnShow;
    private JButton        btnShowC;

    private JLabel errUsername, errPassword, errConfirm, errMobile,
                   errSQ1, errSQ2, errSQ3;

    // ── Constructor ───────────────────────────────────────────────

    public REGISTER() {
        setTitle("Boba Bliss – Register");
        setSize(520, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(62, 28, 5));

        // Banner
        JPanel banner = new JPanel(null);
        banner.setPreferredSize(new Dimension(520, 100));
        banner.setBackground(new Color(62, 28, 5));

        JLabel lblLogo = new JLabel("Boba Bliss", SwingConstants.CENTER);
        lblLogo.setFont(new Font("Serif", Font.BOLD, 30));
        lblLogo.setForeground(new Color(255, 200, 140));
        lblLogo.setBounds(0, 10, 520, 40);
        banner.add(lblLogo);

        JLabel lblTitle = new JLabel("Create Account", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Tahoma", Font.BOLD, 16));
        lblTitle.setForeground(new Color(197, 140, 90));
        lblTitle.setBounds(0, 55, 520, 26);
        banner.add(lblTitle);

        getContentPane().add(banner, BorderLayout.NORTH);

        // Card
        JPanel card = new JPanel(null);
        card.setBackground(Color.WHITE);
        card.setBorder(new RoundedBorder(16));

        int y = 16;

        // USERNAME
        addCardLabel(card, "USERNAME", 20, y);
        txtUsername = new JTextField();
        styleField(txtUsername, 20, y + 16, 370);
        card.add(txtUsername);
        errUsername = addErrLabel(card, 20, y + 49);
        y += 68;

        // MOBILE
        addCardLabel(card, "MOBILE NUMBER (e.g. 09171234567)", 20, y);
        txtMobile = new JTextField();
        styleField(txtMobile, 20, y + 16, 370);
        card.add(txtMobile);
        errMobile = addErrLabel(card, 20, y + 49);
        y += 68;

        // PASSWORD
        addCardLabel(card, "PASSWORD", 20, y);
        txtPassword = new JPasswordField();
        styleField(txtPassword, 20, y + 16, 326);
        card.add(txtPassword);
        btnShow = makeToggleBtn(350, y + 16);
        card.add(btnShow);
        errPassword = addErrLabel(card, 20, y + 49);
        y += 68;

        // CONFIRM PASSWORD
        addCardLabel(card, "CONFIRM PASSWORD", 20, y);
        txtConfirm = new JPasswordField();
        styleField(txtConfirm, 20, y + 16, 326);
        card.add(txtConfirm);
        btnShowC = makeToggleBtn(350, y + 16);
        card.add(btnShowC);
        errConfirm = addErrLabel(card, 20, y + 49);
        y += 68;

        // SECURITY QUESTIONS
        JLabel secHead = new JLabel("SECURITY QUESTIONS");
        secHead.setFont(new Font("Tahoma", Font.BOLD, 10));
        secHead.setForeground(new Color(197, 98, 42));
        secHead.setBounds(20, y, 370, 14);
        card.add(secHead);
        y += 18;

        addCardLabel(card, "Q1: What is the name of your first pet?", 20, y);
        txtSQ1 = new JTextField();
        styleField(txtSQ1, 20, y + 16, 370);
        card.add(txtSQ1);
        errSQ1 = addErrLabel(card, 20, y + 49);
        y += 68;

        addCardLabel(card, "Q2: What city were you born in?", 20, y);
        txtSQ2 = new JTextField();
        styleField(txtSQ2, 20, y + 16, 370);
        card.add(txtSQ2);
        errSQ2 = addErrLabel(card, 20, y + 49);
        y += 68;

        addCardLabel(card, "Q3: What is your mother's maiden name?", 20, y);
        txtSQ3 = new JTextField();
        styleField(txtSQ3, 20, y + 16, 370);
        card.add(txtSQ3);
        errSQ3 = addErrLabel(card, 20, y + 49);
        y += 68;

        y += 6;

        // BUTTONS
        JButton btnSubmit = new JButton("CREATE ACCOUNT");
        btnSubmit.setBounds(20, y, 175, 38);
        btnSubmit.setBackground(new Color(197, 98, 42));
        btnSubmit.setForeground(Color.WHITE);
        btnSubmit.setFont(new Font("Tahoma", Font.BOLD, 12));
        btnSubmit.setFocusPainted(false);
        btnSubmit.setBorder(new RoundedBorder(10));
        btnSubmit.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.add(btnSubmit);

        JButton btnClear = new JButton("CLEAR");
        btnClear.setBounds(205, y, 85, 38);
        btnClear.setBackground(new Color(230, 220, 210));
        btnClear.setForeground(new Color(62, 28, 5));
        btnClear.setFont(new Font("Tahoma", Font.BOLD, 12));
        btnClear.setFocusPainted(false);
        btnClear.setBorder(new RoundedBorder(10));
        btnClear.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.add(btnClear);

        JButton btnExit = new JButton("EXIT");
        btnExit.setBounds(300, y, 90, 38);
        btnExit.setBackground(new Color(180, 60, 60));
        btnExit.setForeground(Color.WHITE);
        btnExit.setFont(new Font("Tahoma", Font.BOLD, 12));
        btnExit.setFocusPainted(false);
        btnExit.setBorder(new RoundedBorder(10));
        btnExit.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.add(btnExit);

        y += 48;

        JButton btnBack = new JButton("Back to Login / Forgot Password");
        btnBack.setBounds(20, y, 370, 24);
        btnBack.setFont(new Font("Tahoma", Font.PLAIN, 11));
        btnBack.setForeground(new Color(197, 98, 42));
        btnBack.setBorderPainted(false);
        btnBack.setContentAreaFilled(false);
        btnBack.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.add(btnBack);

        y += 34;
        card.setPreferredSize(new Dimension(410, y));

        // Scroll wrapper
        JPanel outer = new JPanel();
        outer.setBackground(new Color(62, 28, 5));
        outer.add(card);

        JScrollPane scroll = new JScrollPane(outer);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(new Color(62, 28, 5));
        scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scroll.getVerticalScrollBar().setUnitIncrement(12);

        getContentPane().add(scroll, BorderLayout.CENTER);

        // ── Listeners ─────────────────────────────────────────────
        btnShow.addActionListener(e  -> togglePw(txtPassword, btnShow));
        btnShowC.addActionListener(e -> togglePw(txtConfirm,  btnShowC));
        btnSubmit.addActionListener(e -> doRegister());
        btnClear.addActionListener(e  -> clearAll());
        btnExit.addActionListener(e   -> System.exit(0));

        btnBack.addActionListener(e -> {
            dispose();
            new LogIn().showLogin();
        });

        txtUsername.requestFocusInWindow();
    }

    // ── UI Helpers ────────────────────────────────────────────────

    private void addCardLabel(JPanel p, String text, int x, int y) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Tahoma", Font.BOLD, 10));
        l.setForeground(new Color(123, 58, 16));
        l.setBounds(x, y, 370, 14);
        p.add(l);
    }

    private void styleField(JComponent f, int x, int y, int w) {
        f.setBounds(x, y, w, 30);
        f.setFont(new Font("Tahoma", Font.PLAIN, 13));
        f.setBorder(new RoundedBorder(8));
    }

    private JButton makeToggleBtn(int x, int y) {
        JButton btn = new JButton("Show");
        btn.setBounds(x, y, 42, 30);
        btn.setFont(new Font("Tahoma", Font.PLAIN, 9));
        btn.setFocusPainted(false);
        btn.setBackground(new Color(240, 220, 200));
        btn.setBorder(new RoundedBorder(8));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JLabel addErrLabel(JPanel p, int x, int y) {
        JLabel l = new JLabel();
        l.setFont(new Font("Tahoma", Font.PLAIN, 10));
        l.setForeground(new Color(200, 0, 0));
        l.setBounds(x, y, 370, 14);
        p.add(l);
        return l;
    }

    private void togglePw(JPasswordField f, JButton btn) {
        if (f.getEchoChar() != 0) {
            f.setEchoChar((char) 0);
            btn.setText("Hide");
        } else {
            f.setEchoChar('•');
            btn.setText("Show");
        }
    }

    // ── Validation ────────────────────────────────────────────────

    private boolean doValidate() {
        JLabel[] errs = { errUsername, errMobile, errPassword,
                          errConfirm, errSQ1, errSQ2, errSQ3 };
        for (JLabel e : errs) e.setText("");

        boolean valid = true;
        String u = txtUsername.getText().trim();
        String m = txtMobile.getText().trim();
        String p = new String(txtPassword.getPassword());
        String c = new String(txtConfirm.getPassword());

        if (u.isEmpty()) {
            errUsername.setText("  Username is required.");
            valid = false;
        } else if (u.length() < 4) {
            errUsername.setText("  Must be at least 4 characters.");
            valid = false;
        } else if (!u.matches("[a-zA-Z0-9_]+")) {
            errUsername.setText("  Only letters, numbers, underscores allowed.");
            valid = false;
        }

        if (m.isEmpty()) {
            errMobile.setText("  Mobile number is required.");
            valid = false;
        } else if (!m.matches("(09|\\+639)\\d{9}")) {
            errMobile.setText("  Invalid format. Use 09XXXXXXXXX.");
            valid = false;
        }

        if (p.isEmpty()) {
            errPassword.setText("  Password is required.");
            valid = false;
        } else if (p.length() < 8) {
            errPassword.setText("  At least 8 characters required.");
            valid = false;
        } else if (!p.matches(".*[A-Z].*")) {
            errPassword.setText("  Must contain one uppercase letter.");
            valid = false;
        } else if (!p.matches(".*[0-9].*")) {
            errPassword.setText("  Must contain one number.");
            valid = false;
        }

        if (c.isEmpty()) {
            errConfirm.setText("  Please confirm your password.");
            valid = false;
        } else if (!p.equals(c)) {
            errConfirm.setText("  Passwords do not match.");
            valid = false;
        }

        if (txtSQ1.getText().trim().isEmpty()) { errSQ1.setText("  Answer is required."); valid = false; }
        if (txtSQ2.getText().trim().isEmpty()) { errSQ2.setText("  Answer is required."); valid = false; }
        if (txtSQ3.getText().trim().isEmpty()) { errSQ3.setText("  Answer is required."); valid = false; }

        return valid;
    }

    // ── Registration Logic ────────────────────────────────────────

    private void doRegister() {
        if (!doValidate()) return;

        String username  = txtUsername.getText().trim();
        String plainPw   = new String(txtPassword.getPassword());
        String mobile    = txtMobile.getText().trim();
        String sq1       = txtSQ1.getText().trim();
        String sq2       = txtSQ2.getText().trim();
        String sq3       = txtSQ3.getText().trim();

        String hashedPw  = PasswordUtil.hash(plainPw);
        String hashedSQ1 = PasswordUtil.hash(sq1.toLowerCase());
        String hashedSQ2 = PasswordUtil.hash(sq2.toLowerCase());
        String hashedSQ3 = PasswordUtil.hash(sq3.toLowerCase());

        try (Connection con = DBUtil.connect()) {
            if (con == null) {
                JOptionPane.showMessageDialog(this, "Could not connect to database.");
                return;
            }

            // Check username uniqueness
            try (PreparedStatement chk = con.prepareStatement(
                    "SELECT username FROM users WHERE username = ?")) {
                chk.setString(1, username);
                if (chk.executeQuery().next()) {
                    errUsername.setText("  Username already exists.");
                    return;
                }
            }

            // ── Use a transaction so both inserts succeed or both roll back ──
            con.setAutoCommit(false);
            try {
                // 1. Insert into users
                try (PreparedStatement pst = con.prepareStatement(
                        "INSERT INTO users (username, password, mobile, sq1, sq2, sq3) " +
                        "VALUES (?, ?, ?, ?, ?, ?)")) {
                    pst.setString(1, username);
                    pst.setString(2, hashedPw);
                    pst.setString(3, mobile);
                    pst.setString(4, hashedSQ1);
                    pst.setString(5, hashedSQ2);
                    pst.setString(6, hashedSQ3);
                    pst.executeUpdate();
                }

                // 2. Mirror into customers so order history links correctly.
                //    Skip if a customer row with this name already exists
                //    (handles the case where an admin was pre-added manually).
                try (PreparedStatement chkCust = con.prepareStatement(
                        "SELECT id FROM customers WHERE name = ?")) {
                    chkCust.setString(1, username);
                    if (!chkCust.executeQuery().next()) {
                        try (PreparedStatement ins = con.prepareStatement(
                                "INSERT INTO customers (name, contact, address) " +
                                "VALUES (?, ?, ?)")) {
                            ins.setString(1, username);   // username → name
                            ins.setString(2, mobile);     // mobile   → contact
                            ins.setString(3, "N/A");      // address  → placeholder
                            ins.executeUpdate();
                        }
                    }
                }

                con.commit();
            } catch (Exception ex) {
                con.rollback();
                throw ex;                // re-throw so the outer catch shows the error
            } finally {
                con.setAutoCommit(true);
            }

            JOptionPane.showMessageDialog(this,
                "Registered successfully! You can now log in.");
            clearAll();
            dispose();
            new LogIn().showLogin();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage());
        }
    }

    // ── Helpers ───────────────────────────────────────────────────

    private void clearAll() {
        txtUsername.setText("");
        txtMobile.setText("");
        txtPassword.setText("");
        txtConfirm.setText("");
        txtSQ1.setText("");
        txtSQ2.setText("");
        txtSQ3.setText("");
        JLabel[] errs = { errUsername, errMobile, errPassword,
                          errConfirm, errSQ1, errSQ2, errSQ3 };
        for (JLabel e : errs) e.setText("");
        btnShow.setText("Show");
        btnShowC.setText("Show");
        txtPassword.setEchoChar('•');
        txtConfirm.setEchoChar('•');
        txtUsername.requestFocusInWindow();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new REGISTER().setVisible(true));
    }
}