package Dannise;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/**
 * LogIn — main login screen.
 *
 * CHANGES:
 *  • On successful login, reads the `role` column from the users table
 *    and stores it in SessionManager so OrderPanel (and any other panel)
 *    can check SessionManager.getInstance().isAdmin().
 *  • If your users table does not yet have a `role` column, run:
 *
 *      ALTER TABLE users ADD COLUMN role VARCHAR(20) NOT NULL DEFAULT 'user';
 *      UPDATE users SET role = 'admin' WHERE username = 'admin';
 *
 *    Every newly registered account will default to 'user'.
 */
public class LogIn {

    private JFrame         frame;
    private JTextField     txtUsername;
    private JPasswordField txtPassword;
    private JLabel         lblUsernameErr;
    private JLabel         lblPasswordErr;
    private JButton        btnShow;
    private int            attempts = 3;

    // ── Public API ────────────────────────────────────────────────

    public LogIn() { initialize(); }

    public void showLogin() {
        frame.setVisible(true);
        txtUsername.requestFocusInWindow();
    }

    // ── UI Construction ───────────────────────────────────────────

    private void initialize() {
        frame = new JFrame("Boba Bliss – Login");
        frame.setSize(480, 520);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.getContentPane().setLayout(null);
        frame.getContentPane().setBackground(new Color(62, 28, 5));

        JLabel lblLogo = new JLabel("🧋", SwingConstants.CENTER);
        lblLogo.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
        lblLogo.setBounds(0, 20, 480, 56);
        frame.getContentPane().add(lblLogo);

        JLabel lblTitle = new JLabel("Boba Bliss", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Serif", Font.BOLD, 28));
        lblTitle.setForeground(new Color(255, 200, 140));
        lblTitle.setBounds(0, 78, 480, 36);
        frame.getContentPane().add(lblTitle);

        JLabel lblSub = new JLabel("MILK TEA ORDERING SYSTEM", SwingConstants.CENTER);
        lblSub.setFont(new Font("Tahoma", Font.BOLD, 10));
        lblSub.setForeground(new Color(197, 140, 90));
        lblSub.setBounds(0, 112, 480, 18);
        frame.getContentPane().add(lblSub);

        JPanel card = new JPanel(null);
        card.setBounds(70, 140, 340, 310);
        card.setBackground(Color.WHITE);
        card.setBorder(new RoundedBorder(16));
        frame.getContentPane().add(card);

        JLabel lblHead = new JLabel("Welcome back");
        lblHead.setFont(new Font("Tahoma", Font.BOLD, 16));
        lblHead.setForeground(new Color(62, 28, 5));
        lblHead.setBounds(20, 18, 300, 24);
        card.add(lblHead);

        JLabel lblUser = new JLabel("USERNAME");
        lblUser.setFont(new Font("Tahoma", Font.BOLD, 10));
        lblUser.setForeground(new Color(123, 58, 16));
        lblUser.setBounds(20, 54, 300, 14);
        card.add(lblUser);

        txtUsername = new JTextField();
        txtUsername.setBounds(20, 70, 300, 32);
        txtUsername.setFont(new Font("Tahoma", Font.PLAIN, 13));
        txtUsername.setBorder(new RoundedBorder(8));
        card.add(txtUsername);

        lblUsernameErr = new JLabel();
        lblUsernameErr.setFont(new Font("Tahoma", Font.PLAIN, 10));
        lblUsernameErr.setForeground(new Color(200, 0, 0));
        lblUsernameErr.setBounds(20, 103, 300, 14);
        card.add(lblUsernameErr);

        JLabel lblPass = new JLabel("PASSWORD");
        lblPass.setFont(new Font("Tahoma", Font.BOLD, 10));
        lblPass.setForeground(new Color(123, 58, 16));
        lblPass.setBounds(20, 120, 300, 14);
        card.add(lblPass);

        txtPassword = new JPasswordField();
        txtPassword.setBounds(20, 136, 260, 32);
        txtPassword.setFont(new Font("Tahoma", Font.PLAIN, 13));
        txtPassword.setBorder(new RoundedBorder(8));
        txtPassword.setEchoChar('•');
        card.add(txtPassword);

        btnShow = new JButton("Show");
        btnShow.setBounds(284, 136, 36, 32);
        btnShow.setFont(new Font("Tahoma", Font.PLAIN, 10));
        btnShow.setFocusPainted(false);
        btnShow.setBackground(new Color(240, 220, 200));
        btnShow.setBorder(new RoundedBorder(8));
        btnShow.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.add(btnShow);

        lblPasswordErr = new JLabel();
        lblPasswordErr.setFont(new Font("Tahoma", Font.PLAIN, 10));
        lblPasswordErr.setForeground(new Color(200, 0, 0));
        lblPasswordErr.setBounds(20, 169, 300, 14);
        card.add(lblPasswordErr);

        JButton btnLogin = new JButton("LOGIN");
        btnLogin.setBounds(20, 188, 140, 36);
        btnLogin.setFont(new Font("Tahoma", Font.BOLD, 13));
        btnLogin.setBackground(new Color(197, 98, 42));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFocusPainted(false);
        btnLogin.setBorder(new RoundedBorder(10));
        btnLogin.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.add(btnLogin);

        JButton btnClear = new JButton("CLEAR");
        btnClear.setBounds(180, 188, 140, 36);
        btnClear.setFont(new Font("Tahoma", Font.BOLD, 13));
        btnClear.setBackground(new Color(230, 220, 210));
        btnClear.setForeground(new Color(62, 28, 5));
        btnClear.setFocusPainted(false);
        btnClear.setBorder(new RoundedBorder(10));
        btnClear.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.add(btnClear);

        JButton btnForgot = new JButton("Forgot Password?");
        btnForgot.setBounds(20, 236, 145, 22);
        btnForgot.setFont(new Font("Tahoma", Font.PLAIN, 11));
        btnForgot.setForeground(new Color(197, 98, 42));
        btnForgot.setBorderPainted(false);
        btnForgot.setContentAreaFilled(false);
        btnForgot.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.add(btnForgot);

        JButton btnRegister = new JButton("Create an Account");
        btnRegister.setBounds(175, 236, 145, 22);
        btnRegister.setFont(new Font("Tahoma", Font.PLAIN, 11));
        btnRegister.setForeground(new Color(197, 98, 42));
        btnRegister.setBorderPainted(false);
        btnRegister.setContentAreaFilled(false);
        btnRegister.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.add(btnRegister);

        JButton btnExit = new JButton("EXIT");
        btnExit.setBounds(130, 268, 80, 28);
        btnExit.setFont(new Font("Tahoma", Font.BOLD, 11));
        btnExit.setBackground(new Color(180, 60, 60));
        btnExit.setForeground(Color.WHITE);
        btnExit.setFocusPainted(false);
        btnExit.setBorder(new RoundedBorder(8));
        btnExit.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.add(btnExit);

        // ── Listeners ─────────────────────────────────────────────

        btnShow.addActionListener(e -> {
            if (txtPassword.getEchoChar() != 0) {
                txtPassword.setEchoChar((char) 0);
                btnShow.setText("Hide");
            } else {
                txtPassword.setEchoChar('•');
                btnShow.setText("Show");
            }
        });

        btnLogin.addActionListener(e    -> login(btnLogin));
        btnClear.addActionListener(e    -> clearFields());
        btnForgot.addActionListener(e   -> openForgotPassword());
        btnExit.addActionListener(e     -> System.exit(0));
        txtPassword.addActionListener(e -> login(btnLogin));

        btnRegister.addActionListener(e -> {
            frame.dispose();
            new REGISTER().setVisible(true);
        });

        frame.setVisible(true);
        txtUsername.requestFocusInWindow();
    }

    // ── Login Logic ───────────────────────────────────────────────

    private boolean validateFields() {
        boolean valid = true;
        lblUsernameErr.setText("");
        lblPasswordErr.setText("");

        if (txtUsername.getText().trim().isEmpty()) {
            lblUsernameErr.setText("⚠ Username is required.");
            txtUsername.requestFocusInWindow();
            valid = false;
        }
        if (new String(txtPassword.getPassword()).isEmpty()) {
            lblPasswordErr.setText("⚠ Password is required.");
            if (valid) txtPassword.requestFocusInWindow();
            valid = false;
        }
        return valid;
    }

    private void login(JButton btnLogin) {
        if (attempts <= 0) {
            lblPasswordErr.setText("⚠ Account locked. Too many failed attempts.");
            btnLogin.setEnabled(false);
            return;
        }
        if (!validateFields()) return;

        String username    = txtUsername.getText().trim();
        String hashedInput = PasswordUtil.hash(new String(txtPassword.getPassword()));

        try (Connection con = DBUtil.connect()) {
            if (con == null) {
                lblPasswordErr.setText("⚠ Database connection failed.");
                return;
            }

            // ── Read username AND role in one query ───────────────
            try (PreparedStatement pst = con.prepareStatement(
                    "SELECT username, role FROM users " +
                    "WHERE username = ? AND password = ?")) {
                pst.setString(1, username);
                pst.setString(2, hashedInput);
                ResultSet rs = pst.executeQuery();

                if (rs.next()) {
                    // ── Successful login ──────────────────────────
                    String role = rs.getString("role");
                    if (role == null || role.isBlank()) role = "user"; // safe default

                    SessionManager.getInstance().setUsername(username);
                    SessionManager.getInstance().setRole(role);

                    JOptionPane.showMessageDialog(frame,
                        "Login successful! Welcome, " + username +
                        (SessionManager.getInstance().isAdmin() ? "  [Admin]" : "") + "!");
                    clearFields();
                    frame.dispose();
                    new Dashboard();

                } else {
                    // ── Failed attempt ────────────────────────────
                    attempts--;
                    txtPassword.setText("");
                    if (attempts > 0) {
                        lblPasswordErr.setText("⚠ Incorrect credentials. "
                            + attempts + " attempt(s) left.");
                    } else {
                        lblPasswordErr.setText("⚠ Account locked after 3 failed attempts.");
                        btnLogin.setEnabled(false);
                    }
                    txtPassword.requestFocusInWindow();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            lblPasswordErr.setText("⚠ Database error: " + e.getMessage());
        }
    }

    private void clearFields() {
        txtUsername.setText("");
        txtPassword.setText("");
        lblUsernameErr.setText("");
        lblPasswordErr.setText("");
        btnShow.setText("Show");
        txtPassword.setEchoChar('•');
        txtUsername.requestFocusInWindow();
    }

    // ── Forgot Password Dialog (unchanged) ────────────────────────

    private void openForgotPassword() {
        JDialog dlg = new JDialog(frame, "Forgot Password", true);
        dlg.setSize(420, 480);
        dlg.setLocationRelativeTo(frame);
        dlg.getContentPane().setLayout(null);
        dlg.getContentPane().setBackground(new Color(252, 245, 235));

        JLabel title = new JLabel("Password Recovery", SwingConstants.CENTER);
        title.setFont(new Font("Serif", Font.BOLD, 18));
        title.setForeground(new Color(62, 28, 5));
        title.setBounds(0, 14, 420, 28);
        dlg.add(title);

        JLabel info = new JLabel("Verify your identity, then set a new password.",
                                 SwingConstants.CENTER);
        info.setFont(new Font("Tahoma", Font.PLAIN, 11));
        info.setForeground(new Color(120, 80, 40));
        info.setBounds(0, 44, 420, 16);
        dlg.add(info);

        addDlgLabel(dlg, "USERNAME", 40, 70);
        JTextField fUser = addDlgField(dlg, 40, 86, 340);
        JLabel errUser = addDlgErrLabel(dlg, 40, 119);

        addDlgLabel(dlg, "Q1: Name of your first pet?", 40, 134);
        JTextField fQ1 = addDlgField(dlg, 40, 150, 340);
        JLabel errQ1 = addDlgErrLabel(dlg, 40, 183);

        addDlgLabel(dlg, "Q2: City you were born in?", 40, 198);
        JTextField fQ2 = addDlgField(dlg, 40, 214, 340);
        JLabel errQ2 = addDlgErrLabel(dlg, 40, 247);

        addDlgLabel(dlg, "Q3: Mother's maiden name?", 40, 262);
        JTextField fQ3 = addDlgField(dlg, 40, 278, 340);
        JLabel errQ3 = addDlgErrLabel(dlg, 40, 311);

        addDlgLabel(dlg, "NEW PASSWORD (min 8 chars, 1 uppercase, 1 digit)", 40, 326);
        JPasswordField fNewPw = new JPasswordField();
        fNewPw.setBounds(40, 342, 340, 28);
        fNewPw.setFont(new Font("Tahoma", Font.PLAIN, 12));
        fNewPw.setBorder(new RoundedBorder(6));
        dlg.add(fNewPw);
        JLabel errNew = addDlgErrLabel(dlg, 40, 372);

        JButton btnRecover = new JButton("RESET PASSWORD");
        btnRecover.setBounds(90, 390, 240, 36);
        btnRecover.setBackground(new Color(197, 98, 42));
        btnRecover.setForeground(Color.WHITE);
        btnRecover.setFont(new Font("Tahoma", Font.BOLD, 12));
        btnRecover.setFocusPainted(false);
        btnRecover.setBorder(new RoundedBorder(10));
        btnRecover.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        dlg.add(btnRecover);

        btnRecover.addActionListener(e -> {
            for (JLabel l : new JLabel[]{errUser, errQ1, errQ2, errQ3, errNew}) l.setText("");
            boolean ok = true;
            String newPw = new String(fNewPw.getPassword());
            if (fUser.getText().trim().isEmpty()) { errUser.setText("⚠ Username is required."); ok = false; }
            if (fQ1.getText().trim().isEmpty())   { errQ1.setText("⚠ Answer is required.");    ok = false; }
            if (fQ2.getText().trim().isEmpty())   { errQ2.setText("⚠ Answer is required.");    ok = false; }
            if (fQ3.getText().trim().isEmpty())   { errQ3.setText("⚠ Answer is required.");    ok = false; }
            if (newPw.isEmpty() || newPw.length() < 8
                    || !newPw.matches(".*[A-Z].*") || !newPw.matches(".*[0-9].*")) {
                errNew.setText("⚠ Password must be 8+ chars, 1 uppercase, 1 digit."); ok = false;
            }
            if (!ok) return;
            String hQ1 = PasswordUtil.hash(fQ1.getText().trim().toLowerCase());
            String hQ2 = PasswordUtil.hash(fQ2.getText().trim().toLowerCase());
            String hQ3 = PasswordUtil.hash(fQ3.getText().trim().toLowerCase());
            try (Connection con = DBUtil.connect()) {
                if (con == null) { errUser.setText("⚠ Database connection failed."); return; }
                try (PreparedStatement pst = con.prepareStatement(
                        "SELECT username FROM users WHERE username=? AND sq1=? AND sq2=? AND sq3=?")) {
                    pst.setString(1, fUser.getText().trim());
                    pst.setString(2, hQ1); pst.setString(3, hQ2); pst.setString(4, hQ3);
                    if (!pst.executeQuery().next()) {
                        errQ3.setText("⚠ Incorrect answers or username not found."); return;
                    }
                }
                try (PreparedStatement upd = con.prepareStatement(
                        "UPDATE users SET password=? WHERE username=?")) {
                    upd.setString(1, PasswordUtil.hash(newPw));
                    upd.setString(2, fUser.getText().trim());
                    upd.executeUpdate();
                }
                JOptionPane.showMessageDialog(dlg,
                    "Password reset successfully! Please log in with your new password.");
                dlg.dispose();
            } catch (Exception ex) {
                errUser.setText("⚠ DB error: " + ex.getMessage()); ex.printStackTrace();
            }
        });
        dlg.setVisible(true);
    }

    // ── Dialog Helpers ────────────────────────────────────────────

    private void addDlgLabel(JDialog d, String text, int x, int y) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Tahoma", Font.BOLD, 10));
        l.setForeground(new Color(123, 58, 16));
        l.setBounds(x, y, 340, 14);
        d.add(l);
    }

    private JTextField addDlgField(JDialog d, int x, int y, int w) {
        JTextField f = new JTextField();
        f.setBounds(x, y, w, 28);
        f.setFont(new Font("Tahoma", Font.PLAIN, 12));
        f.setBorder(new RoundedBorder(6));
        d.add(f);
        return f;
    }

    private JLabel addDlgErrLabel(JDialog d, int x, int y) {
        JLabel l = new JLabel();
        l.setFont(new Font("Tahoma", Font.PLAIN, 10));
        l.setForeground(new Color(200, 0, 0));
        l.setBounds(x, y, 340, 14);
        d.add(l);
        return l;
    }

    // ── Entry Point ───────────────────────────────────────────────

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LogIn().showLogin());
    }
}