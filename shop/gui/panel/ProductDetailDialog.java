package shop.gui.panel;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;
import shop.gui.GuiDialogs;
import shop.gui.GuiTexts;
import shop.gui.GuiTheme;
import shop.gui.ImagePlaceholder;
import shop.gui.ShopContext;
import shop.model.Product;

public final class ProductDetailDialog extends JDialog {
    private final ShopContext context;
    private final String productId;
    private final Runnable onChanged;
    private final JPanel reviewsPanel = new JPanel();
    private final JLabel ratingLabel = GuiTheme.label(" ");
    private final JTextArea reviewText = GuiTheme.area(4, 40);
    private final JComboBox<Integer> scoreBox = new JComboBox<>(new Integer[] {5, 4, 3, 2, 1});

    private ProductDetailDialog(Frame owner, ShopContext context, String productId, Runnable onChanged) {
        super(owner, "جزئیات محصول", true);
        this.context = context;
        this.productId = productId;
        this.onChanged = onChanged;
        setComponentOrientation(java.awt.ComponentOrientation.RIGHT_TO_LEFT);
        setMinimumSize(new Dimension(720, 560));

        JPanel root = new JPanel(new BorderLayout(12, 12));
        GuiTheme.applyRoot(root);
        root.setBorder(new EmptyBorder(16, 16, 16, 16));

        try {
            Product product = context.products().view(productId);
            root.add(buildHeader(product), BorderLayout.NORTH);
            root.add(buildBody(product), BorderLayout.CENTER);
            root.add(buildActions(product), BorderLayout.SOUTH);
            reloadReviews();
        } catch (IllegalArgumentException | IllegalStateException exception) {
            root.add(GuiTheme.label(GuiTexts.translate(exception.getMessage())), BorderLayout.CENTER);
        }

        setContentPane(root);
        getContentPane().setBackground(GuiTheme.canvas());
        GuiTheme.applyTree(root);
        pack();
        setLocationRelativeTo(owner);
    }

    public static void show(Frame owner, ShopContext context, String productId, Runnable onChanged) {
        ProductDetailDialog dialog = new ProductDetailDialog(owner, context, productId, onChanged);
        dialog.setVisible(true);
    }

    private JPanel buildHeader(Product product) {
        JPanel header = GuiTheme.card();
        header.setLayout(new BorderLayout(16, 12));
        header.add(new ImagePlaceholder(product.getDetails().images(), "بدون تصویر", 280, 320,
                ImagePlaceholder.Fit.COVER), BorderLayout.WEST);

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        JLabel name = GuiTheme.title(product.getDetails().name());
        name.setAlignmentX(RIGHT_ALIGNMENT);
        JLabel price = GuiTheme.heading(product.getDetails().price().toString() + " واحد");
        GuiTheme.markLtr(price);
        price.setAlignmentX(RIGHT_ALIGNMENT);
        JLabel stock = GuiTheme.label(GuiTexts.stockStatus(product.getStock()));
        stock.setForeground(product.getStock() > 0 ? GuiTheme.success() : GuiTheme.danger());
        stock.setAlignmentX(RIGHT_ALIGNMENT);
        JLabel meta = GuiTheme.muted(
                "دسته: " + product.getDetails().category().name()
                        + (product.getDetails().brand().isBlank() ? ""
                        : "  |  برند: " + product.getDetails().brand()));
        meta.setAlignmentX(RIGHT_ALIGNMENT);
        ratingLabel.setAlignmentX(RIGHT_ALIGNMENT);
        info.add(name);
        info.add(Box.createVerticalStrut(8));
        info.add(price);
        info.add(Box.createVerticalStrut(6));
        info.add(stock);
        info.add(Box.createVerticalStrut(6));
        info.add(meta);
        info.add(Box.createVerticalStrut(6));
        info.add(ratingLabel);
        header.add(info, BorderLayout.CENTER);
        return header;
    }

