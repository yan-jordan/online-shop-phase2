package shop.gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import shop.gui.panel.AddressesPanel;
import shop.gui.panel.AdminInventoryPanel;
import shop.gui.panel.AdminOrdersPanel;
import shop.gui.panel.CartPanel;
import shop.gui.panel.CatalogPanel;
import shop.gui.panel.OrdersPanel;
import shop.gui.panel.ProfilePanel;
import shop.model.User;

public final class MainFrame extends JFrame {
    public static final String CATALOG = "catalog";
    public static final String CART = "cart";
    public static final String ORDERS = "orders";
    public static final String ADDRESSES = "addresses";
    public static final String PROFILE = "profile";
    public static final String ADMIN_INVENTORY = "admin-inventory";
    public static final String ADMIN_ORDERS = "admin-orders";

    private final ShopContext context;
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final Map<String, NavItem> navButtons = new LinkedHashMap<>();
    private final JPanel adminSection = new JPanel();
    private final JLabel accountLabel = GuiTheme.muted("مهمان");
    private final JButton themeToggle = GuiTheme.quietButton("حالت روشن");
    private final JButton loginButton = GuiTheme.primaryButton("ورود");
    private final JButton registerButton = GuiTheme.ghostButton("ثبت‌نام");
    private final JButton logoutButton = GuiTheme.ghostButton("خروج");
    private final JButton cartButton = GuiTheme.ghostButton("سبد · ۰");
    private final JPanel root = new JPanel(new BorderLayout());
    private final JPanel header = new JPanel(new BorderLayout(12, 0));
    private final JPanel sidebar = new JPanel(new BorderLayout());
    private String activePage = CATALOG;

    private final CatalogPanel catalogPanel;
    private final CartPanel cartPanel;
    private final OrdersPanel ordersPanel;
    private final AddressesPanel addressesPanel;
    private final ProfilePanel profilePanel;
    private final AdminInventoryPanel adminInventoryPanel;
    private final AdminOrdersPanel adminOrdersPanel;

