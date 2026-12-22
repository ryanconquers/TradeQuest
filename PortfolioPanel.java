package ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import model.User;

public class PortfolioPanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    private User user;

    // Summary labels
    private JLabel totalValueLabel;
    private JLabel cashLabel;
    private JLabel pnlLabel;

    private java.util.HashMap<String, Double> avgBuyPrice  = new java.util.HashMap<>();
    private java.util.HashMap<String, Double> marketPrices = new java.util.HashMap<>();

    private static final java.util.HashMap<String, Double> BASE_PRICES = new java.util.HashMap<>();
    static {
        BASE_PRICES.put("RELIANCE",   2500.0);
        BASE_PRICES.put("TCS",        3900.0);
        BASE_PRICES.put("HDFC",       1700.0);
        BASE_PRICES.put("INFY",       1450.0);
        BASE_PRICES.put("WIPRO",       420.0);
        BASE_PRICES.put("BAJFINANCE", 6800.0);
    }

    public PortfolioPanel(User user) {
        this.user = user;
        marketPrices.putAll(BASE_PRICES);

        setLayout(new BorderLayout(0, 0));
        setBackground(MainFrame.BG_DARK);

        add(buildTopBar(),  BorderLayout.NORTH);
        add(buildTable(),   BorderLayout.CENTER);
        add(buildSummary(), BorderLayout.SOUTH);
    }

    // ─────────────────────────────────────────────────────────
    //  Top bar
    // ─────────────────────────────────────────────────────────
    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(MainFrame.BG_PANEL);
        bar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, MainFrame.BORDER),
            BorderFactory.createEmptyBorder(12, 20, 12, 20)
        ));

        JLabel title = new JLabel("My portfolio");
        title.setFont(MainFrame.font(Font.BOLD, 18));
        title.setForeground(MainFrame.TEXT_PRIMARY);

        JLabel name = new JLabel(user.getName());
        name.setFont(MainFrame.font(Font.PLAIN, 13));
        name.setForeground(MainFrame.TEXT_MUTED);

        bar.add(title, BorderLayout.WEST);
        bar.add(name,  BorderLayout.EAST);
        return bar;
    }

    // ─────────────────────────────────────────────────────────
    //  Table
    // ─────────────────────────────────────────────────────────
    private JScrollPane buildTable() {
        String[] columns = {"Symbol", "Quantity", "Bought at (Rs.)", "Price now (Rs.)", "Profit or loss (Rs.)", "Return"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel);
        MainFrame.styleTable(table, 42, 1);

        // Column widths
        table.getColumnModel().getColumn(0).setPreferredWidth(140);
        table.getColumnModel().getColumn(1).setPreferredWidth(60);
        table.getColumnModel().getColumn(2).setPreferredWidth(130);
        table.getColumnModel().getColumn(3).setPreferredWidth(130);
        table.getColumnModel().getColumn(4).setPreferredWidth(120);
        table.getColumnModel().getColumn(5).setPreferredWidth(90);

        // P&L color renderer
        MainFrame.Cell pnlRenderer = new MainFrame.Cell(SwingConstants.LEFT) {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                setHorizontalAlignment(SwingConstants.RIGHT);
                setFont(MainFrame.font(Font.PLAIN, 14));
                String text = val == null ? "" : val.toString();
                if (text.startsWith("+"))      setForeground(MainFrame.ACCENT_GREEN);
                else if (text.startsWith("-")) setForeground(MainFrame.ACCENT_RED);
                else                           setForeground(MainFrame.TEXT_MUTED);
                return this;
            }
        };

        // Right-align number renderer
        MainFrame.Cell rightRenderer = new MainFrame.Cell(SwingConstants.LEFT) {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                setHorizontalAlignment(SwingConstants.RIGHT);
                setForeground(MainFrame.TEXT_PRIMARY);
                setFont(MainFrame.font(Font.PLAIN, 14));
                return this;
            }
        };

        table.getColumnModel().getColumn(1).setCellRenderer(rightRenderer);
        table.getColumnModel().getColumn(2).setCellRenderer(rightRenderer);
        table.getColumnModel().getColumn(3).setCellRenderer(rightRenderer);
        table.getColumnModel().getColumn(4).setCellRenderer(pnlRenderer);
        table.getColumnModel().getColumn(5).setCellRenderer(pnlRenderer);

        return MainFrame.scroll(table);
    }

    // ─────────────────────────────────────────────────────────
    //  Summary footer
    // ─────────────────────────────────────────────────────────
    private JPanel buildSummary() {
        JPanel bar = new JPanel(new GridLayout(1, 3, 0, 0));
        bar.setBackground(MainFrame.BG_PANEL);
        bar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, MainFrame.BORDER),
            BorderFactory.createEmptyBorder(14, 20, 14, 20)
        ));

        cashLabel       = buildSummaryCard("Cash",            "Rs." + String.format("%,.2f", user.getCash()), MainFrame.TEXT_PRIMARY);
        totalValueLabel = buildSummaryCard("Value of your stocks", "Rs.0.00", MainFrame.TEXT_PRIMARY);
        pnlLabel        = buildSummaryCard("Profit or loss",       "Rs.0.00", MainFrame.TEXT_MUTED);

        bar.add(cashLabel.getParent());
        bar.add(totalValueLabel.getParent());
        bar.add(pnlLabel.getParent());
        return bar;
    }

    private JLabel buildSummaryCard(String title, String value, Color valueColor) {
        JPanel card = new JPanel();
        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel t = new JLabel(title);
        t.setFont(MainFrame.font(Font.PLAIN, 13));
        t.setForeground(MainFrame.TEXT_MUTED);

        JLabel v = new JLabel(value);
        v.setFont(MainFrame.font(Font.BOLD, 17));
        v.setForeground(valueColor);
        v.setName(title);

        card.add(t);
        card.add(v);
        return v;
    }

    // ─────────────────────────────────────────────────────────
    //  Public refresh
    // ─────────────────────────────────────────────────────────
    public void refresh() {
        refresh(null, -1);
    }

    public void refresh(String boughtSymbol, double boughtAtPrice) {
        if (boughtSymbol != null && boughtAtPrice > 0) {
            avgBuyPrice.put(boughtSymbol, boughtAtPrice);
        }

        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);

        double totalValue = 0;
        double totalPnl   = 0;

        for (java.util.Map.Entry<String, Integer> entry : user.getPortfolio().entrySet()) {
            String symbol  = entry.getKey();
            int    qty     = entry.getValue();
            double current = marketPrices.getOrDefault(symbol, 0.0);
            double avgBuy  = avgBuyPrice.getOrDefault(symbol,
                    BASE_PRICES.getOrDefault(symbol, current));

            double pnl    = (current - avgBuy) * qty;
            double pnlPct = ((current - avgBuy) / avgBuy) * 100;
            double value  = current * qty;

            totalValue += value;
            totalPnl   += pnl;

            model.addRow(new Object[]{
                symbol,
                qty,
                String.format("%.2f", avgBuy),
                String.format("%.2f", current),
                (pnl >= 0 ? "+" : "") + String.format("%.2f", pnl),
                (pnlPct >= 0 ? "+" : "") + String.format("%.2f", pnlPct) + "%"
            });
        }

        cashLabel.setText("Rs." + String.format("%,.2f", user.getCash()));

        totalValueLabel.setText("Rs." + String.format("%,.2f", totalValue));
        totalValueLabel.setForeground(MainFrame.TEXT_PRIMARY);

        double finalPnl = totalPnl;
        pnlLabel.setText((finalPnl >= 0 ? "+" : "") + "Rs." + String.format("%,.2f", finalPnl));
        pnlLabel.setForeground(finalPnl >= 0 ? MainFrame.ACCENT_GREEN : MainFrame.ACCENT_RED);
    }

    // ─────────────────────────────────────────────────────────
    //  Called by MarketPanel to push live prices in
    // ─────────────────────────────────────────────────────────
    public void updateMarketPrices(java.util.HashMap<String, Double> prices) {
        this.marketPrices = prices;
        if (!user.getPortfolio().isEmpty()) {
            refresh();
        }
    }
}