package shop.gui.panel;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import shop.gui.GuiDialogs;
import shop.gui.GuiTexts;
import shop.gui.GuiTheme;
import shop.gui.MainFrame;
import shop.gui.ShopContext;
import shop.model.Role;
import shop.model.User;

public final class ProfilePanel extends JPanel {
    private final ShopContext context;
    private final MainFrame frame;
    private final JLabel nameValue = GuiTheme.heading(" ");
    private final JLabel loginValue = GuiTheme.label(" ");
    private final JLabel roleValue = GuiTheme.label(" ");
    private final JTextField nameField = GuiTheme.field(20);
    private final JTextField recoveryLogin = GuiTheme.ltrField(20);
    private final JTextField recoveryToken = GuiTheme.ltrField(24);
    private final JPasswordField newPassword = new JPasswordField(20);

    public ProfilePanel(ShopContext context, MainFrame frame) {
        this.context = context;
        this.frame = frame;
        setOpaque(false);
        setLayout(new BorderLayout(GuiTheme.SPACE_LG, GuiTheme.SPACE_LG));
        setBorder(new javax.swing.border.EmptyBorder(
                GuiTheme.SPACE_LG, GuiTheme.SPACE_XL, GuiTheme.SPACE_XL, GuiTheme.SPACE_XL));
        GuiTheme.markLtr(loginValue);
        GuiTheme.styleField(newPassword);
        newPassword.setComponentOrientation(java.awt.ComponentOrientation.LEFT_TO_RIGHT);

        JPanel stack = new JPanel();
        stack.setOpaque(false);
        stack.setLayout(new javax.swing.BoxLayout(stack, javax.swing.BoxLayout.Y_AXIS));
        stack.add(buildProfileCard());
        stack.add(javax.swing.Box.createVerticalStrut(12));
        stack.add(buildEditCard());
        stack.add(javax.swing.Box.createVerticalStrut(12));
        stack.add(buildRecoveryCard());
        add(GuiTheme.scroll(stack), BorderLayout.CENTER);
    }

    public void applyTheme() {
        setOpaque(false);
        GuiTheme.styleField(nameField);
        GuiTheme.styleField(recoveryLogin);
        GuiTheme.styleField(recoveryToken);
        GuiTheme.styleField(newPassword);
        GuiTheme.applyTree(this);
        refresh();
    }

    public void refresh() {
        if (!context.isLoggedIn()) {
            nameValue.setText("وارد نشده");
            loginValue.setText("-");
            roleValue.setText("-");
            return;
        }
        User user = context.users().currentUser();
        nameValue.setText(user.getFullName());
        loginValue.setText(user.getLogin());
        roleValue.setText(user.getRole() == Role.ADMIN ? "مدیر" : "مشتری");
        nameField.setText(user.getFullName());
    }

    private JPanel buildProfileCard() {
        JPanel card = GuiTheme.card();
        card.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.anchor = GridBagConstraints.LINE_END;
        gbc.gridx = 0;
        gbc.gridy = 0;
        card.add(GuiTheme.heading("پروفایل"), gbc);
        gbc.gridy = 1;
        card.add(GuiTheme.label("نام"), gbc);
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.LINE_START;
        card.add(nameValue, gbc);
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.LINE_END;
        card.add(GuiTheme.label("ایمیل/تلفن"), gbc);
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.LINE_START;
        card.add(loginValue, gbc);
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.anchor = GridBagConstraints.LINE_END;
        card.add(GuiTheme.label("نقش"), gbc);
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.LINE_START;
        card.add(roleValue, gbc);
        return card;
    }

    private JPanel buildEditCard() {
        JPanel card = GuiTheme.card();
        card.setLayout(new BorderLayout(8, 8));
        card.add(GuiTheme.heading("ویرایش نام"), BorderLayout.NORTH);
        JPanel form = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        form.setOpaque(false);
        JButton save = GuiTheme.primaryButton("ذخیره");
        save.addActionListener(event -> context.runService(() -> {
            context.users().editProfile(nameField.getText());
            context.notifyChanged();
            refresh();
            GuiDialogs.info(this, "پروفایل به‌روزرسانی شد.");
        }, message -> GuiDialogs.error(this, message)));
        form.add(save);
        form.add(nameField);
        card.add(form, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildRecoveryCard() {
        JPanel card = GuiTheme.card();
        card.setLayout(new BorderLayout(8, 12));
        card.add(GuiTheme.heading("بازیابی رمز عبور (دمو)"), BorderLayout.NORTH);
        card.add(GuiTheme.muted("در حالت دمو، پس از درخواست، توکن بازیابی نمایش داده می‌شود."), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;
        form.add(GuiTheme.label("ایمیل/تلفن ثبت‌شده"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        form.add(recoveryLogin, gbc);
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        form.add(GuiTheme.label("توکن بازیابی"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        form.add(recoveryToken, gbc);
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;
        form.add(GuiTheme.label("رمز جدید"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        form.add(newPassword, gbc);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        JButton request = GuiTheme.secondaryButton("درخواست بازیابی");
        JButton reset = GuiTheme.primaryButton("تنظیم رمز جدید");
        request.addActionListener(event -> requestRecovery());
        reset.addActionListener(event -> resetPassword());
        actions.add(reset);
        actions.add(request);

        JPanel south = new JPanel(new BorderLayout(8, 8));
        south.setOpaque(false);
        south.add(form, BorderLayout.CENTER);
        south.add(actions, BorderLayout.SOUTH);
        card.add(south, BorderLayout.SOUTH);
        return card;
    }

    private void requestRecovery() {
        context.runService(() -> {
            String token = context.users().requestRecovery(recoveryLogin.getText().trim());
            recoveryToken.setText(token);
            GuiDialogs.info(this, "توکن دمو ساخته شد و در فیلد توکن قرار گرفت.");
        }, message -> GuiDialogs.error(this, message));
    }

    private void resetPassword() {
        String token = recoveryToken.getText().trim();
        String password = new String(newPassword.getPassword());
        new SwingWorker<Void, Void>() {
            private String error;

            @Override
            protected Void doInBackground() {
                try {
                    context.users().resetPassword(token, password);
                } catch (IllegalArgumentException | IllegalStateException exception) {
                    error = GuiTexts.translate(exception.getMessage());
                }
                return null;
            }

            @Override
            protected void done() {
                if (error != null) {
                    GuiDialogs.error(ProfilePanel.this, error);
                    return;
                }
                context.notifyChanged();
                GuiDialogs.info(ProfilePanel.this, "رمز عبور تغییر کرد. در صورت ورود قبلی، دوباره وارد شوید.");
                frame.showPage(MainFrame.CATALOG);
            }
        }.execute();
    }
}
