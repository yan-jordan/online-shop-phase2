package shop.gui.panel;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;
import shop.gui.GuiDialogs;
import shop.gui.GuiTexts;
import shop.gui.GuiTheme;
import shop.gui.ShopContext;
import shop.model.Order;
import shop.model.OrderItem;
import shop.model.OrderStatus;
import shop.model.Payment;
import shop.model.PaymentStatus;

public final class OrderDetailDialog extends JDialog {
    private final ShopContext context;
    private final String orderId;
    private final Runnable onChanged;
    private final JLabel statusLabel = GuiTheme.heading(" ");
    private final JPanel itemsPanel = new JPanel();
    private final JPanel paymentsPanel = new JPanel();
    private final JButton payButton = GuiTheme.primaryButton("پرداخت سفارش");

    private OrderDetailDialog(Frame owner, ShopContext context, String orderId, Runnable onChanged) {
        super(owner, "جزئیات سفارش", true);
        this.context = context;
        this.orderId = orderId;
        this.onChanged = onChanged;
        setComponentOrientation(java.awt.ComponentOrientation.RIGHT_TO_LEFT);
        setMinimumSize(new Dimension(700, 520));

        JPanel root = new JPanel(new BorderLayout(12, 12));
        GuiTheme.applyRoot(root);
        root.setBorder(new EmptyBorder(16, 16, 16, 16));

        itemsPanel.setOpaque(false);
        itemsPanel.setLayout(new BoxLayout(itemsPanel, BoxLayout.Y_AXIS));
        paymentsPanel.setOpaque(false);
        paymentsPanel.setLayout(new BoxLayout(paymentsPanel, BoxLayout.Y_AXIS));

        JPanel top = GuiTheme.card();
        top.setLayout(new BorderLayout(8, 8));
        top.add(statusLabel, BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout(12, 12));
        center.setOpaque(false);
        JPanel itemsCard = GuiTheme.card();
        itemsCard.setLayout(new BorderLayout(8, 8));
        itemsCard.add(GuiTheme.heading("اقلام سفارش"), BorderLayout.NORTH);
        itemsCard.add(itemsPanel, BorderLayout.CENTER);
        JPanel payCard = GuiTheme.card();
        payCard.setLayout(new BorderLayout(8, 8));
        payCard.add(GuiTheme.heading("تاریخچه پرداخت"), BorderLayout.NORTH);
        payCard.add(paymentsPanel, BorderLayout.CENTER);
        center.add(itemsCard, BorderLayout.CENTER);
        center.add(payCard, BorderLayout.SOUTH);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        JButton armFail = GuiTheme.secondaryButton("دمو: پرداخت بعدی ناموفق");
        armFail.addActionListener(event -> {
            context.gateway().failNextPayment();
            GuiDialogs.info(this, "پرداخت بعدی ناموفق خواهد بود (دمو).");
        });
        payButton.addActionListener(event -> pay());
        JButton close = GuiTheme.secondaryButton("بستن");
        close.addActionListener(event -> dispose());
        actions.add(payButton);
        actions.add(armFail);
        actions.add(close);

        root.add(top, BorderLayout.NORTH);
        root.add(GuiTheme.scroll(center), BorderLayout.CENTER);
        root.add(actions, BorderLayout.SOUTH);
        setContentPane(root);
        getContentPane().setBackground(GuiTheme.canvas());
        GuiTheme.applyTree(root);
        reload();
        pack();
        setLocationRelativeTo(owner);
    }

    public static void show(Frame owner, ShopContext context, String orderId, Runnable onChanged) {
        new OrderDetailDialog(owner, context, orderId, onChanged).setVisible(true);
    }

    private void reload() {
        itemsPanel.removeAll();
        paymentsPanel.removeAll();
        try {
            Order order = context.orders().getOwnOrder(orderId);
            statusLabel.setText(GuiTexts.orderStatus(order.getStatus())
                    + "  |  مبلغ: " + order.getTotal() + " واحد");
            statusLabel.setForeground(order.getStatus() == OrderStatus.PAID
                    ? GuiTheme.success() : GuiTheme.warning());

            JTextArea address = GuiTheme.area(3, 40);
            address.setEditable(false);
            address.setText("گیرنده: " + order.getAddress().receiver()
                    + "\nتلفن: " + order.getAddress().phone()
                    + "\nآدرس: " + order.getAddress().city() + "، " + order.getAddress().street()
                    + (order.getAddress().postalCode().isBlank() ? ""
                    : "\nکد پستی: " + order.getAddress().postalCode()));
            itemsPanel.add(address);
            itemsPanel.add(Box.createVerticalStrut(8));
            for (OrderItem item : order.getItems()) {
                JLabel line = GuiTheme.label(item.productName() + " × " + item.quantity()
                        + " = " + item.total());
                GuiTheme.markLtr(line);
                itemsPanel.add(line);
                itemsPanel.add(Box.createVerticalStrut(4));
            }

            List<Payment> payments = context.orders().paymentHistory(orderId);
            if (payments.isEmpty()) {
                paymentsPanel.add(GuiTheme.muted("هنوز پرداختی ثبت نشده است."));
            } else {
                for (Payment payment : payments) {
                    JLabel line = GuiTheme.label(GuiTexts.paymentStatus(payment.status())
                            + " — مبلغ " + payment.amount());
                    line.setForeground(payment.status() == PaymentStatus.SUCCESS
                            ? GuiTheme.success() : GuiTheme.danger());
                    GuiTheme.markLtr(line);
                    paymentsPanel.add(line);
                    paymentsPanel.add(Box.createVerticalStrut(4));
                }
            }
            payButton.setEnabled(order.getStatus() != OrderStatus.PAID);
            payButton.setText(order.getStatus() == OrderStatus.PAID
                    ? "پرداخت شده" : "پرداخت / تلاش مجدد");
        } catch (IllegalArgumentException | IllegalStateException exception) {
            GuiDialogs.error(this, GuiTexts.translate(exception.getMessage()));
        }
        itemsPanel.revalidate();
        paymentsPanel.revalidate();
        repaint();
    }

    private void pay() {
        context.runService(() -> {
            Payment payment = context.orders().pay(orderId);
            onChanged.run();
            reload();
            if (payment.status() == PaymentStatus.SUCCESS) {
                GuiDialogs.info(this, "پرداخت با موفقیت انجام شد.");
            } else {
                GuiDialogs.error(this, "پرداخت ناموفق بود. می‌توانید دوباره تلاش کنید.");
            }
        }, message -> GuiDialogs.error(this, message));
    }
}
