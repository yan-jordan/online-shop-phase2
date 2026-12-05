package shop.gui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Optional;
import java.util.function.Consumer;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import shop.model.User;

public final class GuiDialogs {
    private GuiDialogs() {
    }

    public static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "پیام", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void error(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "خطا", JOptionPane.ERROR_MESSAGE);
    }

    public static boolean confirm(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "تأیید",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    public static boolean ensureLogin(Component parent, ShopContext context) {
        if (context.isLoggedIn()) {
            return true;
        }
        info(parent, "برای ادامه باید وارد حساب کاربری شوید.");
        return showLogin(parent, context);
    }

    public static boolean showLogin(Component parent, ShopContext context) {
        Frame owner = frameOf(parent);
        JDialog dialog = new JDialog(owner, "ورود به حساب", true);
        dialog.setComponentOrientation(java.awt.ComponentOrientation.RIGHT_TO_LEFT);
        JPanel root = new JPanel(new BorderLayout(12, 12));
        GuiTheme.applyRoot(root);
        root.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.LINE_END;
        gbc.insets = new Insets(6, 6, 6, 6);
        form.add(GuiTheme.label("ایمیل یا تلفن"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        JTextField loginField = GuiTheme.ltrField(24);
        form.add(loginField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        form.add(GuiTheme.label("رمز عبور"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        JPasswordField passwordField = new JPasswordField(24);
        passwordField.setFont(GuiTheme.BODY);
        passwordField.setBorder(GuiTheme.field(1).getBorder());
        passwordField.setComponentOrientation(java.awt.ComponentOrientation.LEFT_TO_RIGHT);
        form.add(passwordField, gbc);

        JLabel status = GuiTheme.muted(" ");
        status.setForeground(GuiTheme.danger());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        JButton loginButton = GuiTheme.primaryButton("ورود");
        JButton registerButton = GuiTheme.secondaryButton("ثبت‌نام");
        JButton cancelButton = GuiTheme.secondaryButton("انصراف");
        actions.add(loginButton);
        actions.add(registerButton);
        actions.add(cancelButton);

        root.add(GuiTheme.heading("خوش آمدید"), BorderLayout.NORTH);
        JPanel center = new JPanel(new BorderLayout(8, 8));
        center.setOpaque(false);
        center.add(form, BorderLayout.CENTER);
        center.add(status, BorderLayout.SOUTH);
        root.add(center, BorderLayout.CENTER);
        root.add(actions, BorderLayout.SOUTH);

        final boolean[] success = {false};

        Runnable setBusy = () -> {
            loginButton.setEnabled(false);
            registerButton.setEnabled(false);
            status.setForeground(GuiTheme.muted());
            status.setText("در حال بررسی...");
        };

        loginButton.addActionListener(event -> {
            String login = loginField.getText().trim();
            String password = new String(passwordField.getPassword());
            setBusy.run();
            new SwingWorker<Void, Void>() {
                private String error;

                @Override
                protected Void doInBackground() {
                    try {
                        context.users().login(login, password);
                    } catch (IllegalArgumentException | IllegalStateException exception) {
                        error = GuiTexts.translate(exception.getMessage());
                    }
                    return null;
                }

                @Override
                protected void done() {
                    if (error != null) {
                        loginButton.setEnabled(true);
                        registerButton.setEnabled(true);
                        status.setForeground(GuiTheme.danger());
                        status.setText(error);
                        return;
                    }
                    success[0] = true;
                    context.notifyChanged();
                    dialog.dispose();
                }
            }.execute();
        });

        registerButton.addActionListener(event -> {
            dialog.dispose();
            if (showRegister(parent, context)) {
                success[0] = true;
            }
        });
        cancelButton.addActionListener(event -> dialog.dispose());

        dialog.setContentPane(root);
        dialog.pack();
        dialog.setMinimumSize(dialog.getSize());
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
        return success[0];
    }

    public static boolean showRegister(Component parent, ShopContext context) {
        Frame owner = frameOf(parent);
        JDialog dialog = new JDialog(owner, "ثبت‌نام", true);
        dialog.setComponentOrientation(java.awt.ComponentOrientation.RIGHT_TO_LEFT);
        JPanel root = new JPanel(new BorderLayout(12, 12));
        GuiTheme.applyRoot(root);
        root.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.LINE_END;

        JTextField loginField = GuiTheme.ltrField(24);
        JTextField nameField = GuiTheme.field(24);
        JPasswordField passwordField = new JPasswordField(24);
        passwordField.setFont(GuiTheme.BODY);
        passwordField.setBorder(GuiTheme.field(1).getBorder());
        passwordField.setComponentOrientation(java.awt.ComponentOrientation.LEFT_TO_RIGHT);

        addFormRow(form, gbc, 0, "ایمیل یا تلفن", loginField);
        addFormRow(form, gbc, 1, "نام کامل", nameField);
        addFormRow(form, gbc, 2, "رمز عبور", passwordField);

        JLabel status = GuiTheme.muted(" ");
        status.setForeground(GuiTheme.danger());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        JButton saveButton = GuiTheme.primaryButton("ایجاد حساب");
        JButton cancelButton = GuiTheme.secondaryButton("انصراف");
        actions.add(saveButton);
        actions.add(cancelButton);

        root.add(GuiTheme.heading("ساخت حساب مشتری"), BorderLayout.NORTH);
        JPanel center = new JPanel(new BorderLayout(8, 8));
        center.setOpaque(false);
        center.add(form, BorderLayout.CENTER);
        center.add(status, BorderLayout.SOUTH);
        root.add(center, BorderLayout.CENTER);
        root.add(actions, BorderLayout.SOUTH);

        final boolean[] success = {false};

        saveButton.addActionListener(event -> {
            String login = loginField.getText().trim();
            String name = nameField.getText().trim();
            String password = new String(passwordField.getPassword());
            saveButton.setEnabled(false);
            status.setForeground(GuiTheme.muted());
            status.setText("در حال ثبت‌نام...");
            new SwingWorker<User, Void>() {
                private String error;

                @Override
                protected User doInBackground() {
                    try {
                        User user = context.users().register(login, name, password);
                        context.users().login(login, password);
                        return user;
                    } catch (IllegalArgumentException | IllegalStateException exception) {
                        error = GuiTexts.translate(exception.getMessage());
                        return null;
                    }
                }

                @Override
                protected void done() {
                    if (error != null) {
                        saveButton.setEnabled(true);
                        status.setForeground(GuiTheme.danger());
                        status.setText(error);
                        return;
                    }
                    success[0] = true;
                    context.notifyChanged();
                    dialog.dispose();
                    info(parent, "حساب شما با موفقیت ساخته شد.");
                }
            }.execute();
        });
        cancelButton.addActionListener(event -> dialog.dispose());

        dialog.setContentPane(root);
        dialog.pack();
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
        return success[0];
    }

    public static void runBusy(Component parent, String waitingText, Runnable background,
            Runnable onSuccess, Consumer<String> onError) {
        Frame owner = frameOf(parent);
        JDialog wait = new JDialog(owner, true);
        wait.setUndecorated(true);
        JPanel panel = GuiTheme.card();
        panel.add(GuiTheme.label(waitingText));
        wait.setContentPane(panel);
        wait.pack();
        wait.setLocationRelativeTo(owner);

        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            private String error;

            @Override
            protected Void doInBackground() {
                try {
                    background.run();
                } catch (IllegalArgumentException | IllegalStateException | ArithmeticException exception) {
                    error = GuiTexts.translate(exception.getMessage());
                }
                return null;
            }

            @Override
            protected void done() {
                wait.dispose();
                if (error != null) {
                    onError.accept(error);
                } else {
                    onSuccess.run();
                }
            }
        };
        worker.execute();
        wait.setVisible(true);
    }

    private static void addFormRow(JPanel form, GridBagConstraints gbc, int row,
            String label, Component field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        form.add(GuiTheme.label(label), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        form.add(field, gbc);
    }

    private static Frame frameOf(Component parent) {
        return Optional.ofNullable(JOptionPane.getFrameForComponent(parent)).orElse(null);
    }
}
