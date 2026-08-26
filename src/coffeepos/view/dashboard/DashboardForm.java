package coffeepos.view.dashboard;

import coffeepos.component.IconPainter;
import coffeepos.component.StatCard;
import coffeepos.controller.DashboardController;
import coffeepos.entity.DashboardSummary;
import coffeepos.service.AuthService;
import coffeepos.utils.AppConstants;
import coffeepos.utils.DateHelper;
import coffeepos.utils.ImageHelper;
import coffeepos.view.auth.LoginForm;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.Box;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.Timer;
import javax.swing.table.DefaultTableModel;

/**
 * Shell utama CoffeePOS: sidebar tetap di kiri, konten di kanan BERGANTIAN
 * (Dashboard/Master Data/Transaksi/Laporan/Pengaturan) -- tidak lagi
 * membuka jendela popup terpisah untuk tiap menu.
 *
 * Ditulis manual (bukan lewat GUI Builder Matisse) karena sidebar & area
 * konten butuh perilaku dinamis yang tidak bisa direpresentasikan
 * drag-and-drop Form Editor NetBeans. Edit lewat tab Source.
 */
public class DashboardForm extends javax.swing.JFrame {

    private final DashboardController controller = new DashboardController();
    private final AuthService authService = AuthService.getInstance();
    private Timer clockTimer;

    private JLabel lblUserName, lblTime;
    private DefaultTableModel recentModel;
    private ChartPanel chartPanel;
    private StatCard cardProduk, cardPegawai, cardPenjualan, cardPendapatan;

    private JPanel contentArea;
    private JPanel dashboardHome;
    private JPanel sidebarNav;
    private JPanel masterSubPanel, laporanSubPanel;
    private SidebarItem masterHeader, laporanHeader;
    private SidebarItem itemDashboard, itemTransaksi, itemPengaturan;
    private final List<SidebarItem> topLevelItems = new ArrayList<>();

    public DashboardForm() {
        buildUI();
        setLocationRelativeTo(null);
        lblUserName.setText(authService.getCurrentUserName());
        updateClock();
        loadData();
        clockTimer = new Timer(1000, e -> updateClock());
        clockTimer.start();
    }

    // ==================== STRUKTUR UTAMA ====================

