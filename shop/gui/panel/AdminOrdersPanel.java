package shop.gui.panel;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import shop.gui.GuiDialogs;
import shop.gui.GuiTexts;
import shop.gui.GuiTheme;
import shop.gui.MainFrame;
import shop.gui.ShopContext;
import shop.model.Order;
import shop.model.OrderItem;
import shop.model.OrderStatus;

public final class AdminOrdersPanel extends JPanel {
    private final ShopContext context;
    private final DefaultTableModel model = new DefaultTableModel(
            new String[] {"وضعیت", "مبلغ", "گیرنده", "شهر", "اقلام"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);
    private final JComboBox<StatusItem> statusBox = new JComboBox<>();

    public AdminOrdersPanel(ShopContext context, MainFrame frame) {
        this.context = context;
        setOpaque(false);
        setLayout(new BorderLayout(GuiTheme.SPACE_LG, GuiTheme.SPACE_LG));
        setBorder(new javax.swing.border.EmptyBorder(
                GuiTheme.SPACE_LG, GuiTheme.SPACE_XL, GuiTheme.SPACE_XL, GuiTheme.SPACE_XL));

        statusBox.addItem(new StatusItem(null, "همه وضعیت‌ها"));
        statusBox.addItem(new StatusItem(OrderStatus.PENDING, GuiTexts.orderStatus(OrderStatus.PENDING)));
        statusBox.addItem(new StatusItem(OrderStatus.PAID, GuiTexts.orderStatus(OrderStatus.PAID)));
        GuiTheme.styleCombo(statusBox);
        GuiTheme.styleTable(table);
        table.getColumnModel().getColumn(0).setPreferredWidth(120);
        table.getColumnModel().getColumn(1).setPreferredWidth(90);
        table.getColumnModel().getColumn(2).setPreferredWidth(120);
        table.getColumnModel().getColumn(3).setPreferredWidth(100);
        table.getColumnModel().getColumn(4).setPreferredWidth(280);

        JPanel top = GuiTheme.card();
        top.setLayout(new BorderLayout(8, 8));
        top.add(GuiTheme.heading("همه سفارش‌ها (مدیر)"), BorderLayout.CENTER);
        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filters.setOpaque(false);
        JButton refresh = GuiTheme.primaryButton("اعمال فیلتر");
        refresh.addActionListener(event -> refresh());
        filters.add(refresh);
        filters.add(statusBox);
        filters.add(GuiTheme.label("وضعیت"));
        top.add(filters, BorderLayout.SOUTH);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(javax.swing.BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(GuiTheme.surface());

        JPanel tableCard = GuiTheme.card();
        tableCard.setLayout(new BorderLayout());
        tableCard.add(scroll, BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);
        add(tableCard, BorderLayout.CENTER);
    }

    public void applyTheme() {
        setOpaque(false);
        GuiTheme.styleCombo(statusBox);
        GuiTheme.styleTable(table);
        GuiTheme.applyTree(this);
        refresh();
    }

    public void refresh() {
        model.setRowCount(0);
        if (!context.isAdmin()) {
            return;
        }
        try {
            StatusItem selected = (StatusItem) statusBox.getSelectedItem();
            OrderStatus status = selected == null ? null : selected.status();
            List<Order> orders = context.orders().allOrders(status);
            for (Order order : orders) {
                StringBuilder items = new StringBuilder();
                for (OrderItem item : order.getItems()) {
                    if (items.length() > 0) {
                        items.append(" · ");
                    }
                    items.append(item.productName()).append("×").append(item.quantity());
                }
                model.addRow(new Object[] {
                        GuiTexts.orderStatus(order.getStatus()),
                        order.getTotal().toString(),
                        order.getAddress().receiver(),
                        order.getAddress().city(),
                        items.toString()
                });
            }
        } catch (IllegalArgumentException | IllegalStateException exception) {
            GuiDialogs.error(this, GuiTexts.translate(exception.getMessage()));
        }
    }

    private record StatusItem(OrderStatus status, String label) {
        @Override
        public String toString() {
            return label;
        }
    }
}