    private JPanel buildBody(Product product) {
        JPanel body = new JPanel(new BorderLayout(12, 12));
        body.setOpaque(false);

        JTextArea description = GuiTheme.area(5, 40);
        description.setText(product.getDetails().description().isBlank()
                ? "توضیحی ثبت نشده است."
                : product.getDetails().description());
        description.setEditable(false);
        JPanel descCard = GuiTheme.card();
        descCard.setLayout(new BorderLayout(8, 8));
        descCard.add(GuiTheme.heading("توضیحات"), BorderLayout.NORTH);
        descCard.add(new JScrollPane(description), BorderLayout.CENTER);

        reviewsPanel.setOpaque(false);
        reviewsPanel.setLayout(new BoxLayout(reviewsPanel, BoxLayout.Y_AXIS));
        JPanel reviewCard = GuiTheme.card();
        reviewCard.setLayout(new BorderLayout(8, 8));
        reviewCard.add(GuiTheme.heading("نظرها و امتیاز"), BorderLayout.NORTH);
        reviewCard.add(GuiTheme.scroll(reviewsPanel), BorderLayout.CENTER);
        reviewCard.add(buildReviewForm(), BorderLayout.SOUTH);

        body.add(descCard, BorderLayout.NORTH);
        body.add(reviewCard, BorderLayout.CENTER);
        return body;
    }

    private JPanel buildReviewForm() {
        JPanel form = new JPanel(new BorderLayout(8, 8));
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(8, 0, 0, 0));
        form.add(GuiTheme.muted("فقط خریداران می‌توانند نظر یا امتیاز ثبت کنند."), BorderLayout.NORTH);
        form.add(new JScrollPane(reviewText), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        scoreBox.setFont(GuiTheme.BODY);
        JButton reviewButton = GuiTheme.secondaryButton("ثبت نظر");
        JButton rateButton = GuiTheme.primaryButton("ثبت امتیاز");
        reviewButton.addActionListener(event -> submitReview());
        rateButton.addActionListener(event -> submitRating());
        actions.add(rateButton);
        actions.add(scoreBox);
        actions.add(reviewButton);
        form.add(actions, BorderLayout.SOUTH);
        return form;
    }

    private JPanel buildActions(Product product) {
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        JSpinner qty = new JSpinner(new SpinnerNumberModel(1, 1, Math.max(1, product.getStock()), 1));
        JButton add = GuiTheme.primaryButton("افزودن به سبد");
        JButton close = GuiTheme.secondaryButton("بستن");
        add.addActionListener(event -> {
            if (!GuiDialogs.ensureLogin(this, context)) {
                return;
            }
            context.runService(() -> {
                context.carts().addProduct(productId, (Integer) qty.getValue());
                onChanged.run();
                GuiDialogs.info(this, "محصول به سبد خرید اضافه شد.");
            }, message -> GuiDialogs.error(this, message));
        });
        close.addActionListener(event -> dispose());
        actions.add(add);
        actions.add(qty);
        actions.add(close);
        return actions;
    }

    private void submitReview() {
        if (!GuiDialogs.ensureLogin(this, context)) {
            return;
        }
        context.runService(() -> {
            context.reviews().addReview(productId, reviewText.getText());
            reviewText.setText("");
            reloadReviews();
            GuiDialogs.info(this, "نظر شما ثبت شد.");
        }, message -> GuiDialogs.error(this, message));
    }

    private void submitRating() {
        if (!GuiDialogs.ensureLogin(this, context)) {
            return;
        }
        Integer score = (Integer) scoreBox.getSelectedItem();
        context.runService(() -> {
            context.reviews().rate(productId, score == null ? 5 : score);
            reloadReviews();
            GuiDialogs.info(this, "امتیاز شما ثبت شد.");
        }, message -> GuiDialogs.error(this, message));
    }

    private void reloadReviews() {
        reviewsPanel.removeAll();
        double average = context.reviews().averageRating(productId);
        ratingLabel.setText(average <= 0 ? "هنوز امتیازی ثبت نشده است."
                : String.format("میانگین امتیاز: %.1f از ۵", average));
        List<String> reviews = context.reviews().publicReviews(productId);
        if (reviews.isEmpty()) {
            reviewsPanel.add(GuiTheme.muted("نظری ثبت نشده است."));
        } else {
            for (String text : reviews) {
                JPanel item = GuiTheme.card();
                item.setLayout(new BorderLayout());
                JTextArea area = GuiTheme.area(2, 30);
                area.setText(text);
                area.setEditable(false);
                item.add(area, BorderLayout.CENTER);
                reviewsPanel.add(item);
                reviewsPanel.add(Box.createVerticalStrut(8));
            }
        }
        reviewsPanel.revalidate();
        reviewsPanel.repaint();
    }
}
