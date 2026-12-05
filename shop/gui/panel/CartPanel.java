package shop.gui.panel;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.List;
import java.util.Map;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;
import shop.gui.GuiDialogs;
import shop.gui.GuiTexts;
import shop.gui.GuiTheme;
import shop.gui.MainFrame;
import shop.gui.ShopContext;
import shop.model.Address;
import shop.model.Order;
import shop.model.OrderItem;
import shop.model.User;

public final class CartPanel extends JPanel {
    private final ShopContext context;
    private final MainFrame frame;
    private final JPanel itemsPanel = new JPanel();
    private final JLabel totalLabel = GuiTheme.price("جمع: ۰");
    private final JComboBox<AddressItem> addressBox = new JComboBox<>();

    public CartPanel(ShopContext context, MainFrame frame) {
        this.context = context;
        this.frame = frame;
        setOpaque(false);
        setLayout(new BorderLayout(GuiTheme.SPACE_LG, GuiTheme.SPACE_LG));
        setBorder(new EmptyBorder(GuiTheme.SPACE_LG, GuiTheme.SPACE_XL, GuiTheme.SPACE_XL, GuiTheme.SPACE_XL));

        itemsPanel.setOpaque(false);
        itemsPanel.setLayout(new BoxLayout(itemsPanel, BoxLayout.Y_AXIS));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(GuiTheme.title("سبد خرید"), BorderLayout.EAST);

        JPanel summary = GuiTheme.card();
        summary.setLayout(new BoxLayout(summary, BoxLayout.Y_AXIS));
        summary.setPreferredSize(new Dimension(300, 220));
        GuiTheme.styleCombo(addressBox);
        addressBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        addressBox.setAlignmentX(Component.RIGHT_ALIGNMENT);
        JLabel addressLabel = GuiTheme.muted("آدرس ارسال");
        addressLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);
        totalLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);
        JButton place = GuiTheme.primaryButton("ثبت نهایی سفارش");
        place.setAlignmentX(Component.RIGHT_ALIGNMENT);
        place.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        place.addActionListener(event -> placeOrder());
        JButton clear = GuiTheme.ghostButton("خالی کردن سبد");
        clear.setAlignmentX(Component.RIGHT_ALIGNMENT);
        clear.addActionListener(event -> clearCart());
        summary.add(GuiTheme.heading("خلاصه سفارش"));
        summary.add(Box.createVerticalStrut(GuiTheme.SPACE_MD));
        summary.add(addressLabel);
        summary.add(Box.createVerticalStrut(6));
        summary.add(addressBox);
        summary.add(Box.createVerticalStrut(GuiTheme.SPACE_MD));
        summary.add(totalLabel);
        summary.add(Box.createVerticalStrut(GuiTheme.SPACE_MD));
        summary.add(place);
        summary.add(Box.createVerticalStrut(GuiTheme.SPACE_SM));
        summary.add(clear);

        add(top, BorderLayout.NORTH);
        add(GuiTheme.scroll(itemsPanel), BorderLayout.CENTER);
        add(summary, BorderLayout.WEST);
    }

    public void applyTheme() {
        setOpaque(false);
        GuiTheme.styleCombo(addressBox);
        totalLabel.setForeground(GuiTheme.text());
        GuiTheme.applyTree(this);
        refresh();
    }

    public void refresh() {
        itemsPanel.removeAll();
        if (!context.isLoggedIn()) {
            itemsPanel.add(GuiTheme.muted("برای مشاهده سبد وارد شوید."));
            totalLabel.setText("جمع: ۰");
            addressBox.removeAllItems();
            itemsPanel.revalidate();
            itemsPanel.repaint();
            return;
        }
        try {
            List<OrderItem> items = context.carts().items();
            if (items.isEmpty()) {
                itemsPanel.add(GuiTheme.muted("سبد خرید خالی است."));
            } else {
                for (OrderItem item : items) {
                    itemsPanel.add(buildLine(item));
                    itemsPanel.add(Box.createVerticalStrut(GuiTheme.SPACE_SM));
                }
            }
            totalLabel.setText("جمع: " + context.carts().total() + " واحد");
            GuiTheme.markLtr(totalLabel);

            User user = context.users().currentUser();
            DefaultComboBoxModel<AddressItem> model = new DefaultComboBoxModel<>();
            AddressItem defaultItem = null;
            AddressItem previouslySelected = (AddressItem) addressBox.getSelectedItem();
            for (Map.Entry<String, Address> entry : user.getAddresses().entrySet()) {
                AddressItem item = new AddressItem(entry.getKey(), entry.getValue());
                model.addElement(item);
                if (entry.getKey().equals(user.getDefaultAddressId())) {
                    defaultItem = item;
                }
            }
            addressBox.setModel(model);
            if (previouslySelected != null) {
                for (int i = 0; i < model.getSize(); i++) {
                    if (model.getElementAt(i).id().equals(previouslySelected.id())) {
                        addressBox.setSelectedIndex(i);
                        break;
                    }
                }
            }
            if (addressBox.getSelectedItem() == null && defaultItem != null) {
                addressBox.setSelectedItem(defaultItem);
            }
        } catch (IllegalArgumentException | IllegalStateException exception) {
            GuiDialogs.error(this, GuiTexts.translate(exception.getMessage()));
        }
        itemsPanel.revalidate();
        itemsPanel.repaint();
    }

    private JPanel buildLine(OrderItem item) {
        JPanel card = GuiTheme.card();
        card.setLayout(new BorderLayout(12, 8));
        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        JLabel name = GuiTheme.heading(item.productName());
        name.setAlignmentX(Component.RIGHT_ALIGNMENT);
        JLabel price = GuiTheme.muted(item.unitPrice() + " × " + item.quantity()
                + " = " + item.total());
        GuiTheme.markLtr(price);
        price.setAlignmentX(Component.RIGHT_ALIGNMENT);
        info.add(name);
        info.add(Box.createVerticalStrut(4));
        info.add(price);
        card.add(info, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        JSpinner qty = new JSpinner(new SpinnerNumberModel(item.quantity(), 1, 9999, 1));
        qty.setPreferredSize(new Dimension(72, 32));
        JButton update = GuiTheme.ghostButton("به‌روزرسانی");
        JButton remove = GuiTheme.dangerButton("حذف");
        update.addActionListener(event -> changeQuantity(item.productId(), (Integer) qty.getValue()));
        remove.addActionListener(event -> removeItem(item.productId()));
        actions.add(remove);
        actions.add(update);
        actions.add(qty);
        card.add(actions, BorderLayout.WEST);
        return card;
    }

    private void changeQuantity(String productId, int quantity) {
        context.runService(() -> {
            context.carts().changeQuantity(productId, quantity);
            context.notifyChanged();
            refresh();
        }, message -> GuiDialogs.error(this, message));
    }

    private void removeItem(String productId) {
        context.runService(() -> {
            context.carts().removeProduct(productId);
            context.notifyChanged();
            refresh();
        }, message -> GuiDialogs.error(this, message));
    }

    private void clearCart() {
        if (!GuiDialogs.confirm(this, "همه اقلام سبد حذف شوند؟")) {
            return;
        }
        context.runService(() -> {
            context.carts().clear();
            context.notifyChanged();
            refresh();
        }, message -> GuiDialogs.error(this, message));
    }

    private void placeOrder() {
        AddressItem selected = (AddressItem) addressBox.getSelectedItem();
        if (selected == null) {
            GuiDialogs.error(this, "ابتدا یک آدرس ذخیره کنید و آن را انتخاب نمایید.");
            frame.showPage(MainFrame.ADDRESSES);
            return;
        }
        context.runService(() -> {
            Order order = context.orders().placeOrder(selected.id());
            context.notifyChanged();
            refresh();
            GuiDialogs.info(this, "سفارش ثبت شد. می‌توانید از بخش سفارش‌ها پرداخت کنید.");
            OrderDetailDialog.show(frame, context, order.getId(), () -> {
                context.notifyChanged();
                frame.refreshCurrent();
            });
            frame.showPage(MainFrame.ORDERS);
        }, message -> GuiDialogs.error(this, message));
    }

    private record AddressItem(String id, Address address) {
        @Override
        public String toString() {
            String title = address.title().isBlank() ? "آدرس" : address.title();
            return title + " — " + address.city() + "، " + address.street()
                    + " (" + address.receiver() + ")";
        }
    }
}
