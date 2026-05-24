package Dannise;

import java.awt.*;
import java.awt.print.*;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.List;
import javax.swing.*;

import Dannise.OrderPanel.CartRow;

/**
 * ReceiptPrinter — sends a formatted receipt to the system print dialog.
 *
 * Uses Java's built-in {@link java.awt.print.PrinterJob} (no extra libraries).
 * The receipt is drawn with Graphics2D so it renders identically on any printer.
 *
 * Usage:
 *   ReceiptPrinter.print(orderId, cashier, timestamp, cartRows, total);
 */
public class ReceiptPrinter implements Printable {

    // ── Receipt data ─────────────────────────────────────────────
    private final String                      orderId;
    private final String                      cashier;
    private final Timestamp                   orderDate;
    private final List<OrderPanel.CartRow>   rows;
    private final double                      total;

    // ── Layout constants (points; 72pt = 1 inch) ─────────────────
    private static final float PAGE_WIDTH   = 288f;   // ~4 inches (receipt width)
    private static final float MARGIN       = 20f;
    private static final float CONTENT_W    = PAGE_WIDTH - MARGIN * 2;
    private static final float LINE_HEIGHT  = 14f;
    private static final float HEADER_SIZE  = 13f;
    private static final float BODY_SIZE    = 10f;
    private static final float SMALL_SIZE   =  9f;

    // ── Fonts ─────────────────────────────────────────────────────
    private static final Font FONT_TITLE  = new Font(Font.MONOSPACED, Font.BOLD,  (int)HEADER_SIZE);
    private static final Font FONT_BODY   = new Font(Font.MONOSPACED, Font.PLAIN, (int)BODY_SIZE);
    private static final Font FONT_BOLD   = new Font(Font.MONOSPACED, Font.BOLD,  (int)BODY_SIZE);
    private static final Font FONT_SMALL  = new Font(Font.MONOSPACED, Font.PLAIN, (int)SMALL_SIZE);
    private static final Font FONT_TOTAL  = new Font(Font.MONOSPACED, Font.BOLD,  13);

    // ─────────────────────────────────────────────────────────────

    private ReceiptPrinter(String orderId, String cashier, Timestamp orderDate,
                           List<OrderPanel.CartRow> rows, double total) {
        this.orderId   = orderId;
        this.cashier   = cashier;
        this.orderDate = orderDate;
        this.rows      = rows;
        this.total     = total;
    }

