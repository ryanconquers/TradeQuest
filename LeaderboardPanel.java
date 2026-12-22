package ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import model.LeaderboardEntry;
import model.User;

public class LeaderboardPanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    private User user;
    private Timer aiTimer;
    private Random random = new Random();

    private final double startingCash; // everyone starts with the amount chosen on the login screen

    private LeaderboardEntry humanEntry;
    private List<LeaderboardEntry> aiTraders = new ArrayList<>();
    private double[] aiPortfolioValues = {0, 0, 0};
    private double[] aiCashValues;

    private JLabel rankLabel;
    private JLabel scoreLabel;
    private JLabel pnlLabel;

    public LeaderboardPanel(User user) {
        this.user = user;
        this.startingCash = user.getCash();

        setLayout(new BorderLayout(0, 0));
        setBackground(MainFrame.BG_DARK);

        initEntries();

        add(buildTopBar(),  BorderLayout.NORTH);
        add(buildTable(),   BorderLayout.CENTER);
        add(buildFooter(),  BorderLayout.SOUTH);

        startAiSimulation();
    }

    // ─────────────────────────────────────────────────────────
    //  Init entries
    // ─────────────────────────────────────────────────────────
    private void initEntries() {
        humanEntry = new LeaderboardEntry(user.getName(), startingCash, true);

        aiTraders.add(new LeaderboardEntry("AlgoBot-X",   startingCash, false));
        aiTraders.add(new LeaderboardEntry("QuantTrader", startingCash, false));
        aiTraders.add(new LeaderboardEntry("MarketMaven", startingCash, false));

        aiCashValues = new double[]{startingCash, startingCash, startingCash};
    }

    // ─────────────────────────────────────────────────────────
    //  Top bar —
    // ─────────────────────────────────────────────────────────
    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(MainFrame.BG_PANEL);
        bar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, MainFrame.BORDER),
            BorderFactory.createEmptyBorder(12, 20, 12, 20)
        ));

        JLabel title = new JLabel("Leaderboard");
        title.setFont(MainFrame.font(Font.BOLD, 18));
        title.setForeground(MainFrame.TEXT_PRIMARY);

        JLabel subtitle = new JLabel("You against three computer traders, ranked by total value");
        subtitle.setFont(MainFrame.font(Font.PLAIN, 13));
        subtitle.setForeground(MainFrame.TEXT_MUTED);

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.add(title);
        left.add(subtitle);

        bar.add(left, BorderLayout.WEST);
        return bar;
    }

    // ─────────────────────────────────────────────────────────
    //  Table
    // ─────────────────────────────────────────────────────────
    private JScrollPane buildTable() {
        String[] columns = {"Rank", "Trader", "Total value (Rs.)", "Profit or loss (Rs.)", "Return"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel);
        MainFrame.styleTable(table, 44, 2);

        // Column widths
        table.getColumnModel().getColumn(0).setPreferredWidth(60);
        table.getColumnModel().getColumn(1).setPreferredWidth(200);
        table.getColumnModel().getColumn(2).setPreferredWidth(160);
        table.getColumnModel().getColumn(3).setPreferredWidth(140);
        table.getColumnModel().getColumn(4).setPreferredWidth(100);

        // Rank renderer
        MainFrame.Cell rankRenderer = new MainFrame.Cell(SwingConstants.LEFT) {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                setHorizontalAlignment(SwingConstants.LEFT);
                setFont(MainFrame.font(Font.BOLD, 14));
                String text = val == null ? "" : val.toString();
                switch (text) {
                    case "1": setText("1"); setForeground(MainFrame.ACCENT_GREEN); break;
                    case "2": setText("2"); setForeground(MainFrame.TEXT_PRIMARY); break;
                    case "3": setText("3"); setForeground(MainFrame.TEXT_PRIMARY); break;
                    default:  setText(text); setForeground(MainFrame.TEXT_MUTED);
                }
                return this;
            }
        };

        // Name renderer
        MainFrame.Cell nameRenderer = new MainFrame.Cell(SwingConstants.LEFT) {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                String text = val == null ? "" : val.toString();
                if (text.endsWith(" (you)")) {
                    setForeground(MainFrame.ACCENT_GREEN);
                    setFont(MainFrame.font(Font.BOLD, 14));
                } else {
                    setForeground(MainFrame.TEXT_PRIMARY);
                    setFont(MainFrame.font(Font.PLAIN, 14));
                }
                return this;
            }
        };

        // P&L renderer
        MainFrame.Cell pnlRenderer = new MainFrame.Cell(SwingConstants.LEFT) {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                setHorizontalAlignment(SwingConstants.RIGHT);
                setFont(MainFrame.font(Font.PLAIN, 14));
                String text = val == null ? "" : val.toString();
                if (text.startsWith("+")) setForeground(MainFrame.ACCENT_GREEN);
                else if (text.startsWith("-")) setForeground(MainFrame.ACCENT_RED);
                else setForeground(MainFrame.TEXT_MUTED);
                return this;
            }
        };

        // Value renderer
        MainFrame.Cell valueRenderer = new MainFrame.Cell(SwingConstants.LEFT) {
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

        table.getColumnModel().getColumn(0).setCellRenderer(rankRenderer);
        table.getColumnModel().getColumn(1).setCellRenderer(nameRenderer);
        table.getColumnModel().getColumn(2).setCellRenderer(valueRenderer);
        table.getColumnModel().getColumn(3).setCellRenderer(pnlRenderer);
        table.getColumnModel().getColumn(4).setCellRenderer(pnlRenderer);

        return MainFrame.scroll(table);
    }

    // ─────────────────────────────────────────────────────────
    //  Footer
    // ─────────────────────────────────────────────────────────
    private JPanel buildFooter() {
        JPanel bar = new JPanel(new GridLayout(1, 3, 0, 0));
        bar.setBackground(MainFrame.BG_PANEL);
        bar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, MainFrame.BORDER),
            BorderFactory.createEmptyBorder(14, 20, 14, 20)
        ));

        rankLabel  = buildStatCard("Your rank",   "-",         MainFrame.ACCENT_GREEN);
        scoreLabel = buildStatCard("Total value", "Rs." + String.format("%,.2f", startingCash), MainFrame.TEXT_PRIMARY);
        pnlLabel   = buildStatCard("Your return", "0.00%",      MainFrame.TEXT_MUTED);

        bar.add(rankLabel.getParent());
        bar.add(scoreLabel.getParent());
        bar.add(pnlLabel.getParent());
        return bar;
    }

    private JLabel buildStatCard(String title, String value, Color valueColor) {
        JPanel card = new JPanel();
        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel t = new JLabel(title);
        t.setFont(MainFrame.font(Font.PLAIN, 13));
        t.setForeground(MainFrame.TEXT_MUTED);

        JLabel v = new JLabel(value);
        v.setFont(MainFrame.font(Font.BOLD, 17));
        v.setForeground(valueColor);

        card.add(t);
        card.add(v);
        return v;
    }

    // ─────────────────────────────────────────────────────────
    //  AI simulation
    // ─────────────────────────────────────────────────────────
    private void startAiSimulation() {
        aiTimer = new Timer(3000, e -> {
            for (int i = 0; i < aiTraders.size(); i++) {
                double drift = (random.nextDouble() - 0.47) * aiCashValues[i] * 0.008;
                aiPortfolioValues[i] = Math.max(0, aiPortfolioValues[i] + drift);

                if (random.nextInt(5) == 0) {
                    double trade = (random.nextDouble() - 0.5) * 0.05 * startingCash;
                    aiCashValues[i]     = Math.max(0, aiCashValues[i] + trade);
                    aiPortfolioValues[i] = Math.max(0, aiPortfolioValues[i] - trade);
                }

                aiTraders.get(i).setCurrentCash(aiCashValues[i]);
                aiTraders.get(i).setPortfolioValue(aiPortfolioValues[i]);
            }
            SwingUtilities.invokeLater(this::refreshLeaderboard);
        });
        aiTimer.start();
    }

    // ─────────────────────────────────────────────────────────
    //  Public refresh
    // ─────────────────────────────────────────────────────────
    public void refresh(double currentCash, double portfolioValue) {
        humanEntry.setCurrentCash(currentCash);
        humanEntry.setPortfolioValue(portfolioValue);
        SwingUtilities.invokeLater(this::refreshLeaderboard);
    }

    // ─────────────────────────────────────────────────────────
    //  Rebuild table
    // ─────────────────────────────────────────────────────────
    private void refreshLeaderboard() {
        List<LeaderboardEntry> all = new ArrayList<>(aiTraders);
        all.add(humanEntry);
        Collections.sort(all);

        tableModel.setRowCount(0);

        for (int i = 0; i < all.size(); i++) {
            LeaderboardEntry entry = all.get(i);
            String name = entry.isHuman()
                    ? entry.getName() + " (you)"
                    : entry.getName();

            tableModel.addRow(new Object[]{
                String.valueOf(i + 1),
                name,
                "Rs." + String.format("%,.2f", entry.getTotalValue()),
                entry.getFormattedPnl(),
                entry.getFormattedPnlPercent()
            });
        }

        // Footer update
        int rank = humanEntry.getRank(all);
        rankLabel.setText(String.valueOf(rank));
        rankLabel.setForeground(rank == 1
                ? MainFrame.ACCENT_GREEN
                : MainFrame.ACCENT_GREEN_DIM);

        scoreLabel.setText("Rs." + String.format("%,.2f", humanEntry.getTotalValue()));

        double pct = humanEntry.getPnlPercent();
        pnlLabel.setText(humanEntry.getFormattedPnlPercent());
        pnlLabel.setForeground(pct >= 0 ? MainFrame.ACCENT_GREEN : MainFrame.ACCENT_RED);
    }
}