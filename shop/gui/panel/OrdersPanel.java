package shop.gui.panel;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import shop.gui.GuiDialogs;
import shop.gui.GuiTexts;
import shop.gui.GuiTheme;
import shop.gui.MainFrame;
import shop.gui.ShopContext;
import shop.model.Order;
import shop.model.OrderStatus;

public final class OrdersPanel extends JPanel {
    private final ShopContext context;
    private final MainFrame frame;
    private final JPanel list = new JPanel();
    private final JCheckBox failNext = new JCheckBox("دمو: پرداخت بعدی ناموفق شود");

    public OrdersPanel(ShopContext context, MainFrame frame) {
        this.context = context;
        this.frame = frame;
        setOpaque(false);
        setLayout(new BorderLayout(GuiTheme.SPACE_LG, GuiTheme.SPACE_LG));
        setBorder(new javax.swing.border.EmptyBorder(
                GuiTheme.SPACE_LG, GuiTheme.SPACE_XL, GuiTheme.SPACE_XL, GuiTheme.SPACE_XL));

        list.setOpaque(false);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));

        JPanel top = GuiTheme.card();
        top.setLayout(new BorderLayout(8, 8));
        top.add(GuiTheme.heading("سفارش‌های من"), BorderLayout.CENTER);
        failNext.setOpaque(false);
        failNext.setFont(GuiTheme.BODY);
        failNext.setForeground(GuiTheme.warning());
        JPanel demo = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        demo.setOpaque(false);
        JButton applyFail = GuiTheme.secondaryButton("اعمال حالت دمو");
        applyFail.addActionListener(event -> {
            if (failNext.isSelected()) {
                context.gateway().failNextPayment();
                GuiDialogs.info(this, "پرداخت بعدی به‌صورت دمو ناموفق خواهد بود.");
            } else {
                GuiDialogs.info(this, "برای فعال‌سازی، گزینه دمو را تیک بزنید و دوباره اعمال کنید.");
            }
        });
        demo.add(applyFail);
        demo.add(failNext);
        top.add(demo, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);
        add(GuiTheme.scroll(list), BorderLayout.CENTER);
    }

    public void applyTheme() {
        setOpaque(false);
        failNext.setForeground(GuiTheme.warning());
        GuiTheme.applyTree(this);
        refresh();
    }

    public void refresh() {
        list.removeAll();
        if (!context.isLoggedIn()) {
            list.add(GuiTheme.muted("برای مشاهده سفارش‌ها وارد شوید."));
            list.revalidate();
            list.repaint();
            return;
        }
        try {
            List<Order> orders = context.orders().myOrders();
            if (orders.isEmpty()) {
                list.add(GuiTheme.muted("هنوز سفارشی ثبت نکرده‌اید."));
            } else {
                for (Order order : orders) {
                    list.add(buildCard(order));
                    list.add(Box.createVerticalStrut(10));
                }
            }
        } catch (IllegalArgumentException | IllegalStateException exception) {
            GuiDialogs.error(this, GuiTexts.translate(exception.getMessage()));
        }
        list.revalidate();
        list.repaint();
    }

    private JPanel buildCard(Order order) {
        JPanel card = GuiTheme.card();
        card.setLayout(new BorderLayout(10, 8));
        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        GuiTheme.StatusBadge status = order.getStatus() == OrderStatus.PAID
                ? GuiTheme.statusBadge(GuiTexts.orderStatus(order.getStatus()),
                GuiTheme.success(), GuiTheme.successSoft())
                : GuiTheme.statusBadge(GuiTexts.orderStatus(order.getStatus()),
                GuiTheme.warning(), GuiTheme.warningSoft());
        status.setAlignmentX(Component.RIGHT_ALIGNMENT);
        JLabel total = GuiTheme.price("مبلغ: " + order.getTotal() + " واحد");
        total.setAlignmentX(Component.RIGHT_ALIGNMENT);
        JLabel address = GuiTheme.muted(order.getAddress().city() + "، " + order.getAddress().street()
                + " — " + order.getAddress().receiver());
        address.setAlignmentX(Component.RIGHT_ALIGNMENT);
        info.add(status);
        info.add(Box.createVerticalStrut(8));
        info.add(total);
        info.add(Box.createVerticalStrut(4));
        info.add(address);
        card.add(info, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        JButton details = GuiTheme.secondaryButton("جزئیات");
        details.addActionListener(event -> OrderDetailDialog.show(frame, context, order.getId(), () -> {
            context.notifyChanged();
            refresh();
        }));
        actions.add(details);
        if (order.getStatus() == OrderStatus.PENDING) {
            JButton pay = GuiTheme.primaryButton("پرداخت");
            pay.addActionListener(event -> OrderDetailDialog.show(frame, context, order.getId(), () -> {
                context.notifyChanged();
                refresh();
            }));
            actions.add(pay);
        }
        card.add(actions, BorderLayout.WEST);
        return card;
    }
}