    /**
     * Opens the system print dialog and prints the receipt.
     * Call from the EDT; this method is non-blocking (runs print job on current thread,
     * which is fine since it completes quickly).
     */
    public static void print(String orderId, String cashier, Timestamp orderDate,
                             List<OrderPanel.CartRow> rows, double total) {
        PrinterJob job = PrinterJob.getPrinterJob();

        // Request a narrow page matching receipt printers (~80mm or 4-inch)
        PageFormat pf = job.defaultPage();
        Paper paper   = new Paper();
        // Use letter page but clip content — safest default for most printers
        paper.setSize(PAGE_WIDTH, 11 * 72);          // width=4in, height=11in
        paper.setImageableArea(0, 0, PAGE_WIDTH, 11 * 72);
        pf.setPaper(paper);
        pf.setOrientation(PageFormat.PORTRAIT);

        job.setPrintable(
            new ReceiptPrinter(orderId, cashier, orderDate, rows, total), pf);

        // Show print dialog
        if (job.printDialog()) {
            try {
                job.print();
                JOptionPane.showMessageDialog(null,
                    "Receipt sent to printer.", "Print", JOptionPane.INFORMATION_MESSAGE);
            } catch (PrinterException e) {
                JOptionPane.showMessageDialog(null,
                    "Printing failed: " + e.getMessage(), "Print Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // ── Printable.print ───────────────────────────────────────────

    @Override
    public int print(Graphics graphics, PageFormat pageFormat, int pageIndex)
            throws PrinterException {

        if (pageIndex > 0) return NO_SUCH_PAGE;

        Graphics2D g2 = (Graphics2D) graphics;
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                            RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.translate(MARGIN, 20);   // top-left origin

        float y = 0;
        SimpleDateFormat sdf = new SimpleDateFormat("MMM d, yyyy  hh:mm aa");

        // ── Shop name / header ────────────────────────────────────
        y = drawCentered(g2, FONT_TITLE, "BOBA BLISS", y); y += 4;
        y = drawCentered(g2, FONT_BODY,  "Milk Tea Ordering System", y); y += 2;
        y = drawCentered(g2, FONT_SMALL, "Official Receipt", y);
        y += 8;
        y = drawRule(g2, y, '='); y += 6;

        // ── Order meta ────────────────────────────────────────────
        y = drawRow(g2, FONT_BOLD, FONT_BODY, "Order ID :", orderId, y);
        y = drawRow(g2, FONT_BOLD, FONT_BODY, "Date     :", sdf.format(orderDate), y);
        y = drawRow(g2, FONT_BOLD, FONT_BODY, "Cashier  :", cashier, y);
        y += 6;
        y = drawRule(g2, y, '-'); y += 4;

        // ── Column headers ────────────────────────────────────────
        g2.setFont(FONT_BOLD);
        g2.drawString("Product", 0, y);
        g2.drawString(rpad("Qty",  4), CONTENT_W - 90, y);
        g2.drawString(rpad("Amount", 10), CONTENT_W - 60, y);
        y += LINE_HEIGHT;
        y = drawRule(g2, y, '-'); y += 4;

        // ── Items ─────────────────────────────────────────────────
        for (CartRow cr : rows) {
            g2.setFont(FONT_BODY);
            // Product name (may wrap)
            String name = cr.name;
            if (name.length() > 24) name = name.substring(0, 23) + "…";
            g2.drawString(name, 0, y);
            g2.drawString(String.valueOf(cr.qty),
                          CONTENT_W - 90, y);
            g2.drawString(String.format("P%,.2f", cr.subtotal),
                          CONTENT_W - 55, y);
            y += LINE_HEIGHT;
            // Unit price note
            g2.setFont(FONT_SMALL);
            g2.setColor(Color.GRAY);
            g2.drawString("  @ P" + String.format("%,.2f", cr.price) + " each", 0, y);
            g2.setColor(Color.BLACK);
            y += LINE_HEIGHT;
        }

        y += 4;
        y = drawRule(g2, y, '='); y += 6;

        // ── Total ─────────────────────────────────────────────────
        g2.setFont(FONT_TOTAL);
        g2.drawString("TOTAL", 0, y);
        String totalStr = "P" + String.format("%,.2f", total);
        int tw = g2.getFontMetrics().stringWidth(totalStr);
        g2.drawString(totalStr, (int)(CONTENT_W - tw), y);
        y += LINE_HEIGHT + 8;

        y = drawRule(g2, y, '='); y += 8;

        // ── Footer ────────────────────────────────────────────────
        y = drawCentered(g2, FONT_SMALL, "Thank you for your order!", y); y += 2;
        y = drawCentered(g2, FONT_SMALL, "See you again! :)", y);

        return PAGE_EXISTS;
    }

    // ─────────────────────────────────────────────────────────────
    //  Drawing helpers
    // ─────────────────────────────────────────────────────────────

    private float drawCentered(Graphics2D g, Font font, String text, float y) {
        g.setFont(font);
        FontMetrics fm = g.getFontMetrics();
        int tw = fm.stringWidth(text);
        g.drawString(text, (CONTENT_W - tw) / 2, y);
        return y + LINE_HEIGHT;
    }

    private float drawRow(Graphics2D g, Font keyFont, Font valFont,
                          String key, String val, float y) {
        g.setFont(keyFont);
        g.drawString(key, 0, y);
        g.setFont(valFont);
        g.drawString(val, g.getFontMetrics(keyFont).stringWidth(key) + 6, y);
        return y + LINE_HEIGHT;
    }

    private float drawRule(Graphics2D g, float y, char ch) {
        g.setFont(FONT_SMALL);
        int cols = (int)(CONTENT_W / g.getFontMetrics().charWidth(ch));
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cols; i++) sb.append(ch);
        g.drawString(sb.toString(), 0, y);
        return y + LINE_HEIGHT;
    }

    private String rpad(String s, int width) {
        return String.format("%-" + width + "s", s);
    }
}