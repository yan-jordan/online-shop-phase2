package shop.gui.panel;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Map;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import shop.gui.GuiDialogs;
import shop.gui.GuiTexts;
import shop.gui.GuiTheme;
import shop.gui.MainFrame;
import shop.gui.ShopContext;
import shop.model.Address;
import shop.model.User;

public final class AddressesPanel extends JPanel {
    private final ShopContext context;
    private final JPanel list = new JPanel();
    private final JTextField receiver = GuiTheme.field(16);
    private final JTextField phone = GuiTheme.ltrField(14);
    private final JTextField country = GuiTheme.field(12);
    private final JTextField city = GuiTheme.field(12);
    private final JTextField street = GuiTheme.field(18);
    private final JTextField postal = GuiTheme.ltrField(10);
    private final JTextField title = GuiTheme.field(12);
    private String editingId;

    public AddressesPanel(ShopContext context, MainFrame frame) {
        this.context = context;
        setOpaque(false);
        setLayout(new BorderLayout(GuiTheme.SPACE_LG, GuiTheme.SPACE_LG));
        setBorder(new javax.swing.border.EmptyBorder(
                GuiTheme.SPACE_LG, GuiTheme.SPACE_XL, GuiTheme.SPACE_XL, GuiTheme.SPACE_XL));

        list.setOpaque(false);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));

        add(buildForm(), BorderLayout.NORTH);
        add(GuiTheme.scroll(list), BorderLayout.CENTER);
    }

    public void applyTheme() {
        setOpaque(false);
        GuiTheme.styleField(receiver);
        GuiTheme.styleField(phone);
        GuiTheme.styleField(country);
        GuiTheme.styleField(city);
        GuiTheme.styleField(street);
        GuiTheme.styleField(postal);
        GuiTheme.styleField(title);
        GuiTheme.applyTree(this);
        refresh();
    }

    public void refresh() {
        list.removeAll();
        editingId = null;
        if (!context.isLoggedIn()) {
            list.add(GuiTheme.muted("برای مدیریت آدرس وارد شوید."));
            list.revalidate();
            list.repaint();
            return;
        }
        User user = context.users().currentUser();
        Map<String, Address> addresses = user.getAddresses();
        if (addresses.isEmpty()) {
            list.add(GuiTheme.muted("آدرسی ذخیره نشده است."));
        } else {
            for (Map.Entry<String, Address> entry : addresses.entrySet()) {
                list.add(buildCard(entry.getKey(), entry.getValue(),
                        entry.getKey().equals(user.getDefaultAddressId())));
                list.add(Box.createVerticalStrut(10));
            }
        }
        list.revalidate();
        list.repaint();
    }

    private JPanel buildForm() {
        JPanel card = GuiTheme.card();
        card.setLayout(new BorderLayout(8, 12));
        card.add(GuiTheme.heading("افزودن یا ویرایش آدرس"), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        addRow(form, gbc, 0, "عنوان", title, "گیرنده", receiver);
        addRow(form, gbc, 1, "تلفن", phone, "کشور", country);
        addRow(form, gbc, 2, "شهر", city, "کد پستی", postal);
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 0;
        form.add(GuiTheme.label("خیابان"), gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 3;
        gbc.weightx = 1;
        form.add(street, gbc);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        JButton save = GuiTheme.primaryButton("ذخیره آدرس");
        JButton reset = GuiTheme.secondaryButton("پاک کردن فرم");
        save.addActionListener(event -> saveAddress());
        reset.addActionListener(event -> clearForm());
        actions.add(save);
        actions.add(reset);

        card.add(form, BorderLayout.CENTER);
        card.add(actions, BorderLayout.SOUTH);
        return card;
    }

    private void addRow(JPanel form, GridBagConstraints gbc, int row,
            String label1, JTextField field1, String label2, JTextField field2) {
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.weightx = 0;
        form.add(GuiTheme.label(label1), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        form.add(field1, gbc);
        gbc.gridx = 2;
        gbc.weightx = 0;
        form.add(GuiTheme.label(label2), gbc);
        gbc.gridx = 3;
        gbc.weightx = 1;
        form.add(field2, gbc);
    }

    private JPanel buildCard(String id, Address address, boolean isDefault) {
        JPanel card = GuiTheme.card();
        card.setLayout(new BorderLayout(8, 8));
        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        String heading = address.title().isBlank() ? "آدرس" : address.title();
        if (isDefault) {
            heading += " (پیش‌فرض)";
        }
        JLabel titleLabel = GuiTheme.heading(heading);
        titleLabel.setAlignmentX(RIGHT_ALIGNMENT);
        JLabel details = GuiTheme.label(address.receiver() + " — " + address.phone());
        GuiTheme.markLtr(details);
        details.setAlignmentX(RIGHT_ALIGNMENT);
        JLabel line = GuiTheme.muted(address.city() + "، " + address.street()
                + (address.postalCode().isBlank() ? "" : " | " + address.postalCode()));
        line.setAlignmentX(RIGHT_ALIGNMENT);
        info.add(titleLabel);
        info.add(Box.createVerticalStrut(4));
        info.add(details);
        info.add(Box.createVerticalStrut(2));
        info.add(line);
        card.add(info, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        JButton edit = GuiTheme.secondaryButton("ویرایش");
        JButton def = GuiTheme.secondaryButton("پیش‌فرض");
        JButton remove = GuiTheme.dangerButton("حذف");
        edit.addActionListener(event -> loadForEdit(id, address));
        def.addActionListener(event -> context.runService(() -> {
            context.users().setDefaultAddress(id);
            context.notifyChanged();
            refresh();
        }, message -> GuiDialogs.error(this, message)));
        remove.addActionListener(event -> {
            if (!GuiDialogs.confirm(this, "این آدرس حذف شود؟")) {
                return;
            }
            context.runService(() -> {
                context.users().removeAddress(id);
                context.notifyChanged();
                refresh();
            }, message -> GuiDialogs.error(this, message));
        });
        actions.add(remove);
        actions.add(def);
        actions.add(edit);
        card.add(actions, BorderLayout.WEST);
        return card;
    }

    private void loadForEdit(String id, Address address) {
        editingId = id;
        title.setText(address.title());
        receiver.setText(address.receiver());
        phone.setText(address.phone());
        country.setText(address.country());
        city.setText(address.city());
        street.setText(address.street());
        postal.setText(address.postalCode());
    }

    private void clearForm() {
        editingId = null;
        title.setText("");
        receiver.setText("");
        phone.setText("");
        country.setText("");
        city.setText("");
        street.setText("");
        postal.setText("");
    }

    private void saveAddress() {
        context.runService(() -> {
            Address address = new Address(
                    receiver.getText(),
                    phone.getText(),
                    country.getText(),
                    city.getText(),
                    street.getText(),
                    postal.getText(),
                    title.getText());
            if (editingId == null) {
                context.users().addAddress(address);
            } else {
                context.users().editAddress(editingId, address);
            }
            clearForm();
            context.notifyChanged();
            refresh();
            GuiDialogs.info(this, "آدرس ذخیره شد.");
        }, message -> GuiDialogs.error(this, message));
    }
}