    public MainFrame(ShopContext context) {
        super("کتاب‌فروشی");
        this.context = context;
        GuiTheme.applyUiDefaults();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1024, 700));
        setPreferredSize(new Dimension(1440, 900));
        applyComponentOrientation(java.awt.ComponentOrientation.RIGHT_TO_LEFT);

        catalogPanel = new CatalogPanel(context, this);
        cartPanel = new CartPanel(context, this);
        ordersPanel = new OrdersPanel(context, this);
        addressesPanel = new AddressesPanel(context, this);
        profilePanel = new ProfilePanel(context, this);
        adminInventoryPanel = new AdminInventoryPanel(context, this);
        adminOrdersPanel = new AdminOrdersPanel(context, this);

        content.setOpaque(true);
        content.setBorder(new EmptyBorder(0, 0, 0, 0));
        content.add(catalogPanel, CATALOG);
        content.add(cartPanel, CART);
        content.add(ordersPanel, ORDERS);
        content.add(addressesPanel, ADDRESSES);
        content.add(profilePanel, PROFILE);
        content.add(adminInventoryPanel, ADMIN_INVENTORY);
        content.add(adminOrdersPanel, ADMIN_ORDERS);

        GuiTheme.applyRoot(root);
        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(content, BorderLayout.CENTER);
        root.add(buildNav(), BorderLayout.EAST);
        setContentPane(root);

        context.addChangeListener(this::refreshChrome);
        GuiTheme.addThemeListener(this::onThemeChanged);
        showPage(CATALOG);
        pack();
        setSize(1440, 900);
        setLocationRelativeTo(null);
        onThemeChanged();
    }

    public void showPage(String page) {
        if (needsLogin(page) && !GuiDialogs.ensureLogin(this, context)) {
            return;
        }
        if (needsAdmin(page) && !context.isAdmin()) {
            GuiDialogs.error(this, "این بخش فقط برای مدیر در دسترس است.");
            return;
        }
        activePage = page;
        cards.show(content, page);
        refreshActiveNav();
        refreshPage(page);
        refreshChrome();
    }

    public void openProduct(String productId) {
        catalogPanel.openProduct(productId);
    }

    public void refreshCurrent() {
        refreshPage(activePage);
        refreshChrome();
    }

    private boolean needsLogin(String page) {
        return page.equals(CART) || page.equals(ORDERS) || page.equals(ADDRESSES)
                || page.equals(PROFILE) || needsAdmin(page);
    }

    private boolean needsAdmin(String page) {
        return page.equals(ADMIN_INVENTORY) || page.equals(ADMIN_ORDERS);
    }

    private void refreshPage(String page) {
        switch (page) {
            case CATALOG -> catalogPanel.refresh();
            case CART -> cartPanel.refresh();
            case ORDERS -> ordersPanel.refresh();
            case ADDRESSES -> addressesPanel.refresh();
            case PROFILE -> profilePanel.refresh();
            case ADMIN_INVENTORY -> adminInventoryPanel.refresh();
            case ADMIN_ORDERS -> adminOrdersPanel.refresh();
            default -> {
            }
        }
    }

    private JPanel buildHeader() {
        header.setPreferredSize(new Dimension(100, 56));
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, GuiTheme.border()),
                new EmptyBorder(0, GuiTheme.SPACE_LG, 0, GuiTheme.SPACE_LG)));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 10));
        left.setOpaque(false);
        themeToggle.addActionListener(event -> GuiTheme.toggleMode());
        loginButton.addActionListener(event -> GuiDialogs.showLogin(this, context));
        registerButton.addActionListener(event -> GuiDialogs.showRegister(this, context));
        logoutButton.addActionListener(event -> {
            context.users().logout();
            context.notifyChanged();
            showPage(CATALOG);
        });
        cartButton.addActionListener(event -> showPage(CART));
        left.add(themeToggle);
        left.add(cartButton);
        left.add(loginButton);
        left.add(registerButton);
        left.add(logoutButton);

        JPanel right = new JPanel();
        right.setOpaque(false);
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
        accountLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);
        right.setBorder(new EmptyBorder(14, 0, 0, 0));
        right.add(accountLabel);

        header.add(left, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JPanel buildNav() {
        sidebar.setPreferredSize(new Dimension(168, 100));
        sidebar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 1, 0, 0, GuiTheme.border()),
                new EmptyBorder(GuiTheme.SPACE_LG, GuiTheme.SPACE_SM, GuiTheme.SPACE_LG, GuiTheme.SPACE_SM)));

        JLabel wordmark = new JLabel("کتاب‌خانه");
        wordmark.setFont(GuiTheme.WORDMARK);
        wordmark.setForeground(GuiTheme.text());
        wordmark.setBorder(new EmptyBorder(0, 10, GuiTheme.SPACE_LG, 10));
        wordmark.setHorizontalAlignment(JLabel.RIGHT);

        JPanel buttons = new JPanel();
        buttons.setOpaque(false);
        buttons.setLayout(new BoxLayout(buttons, BoxLayout.Y_AXIS));
        addNav(buttons, CATALOG, GuiTheme.IconKind.CATALOG, "کاتالوگ");
        addNav(buttons, CART, GuiTheme.IconKind.CART, "سبد خرید");
        addNav(buttons, ORDERS, GuiTheme.IconKind.ORDERS, "سفارش‌ها");
        addNav(buttons, ADDRESSES, GuiTheme.IconKind.ADDRESS, "آدرس‌ها");
        addNav(buttons, PROFILE, GuiTheme.IconKind.PROFILE, "پروفایل");

        adminSection.setOpaque(false);
        adminSection.setLayout(new BoxLayout(adminSection, BoxLayout.Y_AXIS));
        adminSection.setBorder(new EmptyBorder(GuiTheme.SPACE_LG, 0, 0, 0));
        JLabel adminTitle = GuiTheme.muted("مدیریت");
        adminTitle.setBorder(new EmptyBorder(0, 12, 8, 12));
        adminTitle.setAlignmentX(Component.RIGHT_ALIGNMENT);
        adminSection.add(adminTitle);
        addNav(adminSection, ADMIN_INVENTORY, GuiTheme.IconKind.ADMIN, "موجودی");
        addNav(adminSection, ADMIN_ORDERS, GuiTheme.IconKind.ORDERS_ALL, "سفارش‌ها");
        adminSection.setVisible(false);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.add(buttons);
        body.add(adminSection);

        sidebar.add(wordmark, BorderLayout.NORTH);
        sidebar.add(body, BorderLayout.CENTER);
        return sidebar;
    }

    private void addNav(JPanel parent, String page, GuiTheme.IconKind icon, String title) {
        NavItem item = new NavItem(icon, title);
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        item.setAlignmentX(Component.RIGHT_ALIGNMENT);
        item.addActionListener(event -> showPage(page));
        navButtons.put(page, item);
        parent.add(item);
        parent.add(Box.createVerticalStrut(4));
    }

    private void refreshActiveNav() {
        for (Map.Entry<String, NavItem> entry : navButtons.entrySet()) {
            entry.getValue().setActive(entry.getKey().equals(activePage));
        }
    }

    private void refreshChrome() {
        User user = context.currentUser().orElse(null);
        if (user == null) {
            accountLabel.setText("مهمان");
            loginButton.setVisible(true);
            registerButton.setVisible(true);
            logoutButton.setVisible(false);
        } else {
            accountLabel.setText(user.getFullName() + (context.isAdmin() ? " · مدیر" : ""));
            accountLabel.setToolTipText(user.getLogin());
            loginButton.setVisible(false);
            registerButton.setVisible(false);
            logoutButton.setVisible(true);
        }
        cartButton.setText("سبد " + toPersianDigits(context.cartItemCount()));
        adminSection.setVisible(context.isAdmin());
        themeToggle.setText(GuiTheme.isDark() ? "حالت روشن" : "حالت تاریک");
        refreshActiveNav();
        revalidate();
        repaint();
    }

    private void onThemeChanged() {
        GuiTheme.applyRoot(root);
        header.setBackground(GuiTheme.chrome());
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, GuiTheme.border()),
                new EmptyBorder(0, GuiTheme.SPACE_LG, 0, GuiTheme.SPACE_LG)));
        sidebar.setBackground(GuiTheme.chrome());
        sidebar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 1, 0, 0, GuiTheme.border()),
                new EmptyBorder(GuiTheme.SPACE_LG, GuiTheme.SPACE_SM, GuiTheme.SPACE_LG, GuiTheme.SPACE_SM)));
        content.setBackground(GuiTheme.canvas());
        themeToggle.setText(GuiTheme.isDark() ? "حالت روشن" : "حالت تاریک");
        accountLabel.setForeground(GuiTheme.muted());
        GuiTheme.applyTree(getRootPane());
        catalogPanel.applyTheme();
        cartPanel.applyTheme();
        ordersPanel.applyTheme();
        addressesPanel.applyTheme();
        profilePanel.applyTheme();
        adminInventoryPanel.applyTheme();
        adminOrdersPanel.applyTheme();
        refreshChrome();
        getContentPane().revalidate();
        getContentPane().repaint();
    }

    private static String toPersianDigits(int value) {
        String western = Integer.toString(value);
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < western.length(); i++) {
            char ch = western.charAt(i);
            builder.append(ch >= '0' && ch <= '9' ? (char) ('۰' + (ch - '0')) : ch);
        }
        return builder.toString();
    }

    private static final class NavItem extends JButton {
        private final GuiTheme.IconKind icon;
        private final String title;
        private boolean active;

        private NavItem(GuiTheme.IconKind icon, String title) {
            this.icon = icon;
            this.title = title;
            setText(" ");
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
            setActive(false);
        }

        private void setActive(boolean active) {
            this.active = active;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (active) {
                g2.setColor(GuiTheme.accentSoft());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(GuiTheme.accent());
                g2.fillRoundRect(getWidth() - 3, 8, 2, getHeight() - 16, 2, 2);
            } else if (getModel().isRollover() || getModel().isPressed()) {
                g2.setColor(GuiTheme.surfaceRaised());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
            }
            if (hasFocus()) {
                g2.setColor(GuiTheme.focus());
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 7, 7);
            }
            Color iconColor = active ? GuiTheme.accent() : GuiTheme.muted();
            GuiTheme.paintIcon(g2, icon, getWidth() - 28, getHeight() / 2 - 7, 14, iconColor);
            g2.setFont(GuiTheme.BODY);
            g2.setColor(active ? GuiTheme.accent() : GuiTheme.text());
            int textWidth = g2.getFontMetrics().stringWidth(title);
            g2.drawString(title, getWidth() - 40 - textWidth, getHeight() / 2 + 5);
            g2.dispose();
        }
    }
}
