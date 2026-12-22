package ui;

import javax.swing.*;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import java.awt.*;
import java.util.Map;
import java.util.HashMap;
import model.User;
import service.PriceService;

public class MainFrame extends JFrame {

    // ── Colours: change them here and every screen follows ────
    public static final Color BG_DARK          = new Color(0x0D1218);
    public static final Color BG_PANEL         = new Color(0x141B23);
    public static final Color BG_CARD          = new Color(0x0D1218);
    public static final Color BG_FIELD         = new Color(0x1C2530);
    public static final Color SELECTION        = new Color(0x1B3A33);
    public static final Color ACCENT_GREEN     = new Color(0x35D399);
    public static final Color ACCENT_GREEN_DIM = new Color(0x8FCDB6);
    public static final Color ACCENT_RED       = new Color(0xFF7A85);
    public static final Color ACCENT_BLUE      = new Color(0x7DB4FF);
    public static final Color TEXT_PRIMARY     = new Color(0xEDF2F7);
    public static final Color TEXT_MUTED       = new Color(0x9AA8B8);
    public static final Color BORDER           = new Color(0x27323E);

    // ── Fonts ─────────────────────────────────────────────────
    // The first of these that is installed on the computer
    private static final String FONT_NAME = pickFont("Segoe UI", "Inter", "Helvetica Neue", "Noto Sans");

    private static String pickFont(String... names) {
        java.util.List<String> installed = java.util.Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
        for (String name : names) if (installed.contains(name)) return name;
        return Font.SANS_SERIF;
    }

    public static Font font(int style, int size) {
        return new Font(FONT_NAME, style, size);
    }