    private void buildUI() {
        setTitle("CoffeePOS - Dashboard");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1180, 720));

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(AppConstants.BACKGROUND);
        root.add(buildSidebar(), BorderLayout.WEST);

        contentArea = new JPanel(new BorderLayout());
        contentArea.setBackground(AppConstants.BACKGROUND);
        dashboardHome = buildDashboardHome();
        contentArea.add(dashboardHome, BorderLayout.CENTER);
        root.add(contentArea, BorderLayout.CENTER);

        setContentPane(root);
        pack();
    }

    /** Ganti konten yang tampil di sebelah kanan sidebar, tanpa membuka jendela baru. */
    private void showContent(JPanel panel) {
        contentArea.removeAll();
        contentArea.add(panel, BorderLayout.CENTER);
        contentArea.revalidate();
        contentArea.repaint();
    }

    private void setActive(SidebarItem active) {
        for (SidebarItem item : topLevelItems) item.setActive(item == active);
    }

    // ==================== SIDEBAR ====================

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(AppConstants.SIDEBAR);
        sidebar.setPreferredSize(new Dimension(240, 720));

        JPanel brand = new JPanel();
        brand.setOpaque(false);
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        brand.setBorder(BorderFactory.createEmptyBorder(28, 24, 20, 24));
        JLabel lblLogo = new JLabel();
        ImageIcon logo = ImageHelper.loadIcon(AppConstants.LOGO_PATH + "logo_32.png");
        if (logo != null) lblLogo.setIcon(logo);
        lblLogo.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lblBrand = new JLabel("CoffeePOS");
        lblBrand.setFont(new Font(AppConstants.FONT_FAMILY, Font.BOLD, 20));
        lblBrand.setForeground(Color.WHITE);
        lblBrand.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblBrand.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        brand.add(lblLogo);
        brand.add(lblBrand);

        sidebarNav = new JPanel();
        sidebarNav.setOpaque(false);
        sidebarNav.setLayout(new BoxLayout(sidebarNav, BoxLayout.Y_AXIS));
        sidebarNav.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));

        itemDashboard = navItem("Dashboard", "dashboard", true, e -> {
            showContent(dashboardHome);
            loadData();
            setActive(itemDashboard);
        });
        sidebarNav.add(itemDashboard);
        sidebarNav.add(Box.createVerticalStrut(2));

        masterHeader = navGroupHeader("Master Data", "category");
        masterSubPanel = new JPanel();
        masterSubPanel.setOpaque(false);
        masterSubPanel.setLayout(new BoxLayout(masterSubPanel, BoxLayout.Y_AXIS));
        masterSubPanel.add(subItem("Produk", "coffee", e -> { showContent(new coffeepos.view.master.ProdukPanel()); setActive(null); }));
        masterSubPanel.add(subItem("Kategori", "category", e -> { showContent(new coffeepos.view.master.KategoriForm()); setActive(null); }));
        masterSubPanel.add(subItem("Pegawai", "users", e -> { showContent(new coffeepos.view.master.PegawaiForm()); setActive(null); }));
        masterSubPanel.add(subItem("Customer", "user", e -> { showContent(new coffeepos.view.master.CustomerForm()); setActive(null); }));
        masterSubPanel.add(subItem("Meja", "table", e -> { showContent(new coffeepos.view.master.MejaPanel()); setActive(null); }));
        masterSubPanel.setVisible(false);
        sidebarNav.add(masterHeader);
        sidebarNav.add(masterSubPanel);
        sidebarNav.add(Box.createVerticalStrut(2));

        itemTransaksi = navItem("Transaksi", "cart", false, e -> {
            showContent(new coffeepos.view.transaksi.OrderPanel(this::showContent));
            setActive(itemTransaksi);
        });
        sidebarNav.add(itemTransaksi);
        sidebarNav.add(Box.createVerticalStrut(2));

        laporanHeader = navGroupHeader("Laporan", "chart");
        laporanSubPanel = new JPanel();
        laporanSubPanel.setOpaque(false);
        laporanSubPanel.setLayout(new BoxLayout(laporanSubPanel, BoxLayout.Y_AXIS));
        laporanSubPanel.add(subItem("Laporan Produk", "coffee", e -> { showContent(new coffeepos.view.laporan.LaporanProdukPanel()); setActive(null); }));
        laporanSubPanel.add(subItem("Laporan Pegawai", "users", e -> { showContent(new coffeepos.view.laporan.LaporanPegawaiPanel()); setActive(null); }));
        laporanSubPanel.add(subItem("Laporan Penjualan", "receipt", e -> { showContent(new coffeepos.view.laporan.LaporanPenjualanPanel()); setActive(null); }));
        laporanSubPanel.add(subItem("Laporan Pendapatan", "wallet", e -> { showContent(new coffeepos.view.laporan.LaporanPendapatanPanel()); setActive(null); }));
        laporanSubPanel.setVisible(false);
        sidebarNav.add(laporanHeader);
        sidebarNav.add(laporanSubPanel);
        sidebarNav.add(Box.createVerticalStrut(2));

        masterHeader.setOnClick(e -> { toggleGroup(masterSubPanel, masterHeader, laporanSubPanel, laporanHeader); setActive(null); });
        laporanHeader.setOnClick(e -> { toggleGroup(laporanSubPanel, laporanHeader, masterSubPanel, masterHeader); setActive(null); });

        itemPengaturan = navItem("Pengaturan", "settings", false, e -> {
            showContent(new coffeepos.view.setting.SettingPanel());
            setActive(itemPengaturan);
        });
        sidebarNav.add(itemPengaturan);
        sidebarNav.add(Box.createVerticalGlue());

        topLevelItems.add(itemDashboard);
        topLevelItems.add(itemTransaksi);
        topLevelItems.add(itemPengaturan);

        JScrollPane navScroll = new JScrollPane(sidebarNav);
        navScroll.setBorder(null);
        navScroll.setOpaque(false);
        navScroll.getViewport().setOpaque(false);
        navScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        navScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        JPanel logoutWrap = new JPanel(new BorderLayout());
        logoutWrap.setOpaque(false);
        logoutWrap.setBorder(BorderFactory.createEmptyBorder(8, 0, 20, 0));
        logoutWrap.add(navItem("Logout", "logout", false, e -> logout()), BorderLayout.CENTER);

        sidebar.add(brand, BorderLayout.NORTH);
        sidebar.add(navScroll, BorderLayout.CENTER);
        sidebar.add(logoutWrap, BorderLayout.SOUTH);
        return sidebar;
    }

    private void toggleGroup(JPanel subPanel, SidebarItem header, JPanel otherPanel, SidebarItem otherHeader) {
        boolean show = !subPanel.isVisible();
        otherPanel.setVisible(false);
        otherHeader.setExpanded(false);
        subPanel.setVisible(show);
        header.setExpanded(show);
        sidebarNav.revalidate();
        sidebarNav.repaint();
    }

    private SidebarItem navItem(String text, String icon, boolean active, ActionListener onClick) {
        SidebarItem item = new SidebarItem(text, icon, 14, false, false);
        item.setActive(active);
        item.setOnClick(onClick);
        return item;
    }

    private SidebarItem navGroupHeader(String text, String icon) {
        return new SidebarItem(text, icon, 14, false, true);
    }

    private SidebarItem subItem(String text, String icon, ActionListener onClick) {
        SidebarItem item = new SidebarItem(text, icon, 13, true, false);
        item.setOnClick(onClick);
        return item;
    }

    // ==================== DASHBOARD HOME (KONTEN DEFAULT) ====================

    private JPanel buildDashboardHome() {
        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(AppConstants.BACKGROUND);
        content.setBorder(BorderFactory.createEmptyBorder(24, 28, 28, 28));
        content.add(buildHeader(), BorderLayout.NORTH);

        JPanel middle = new JPanel();
        middle.setOpaque(false);
        middle.setLayout(new BoxLayout(middle, BoxLayout.Y_AXIS));
        middle.setBorder(BorderFactory.createEmptyBorder(22, 0, 0, 0));
        JPanel cards = buildCards();
        cards.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel lower = buildLower();
        lower.setAlignmentX(Component.LEFT_ALIGNMENT);
        middle.add(cards);
        middle.add(Box.createVerticalStrut(24));
        middle.add(lower);
        content.add(middle, BorderLayout.CENTER);
        return content;
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("Dashboard");
        title.setFont(new Font(AppConstants.FONT_FAMILY, Font.BOLD, 28));
        title.setForeground(AppConstants.SIDEBAR);
        header.add(title, BorderLayout.WEST);

        JPanel who = new JPanel();
        who.setOpaque(false);
        who.setLayout(new BoxLayout(who, BoxLayout.Y_AXIS));
        lblUserName = new JLabel();
        lblUserName.setFont(new Font(AppConstants.FONT_FAMILY, Font.BOLD, 13));
        lblUserName.setForeground(AppConstants.SIDEBAR);
        lblUserName.setAlignmentX(Component.RIGHT_ALIGNMENT);
        JLabel role = new JLabel("User aktif");
        role.setForeground(AppConstants.BUTTON);
        role.setAlignmentX(Component.RIGHT_ALIGNMENT);
        who.add(lblUserName);
        who.add(role);

        JPanel dateTime = new JPanel();
        dateTime.setOpaque(false);
        dateTime.setLayout(new BoxLayout(dateTime, BoxLayout.Y_AXIS));
        JLabel date = new JLabel(DateHelper.getDisplayDate());
        date.setForeground(AppConstants.BUTTON);
        date.setAlignmentX(Component.RIGHT_ALIGNMENT);
        lblTime = new JLabel();
        lblTime.setFont(new Font(AppConstants.FONT_FAMILY, Font.BOLD, 14));
        lblTime.setForeground(AppConstants.PRIMARY);
        lblTime.setAlignmentX(Component.RIGHT_ALIGNMENT);
        dateTime.add(date);
        dateTime.add(lblTime);

        JPanel infoWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 18, 0));
        infoWrap.setOpaque(false);
        infoWrap.add(who);
        infoWrap.add(dateTime);
        header.add(infoWrap, BorderLayout.EAST);
        return header;
    }

    private JPanel buildCards() {
        JPanel cards = new JPanel(new GridLayout(1, 4, 12, 0));
        cards.setOpaque(false);
        cards.setPreferredSize(new Dimension(10, 132));
        cards.setMaximumSize(new Dimension(Integer.MAX_VALUE, 132));

        cardProduk = new StatCard("Total Produk", "coffee", AppConstants.PRIMARY);
        cardPegawai = new StatCard("Total Pegawai", "users", AppConstants.BUTTON);
        cardPenjualan = new StatCard("Penjualan Hari Ini", "receipt", new Color(158, 118, 40));
        cardPendapatan = new StatCard("Pendapatan Hari Ini", "wallet", AppConstants.WARNING);

        cards.add(cardProduk);
        cards.add(cardPegawai);
        cards.add(cardPenjualan);
        cards.add(cardPendapatan);
        return cards;
    }

    private JPanel buildLower() {
        JPanel lower = new JPanel(new GridLayout(1, 2, 20, 0));
        lower.setOpaque(false);
        lower.setPreferredSize(new Dimension(10, 260));
        lower.add(buildChartCard());
        lower.add(buildRecentCard());
        return lower;
    }

    private JPanel buildChartCard() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBackground(AppConstants.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(232, 222, 214)),
                BorderFactory.createEmptyBorder(16, 18, 16, 18)));
        JLabel t = new JLabel("Ringkasan Penjualan");
        t.setFont(new Font(AppConstants.FONT_FAMILY, Font.BOLD, 16));
        t.setForeground(AppConstants.SIDEBAR);
        chartPanel = new ChartPanel();
        chartPanel.setOpaque(false);
        p.add(t, BorderLayout.NORTH);
        p.add(chartPanel, BorderLayout.CENTER);
        return p;
    }

    private JPanel buildRecentCard() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBackground(AppConstants.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(232, 222, 214)),
                BorderFactory.createEmptyBorder(16, 18, 16, 18)));
        JLabel t = new JLabel("Transaksi Terbaru");
        t.setFont(new Font(AppConstants.FONT_FAMILY, Font.BOLD, 16));
        t.setForeground(AppConstants.SIDEBAR);
        recentModel = new DefaultTableModel(new Object[][]{}, new String[]{"No. Order", "Customer", "Total", "Status"}) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        JTable table = new JTable(recentModel);
        table.setRowHeight(32);
        table.getTableHeader().setFont(new Font(AppConstants.FONT_FAMILY, Font.BOLD, 12));
        table.getColumnModel().getColumn(2).setCellRenderer(rightAlign());
        table.getColumnModel().getColumn(3).setCellRenderer(new coffeepos.component.StatusBadge.Renderer());
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(null);
        p.add(t, BorderLayout.NORTH);
        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    private javax.swing.table.DefaultTableCellRenderer rightAlign() {
        javax.swing.table.DefaultTableCellRenderer r = new javax.swing.table.DefaultTableCellRenderer();
        r.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        return r;
    }

    // ==================== DATA & AKSI ====================

    private void updateClock() {
        lblTime.setText(DateHelper.getCurrentTime());
    }

    public final void loadData() {
        DashboardSummary summary = controller.loadSummary();
        cardProduk.setValue(String.valueOf(summary.getTotalProduk()));
        cardPegawai.setValue(String.valueOf(summary.getTotalPegawai()));
        cardPenjualan.setValue(String.valueOf(summary.getTotalPenjualanHariIni()));
        cardPendapatan.setValue(controller.formatCurrency(summary.getPendapatanHariIni()));
        recentModel.setRowCount(0);
        List<Object[]> rows = controller.loadRecentTransactions();
        for (Object[] row : rows) {
            recentModel.addRow(new Object[]{row[0], row[1], controller.formatCurrency((java.math.BigDecimal) row[2]), row[3]});
        }
        chartPanel.setValues(summary.getTotalPenjualanHariIni());
    }

    private void logout() {
        if (clockTimer != null) clockTimer.stop();
        authService.logout();
        new LoginForm().setVisible(true);
        dispose();
    }

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> new DashboardForm().setVisible(true));
    }

    // ==================== KOMPONEN SIDEBAR KUSTOM ====================

    /**
     * Satu baris menu di sidebar: icon + label (+ chevron kalau grup yang bisa
     * dibuka/tutup). Dipakai untuk item level atas maupun sub-item indented.
     * Icon digambar lewat IconPainter (vector), bukan lagi file PNG.
     */
    private static class SidebarItem extends JPanel {
        private final JLabel textLabel;
        private final JLabel chevronLabel;
        private boolean active = false;
        private ActionListener onClick;

        SidebarItem(String text, String iconName, int fontSize, boolean indent, boolean isGroup) {
            setOpaque(true);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setLayout(new BorderLayout(10, 0));
            setBorder(BorderFactory.createEmptyBorder(indent ? 8 : 10, indent ? 54 : 24, indent ? 8 : 10, 16));
            setBackground(AppConstants.SIDEBAR);

            JLabel iconLabel = new JLabel(IconPainter.icon(iconName, indent ? 15 : 17, new Color(245, 238, 231)));
            iconLabel.setOpaque(false);

            textLabel = new JLabel(text);
            textLabel.setFont(new Font(AppConstants.FONT_FAMILY, indent ? Font.PLAIN : Font.BOLD, fontSize));
            textLabel.setForeground(new Color(245, 238, 231));
            textLabel.setOpaque(false);

            JPanel left = new JPanel(new BorderLayout(10, 0));
            left.setOpaque(false);
            left.add(iconLabel, BorderLayout.WEST);
            left.add(textLabel, BorderLayout.CENTER);
            add(left, BorderLayout.CENTER);

            chevronLabel = new JLabel(isGroup ? "\u25B8" : "");
            chevronLabel.setFont(new Font(AppConstants.FONT_FAMILY, Font.PLAIN, 11));
            chevronLabel.setForeground(new Color(196, 178, 165));
            chevronLabel.setOpaque(false);
            add(chevronLabel, BorderLayout.EAST);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    if (!active) setBackground(new Color(82, 55, 49));
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    if (!active) setBackground(AppConstants.SIDEBAR);
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    if (onClick != null) onClick.actionPerformed(new ActionEvent(SidebarItem.this, ActionEvent.ACTION_PERFORMED, "click"));
                }
            });
        }

        void setActive(boolean active) {
            this.active = active;
            setBackground(active ? AppConstants.PRIMARY : AppConstants.SIDEBAR);
        }

        void setExpanded(boolean expanded) {
            chevronLabel.setText(chevronLabel.getText().isEmpty() ? "" : (expanded ? "\u25BE" : "\u25B8"));
        }

        void setOnClick(ActionListener listener) {
            this.onClick = listener;
        }

        @Override
        public Dimension getMaximumSize() {
            return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
        }
    }

    private static class ChartPanel extends javax.swing.JPanel {
        private int total;

        void setValues(int total) {
            this.total = total;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            g2.setColor(new Color(238, 229, 221));
            for (int i = 1; i < 5; i++) {
                int y = i * h / 5;
                g2.drawLine(12, y, w - 12, y);
            }
            int[] vals = {42, 65, 48, 80, 58, 92, Math.max(12, Math.min(100, total * 4 + 25))};
            int max = 100;
            g2.setColor(AppConstants.PRIMARY);
            java.awt.Point prev = null;
            for (int i = 0; i < vals.length; i++) {
                int x = 24 + i * (w - 48) / (vals.length - 1);
                int y = h - 22 - (vals[i] * (h - 42) / max);
                if (prev != null) g2.drawLine(prev.x, prev.y, x, y);
                g2.fillOval(x - 4, y - 4, 8, 8);
                prev = new java.awt.Point(x, y);
            }
            g2.setColor(new Color(141, 110, 99));
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            g2.drawString("Sen", 18, h - 5);
            g2.drawString("Sel", w / 2 - 8, h - 5);
            g2.drawString("Min", w - 34, h - 5);
            g2.dispose();
        }
    }
}