    // ── Shared table style ────────────────────────────────────
    /** Gives a table its colours and header. Columns from firstNumber onwards line up on the right. */
    public static void styleTable(JTable table, int rowHeight, int firstNumber) {
        table.setBackground(BG_CARD);
        table.setForeground(TEXT_PRIMARY);
        table.setFont(font(Font.PLAIN, 14));
        table.setRowHeight(rowHeight);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(BORDER);
        table.setSelectionBackground(SELECTION);
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setFillsViewportHeight(true);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setDefaultRenderer(Object.class, new Cell(SwingConstants.LEFT));

        table.getTableHeader().setPreferredSize(new Dimension(0, 42));
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setDefaultRenderer((t, value, selected, focus, row, col) -> {
            JLabel label = new JLabel(value == null ? "" : value.toString(),
                    t.convertColumnIndexToModel(col) >= firstNumber ? SwingConstants.RIGHT : SwingConstants.LEFT);
            label.setOpaque(true);
            label.setBackground(BG_PANEL);
            label.setForeground(TEXT_MUTED);
            label.setFont(font(Font.PLAIN, 13));
            label.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
                    BorderFactory.createEmptyBorder(0, 20, 0, 20)));
            return label;
        });
    }

    /** A table cell with space at the sides, and the same highlight across the whole selected row. */
    public static class Cell extends javax.swing.table.DefaultTableCellRenderer {
        public Cell(int alignment) { setHorizontalAlignment(alignment); }

        @Override
        public Component getTableCellRendererComponent(
                JTable t, Object value, boolean selected, boolean focus, int row, int col) {
            super.getTableCellRendererComponent(t, value, selected, false, row, col);
            setBackground(selected ? SELECTION : BG_CARD);
            setForeground(TEXT_PRIMARY);
            setFont(font(Font.PLAIN, 14));
            setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));
            return this;
        }
    }

    /** A flat button with rounded corners. */
    public static JButton button(String text, Color color, int width) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                smooth(g2);
                g2.setColor(getModel().isPressed() ? color.darker() : getModel().isRollover() ? color.brighter() : color);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setFont(font(Font.BOLD, 14));
                g2.setColor(BG_DARK);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(), (getWidth() - fm.stringWidth(getText())) / 2,
                        (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
            }
        };
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(width, 38));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    /** A small arrow button for drop-downs and number boxes. */
    public static JButton arrow(int direction) {
        JButton button = new javax.swing.plaf.basic.BasicArrowButton(direction, BG_FIELD, BG_FIELD, TEXT_MUTED, BG_FIELD);
        button.setBorder(BorderFactory.createEmptyBorder());
        return button;
    }

    public static void styleCombo(JComboBox<?> combo) {
        combo.setUI(new javax.swing.plaf.basic.BasicComboBoxUI() {
            @Override protected JButton createArrowButton() { return arrow(SwingConstants.SOUTH); }
            @Override public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean focus) {
                g.setColor(BG_FIELD);
                g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
            }
        });
        combo.setBorder(BorderFactory.createLineBorder(BORDER));
    }

    /** Puts a table in a scroll area with a thin, quiet scroll bar. */
    public static JScrollPane scroll(JTable table) {
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBackground(BG_DARK);
        scroll.getViewport().setBackground(BG_CARD);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        JScrollBar bar = scroll.getVerticalScrollBar();
        bar.setPreferredSize(new Dimension(12, 0));
        bar.setUnitIncrement(16);
        bar.setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            private JButton none() {
                JButton button = new JButton();
                button.setPreferredSize(new Dimension(0, 0));
                return button;
            }
            @Override protected JButton createDecreaseButton(int direction) { return none(); }
            @Override protected JButton createIncreaseButton(int direction) { return none(); }
            @Override protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
                g.setColor(BG_DARK);
                g.fillRect(r.x, r.y, r.width, r.height);
            }
            @Override protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
                smooth((Graphics2D) g);
                g.setColor(new Color(0x3A4755));
                g.fillRoundRect(r.x + 3, r.y + 2, r.width - 6, r.height - 4, 6, 6);
            }
        });
        return scroll;
    }

    public static void smooth(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }

    private JLabel statusLabel;

    // Panels
    private MarketPanel      marketPanel;
    private PortfolioPanel   portfolioPanel;
    private LeaderboardPanel leaderboardPanel;
    private TradeLogPanel    tradeLogPanel;    

    // Services
    private PriceService priceService;
    private Timer        priceRefreshTimer;

    // User
    private User user;

    public MainFrame(User user) {
        this.user = user;

        applyGlobalLookAndFeel();

        setTitle("TradeQuest");
        setSize(1100, 680);
        setMinimumSize(new Dimension(900, 580));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setBackground(BG_DARK);
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG_DARK);

        // ── Init services ─────────────────────────────────────
        priceService = new PriceService();

        // ── Init panels ───────────────────────────────────────
        portfolioPanel   = new PortfolioPanel(user);
        marketPanel      = new MarketPanel(user, priceService);
        leaderboardPanel = new LeaderboardPanel(user);
        tradeLogPanel    = new TradeLogPanel(user, marketPanel.getTradeService()); //

        marketPanel.setPortfolioPanel(portfolioPanel);

      
        marketPanel.addPropertyChangeListener("portfolioUpdated", e -> {
            String symbol = (String) e.getOldValue();
            double price  = (double) e.getNewValue();
            portfolioPanel.refresh(symbol, price);

            double portfolioValue = calculatePortfolioValue();
            leaderboardPanel.refresh(user.getCash(), portfolioValue);
            tradeLogPanel.refresh();

            updateStatus("Trade executed: " + symbol
                    + " @ Rs." + String.format("%.2f", price));
        });

        root.add(buildHeader(),    BorderLayout.NORTH);
        root.add(buildTabs(),      BorderLayout.CENTER);
        root.add(buildStatusBar(), BorderLayout.SOUTH);

        setContentPane(root);
        setVisible(true);

        startPriceFeed();
        updateStatus("Getting prices from Yahoo Finance");
    }

    // ─────────────────────────────────────────────────────────
    //  Live price feed
    // ─────────────────────────────────────────────────────────
    private void startPriceFeed() {
        new Thread(() -> {
            Map<String, Double> prices = priceService.fetchPrices();
            SwingUtilities.invokeLater(() -> {
                marketPanel.updatePrices(prices);
                updateStatus(priceStatus());
            });
        }).start();

        priceRefreshTimer = new Timer(5000, e -> {
            new Thread(() -> {
                Map<String, Double> prices = priceService.fetchPrices();
                SwingUtilities.invokeLater(() -> {
                    marketPanel.updatePrices(prices);
                    HashMap<String, Double> priceMap = new HashMap<>(prices);
                    portfolioPanel.updateMarketPrices(priceMap);

                    double portfolioValue = calculatePortfolioValue();
                    leaderboardPanel.refresh(user.getCash(), portfolioValue);

                    updateStatus(priceStatus());
                });
            }).start();
        });
        priceRefreshTimer.start();
    }

    // ─────────────────────────────────────────────────────────
    //  Says where the prices on screen come from
    // ─────────────────────────────────────────────────────────
    private String priceStatus() {
        int live = priceService.getLiveCount(), all = PriceService.getDisplaySymbols().length;
        if (live == 0) return "Yahoo Finance can't be reached, so these are sample prices";
        return live + " of " + all + " prices from Yahoo Finance, updated " + java.time.LocalTime.now()
                .format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss"));
    }

    // ─────────────────────────────────────────────────────────
    //  Portfolio value calculator
    // ─────────────────────────────────────────────────────────
    private double calculatePortfolioValue() {
        Map<String, Double> prices = priceService.getLastKnownPrices();
        double total = 0;
        for (Map.Entry<String, Integer> entry : user.getPortfolio().entrySet()) {
            double price = prices.getOrDefault(entry.getKey(), 0.0);
            total += price * entry.getValue();
        }
        return total;
    }

    // ─────────────────────────────────────────────────────────
    //  Header
    // ─────────────────────────────────────────────────────────
    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BG_PANEL);
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
            BorderFactory.createEmptyBorder(14, 20, 14, 20)
        ));

        JLabel logo = new JLabel("TradeQuest");
        logo.setFont(font(Font.BOLD, 23));
        logo.setForeground(TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Practise trading with Nifty 50 stocks");
        subtitle.setFont(font(Font.PLAIN, 13));
        subtitle.setForeground(TEXT_MUTED);

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.add(logo);
        left.add(subtitle);

        JLabel userLabel = new JLabel(
            user.getName());
        userLabel.setFont(font(Font.BOLD, 13));
        userLabel.setForeground(TEXT_PRIMARY);

        JLabel liveLabel = new JLabel("Practice account");
        liveLabel.setFont(font(Font.BOLD, 13));
        liveLabel.setForeground(TEXT_MUTED);
        userLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);
        liveLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);

        JPanel right = new JPanel();
        right.setOpaque(false);
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
        right.add(userLabel);
        right.add(liveLabel);

        header.add(left,  BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    // ─────────────────────────────────────────────────────────
    //  Tabs
    // ─────────────────────────────────────────────────────────
    private JTabbedPane buildTabs() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(BG_DARK);
        tabs.setForeground(TEXT_PRIMARY);
        tabs.setFont(font(Font.BOLD, 14));
        tabs.setBorder(BorderFactory.createEmptyBorder());

        tabs.setUI(new BasicTabbedPaneUI() {
            @Override protected void installDefaults() {
                super.installDefaults();
                tabAreaInsets      = new Insets(0, 8, 0, 8);
                contentBorderInsets = new Insets(1, 0, 0, 0);
            }
            @Override protected int calculateTabHeight(int placement, int tab, int fontHeight) { return 46; }
            @Override protected int calculateTabWidth(int placement, int tab, FontMetrics fm) {
                return fm.stringWidth(tabs.getTitleAt(tab)) + 32;
            }
            @Override protected void paintTabBackground(Graphics g, int placement, int tab, int x, int y, int w, int h, boolean selected) {
                if (!selected) return;
                g.setColor(ACCENT_GREEN);
                g.fillRect(x + 16, y + h - 3, w - 32, 3);
            }
            @Override protected void paintText(Graphics g, int placement, Font font, FontMetrics fm, int tab, String title, Rectangle box, boolean selected) {
                smooth((Graphics2D) g);
                g.setFont(font);
                g.setColor(selected ? TEXT_PRIMARY : TEXT_MUTED);
                g.drawString(title, box.x, box.y + fm.getAscent());
            }
            @Override protected int getTabLabelShiftY(int placement, int tab, boolean selected) { return 0; }
            @Override protected void paintTabBorder(Graphics g, int placement, int tab, int x, int y, int w, int h, boolean selected) { }
            @Override protected void paintFocusIndicator(Graphics g, int placement, Rectangle[] rects, int tab, Rectangle icon, Rectangle text, boolean selected) { }
            @Override protected void paintContentBorder(Graphics g, int placement, int tab) {
                g.setColor(BORDER);
                g.fillRect(0, calculateTabAreaHeight(placement, runCount, maxTabHeight), tabs.getWidth(), 1);
            }
        });

        tabs.addTab("Market", marketPanel);
        tabs.addTab("Portfolio", portfolioPanel);
        tabs.addTab("Leaderboard", leaderboardPanel);
        tabs.addTab("Trade log", tradeLogPanel);

        return tabs;
    }

    // ─────────────────────────────────────────────────────────
    //  Status bar
    // ─────────────────────────────────────────────────────────
    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(BG_PANEL);
        bar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER),
            BorderFactory.createEmptyBorder(6, 20, 6, 20)
        ));

        statusLabel = new JLabel("Starting");
        statusLabel.setFont(font(Font.PLAIN, 13));
        statusLabel.setForeground(TEXT_MUTED);

        JLabel version = new JLabel("Prices make small made-up moves between updates");
        version.setFont(font(Font.PLAIN, 13));
        version.setForeground(TEXT_MUTED);

        bar.add(statusLabel, BorderLayout.WEST);
        bar.add(version,     BorderLayout.EAST);
        return bar;
    }

    // ─────────────────────────────────────────────────────────
    //  Global LAF
    // ─────────────────────────────────────────────────────────
    private void applyGlobalLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        UIManager.put("Panel.background",             BG_DARK);
        UIManager.put("ScrollPane.background",        BG_DARK);
        UIManager.put("Viewport.background",          BG_DARK);
        UIManager.put("Table.background",             BG_CARD);
        UIManager.put("Table.foreground",             TEXT_PRIMARY);
        UIManager.put("Table.gridColor",              BORDER);
        UIManager.put("Table.selectionBackground",    SELECTION);
        UIManager.put("Table.selectionForeground",    ACCENT_GREEN);
        UIManager.put("TableHeader.background",       BG_PANEL);
        UIManager.put("TableHeader.foreground",       TEXT_MUTED);
        UIManager.put("OptionPane.background",        BG_PANEL);
        UIManager.put("OptionPane.messageForeground", TEXT_PRIMARY);
        UIManager.put("Button.background",            BG_CARD);
        UIManager.put("Button.foreground",            TEXT_PRIMARY);
        UIManager.put("Label.foreground",             TEXT_PRIMARY);
        UIManager.put("ScrollBar.background",         BG_PANEL);
        UIManager.put("ScrollBar.thumb",              BORDER);
        UIManager.put("TextField.background",         BG_CARD);
        UIManager.put("TextField.foreground",         TEXT_PRIMARY);
        UIManager.put("TextField.caretForeground",    ACCENT_GREEN);
        UIManager.put("ComboBox.background",          BG_CARD);
        UIManager.put("ComboBox.foreground",          TEXT_PRIMARY);
        UIManager.put("Spinner.background",           BG_CARD);
        UIManager.put("Spinner.foreground",           TEXT_PRIMARY);
    }

    // ─────────────────────────────────────────────────────────
    //  Status flash
    // ─────────────────────────────────────────────────────────
    public void updateStatus(String msg) {
        statusLabel.setText(msg);
        statusLabel.setForeground(ACCENT_GREEN);
        Timer t = new Timer(4000, e -> statusLabel.setForeground(TEXT_MUTED));
        t.setRepeats(false);
        t.start();
    }
}