package shop.gui.panel;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import shop.gui.GuiDialogs;
import shop.gui.GuiTexts;
import shop.gui.GuiTheme;
import shop.gui.ImagePlaceholder;
import shop.gui.MainFrame;
import shop.gui.ShopContext;
import shop.model.Category;
import shop.model.Money;
import shop.model.Product;
import shop.model.ProductFilter;
import shop.model.SortOrder;

public final class CatalogPanel extends JPanel {
    private final ShopContext context;
    private final MainFrame frame;
    private final JTextField searchField = GuiTheme.field(22);
    private final JComboBox<CategoryItem> categoryBox = new JComboBox<>();
    private final JTextField minPriceField = GuiTheme.ltrField(8);
    private final JTextField maxPriceField = GuiTheme.ltrField(8);
    private final JTextField brandField = GuiTheme.field(10);
    private final JComboBox<String> ratingBox = new JComboBox<>(new String[] {
            "همه", "۱+", "۲+", "۳+", "۴+", "۵"
    });
    private final JCheckBox availableOnly = new JCheckBox("فقط موجود");
    private final JComboBox<SortItem> sortBox = new JComboBox<>();
    private final JPanel heroHost = new JPanel(new BorderLayout());
    private final JPanel grid = new JPanel(new GridLayout(0, 3, GuiTheme.SPACE_LG, GuiTheme.SPACE_LG));
    private final JLabel emptyLabel = GuiTheme.muted("محصولی پیدا نشد.");
    private final JPanel filtersPanel = new JPanel(new GridBagLayout());
    private final JButton filtersButton = GuiTheme.ghostButton("فیلترها");
    private final JPanel canvas = new JPanel();
    private final JScrollPane scroll;
    private boolean filtersOpen;

    public CatalogPanel(ShopContext context, MainFrame frame) {
        this.context = context;
        this.frame = frame;
        setOpaque(false);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(GuiTheme.SPACE_LG, GuiTheme.SPACE_XL, GuiTheme.SPACE_XL, GuiTheme.SPACE_XL));

        for (SortOrder sort : SortOrder.values()) {
            sortBox.addItem(new SortItem(sort, GuiTexts.sortLabel(sort)));
        }
        sortBox.setSelectedIndex(2);
        GuiTheme.styleCombo(categoryBox);
        GuiTheme.styleCombo(ratingBox);
        GuiTheme.styleCombo(sortBox);
        availableOnly.setOpaque(false);
        availableOnly.setFont(GuiTheme.BODY);
        availableOnly.setForeground(GuiTheme.text());

        heroHost.setOpaque(false);
        grid.setOpaque(false);
        canvas.setOpaque(false);
        canvas.setLayout(new BoxLayout(canvas, BoxLayout.Y_AXIS));
        emptyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        emptyLabel.setVisible(false);

        scroll = GuiTheme.scroll(canvas);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);

        add(buildToolbar(), BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);

        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent event) {
                updateGridColumns();
            }
        });
    }

    public void applyTheme() {
        setOpaque(false);
        availableOnly.setForeground(GuiTheme.text());
        GuiTheme.styleCombo(categoryBox);
        GuiTheme.styleCombo(ratingBox);
        GuiTheme.styleCombo(sortBox);
        GuiTheme.styleField(searchField);
        GuiTheme.styleField(minPriceField);
        GuiTheme.styleField(maxPriceField);
        GuiTheme.styleField(brandField);
        emptyLabel.setForeground(GuiTheme.muted());
        scroll.getViewport().setBackground(GuiTheme.canvas());
        GuiTheme.applyTree(this);
        reloadProducts();
    }

    public void refresh() {
        CategoryItem selected = (CategoryItem) categoryBox.getSelectedItem();
        String selectedId = selected == null ? null : selected.id();
        Object sortSelected = sortBox.getSelectedItem();
        categoryBox.removeAllItems();
        categoryBox.addItem(new CategoryItem(null, "همه دسته‌ها"));
        for (Category category : context.products().listCategories()) {
            categoryBox.addItem(new CategoryItem(category.id(), category.name()));
        }
        if (selectedId != null) {
            for (int i = 0; i < categoryBox.getItemCount(); i++) {
                if (selectedId.equals(categoryBox.getItemAt(i).id())) {
                    categoryBox.setSelectedIndex(i);
                    break;
                }
            }
        }
        if (sortSelected != null) {
            sortBox.setSelectedItem(sortSelected);
        }
        reloadProducts();
    }

    public void openProduct(String productId) {
        ProductDetailDialog.show(frame, context, productId, () -> {
            context.notifyChanged();
            refresh();
        });
    }

    private JPanel buildToolbar() {
        JPanel shell = new JPanel(new BorderLayout(0, GuiTheme.SPACE_SM));
        shell.setOpaque(false);
        shell.setBorder(new EmptyBorder(0, 0, GuiTheme.SPACE_MD, 0));

        JPanel row = new JPanel(new BorderLayout(GuiTheme.SPACE_SM, 0));
        row.setOpaque(false);
        searchField.setColumns(28);
        JPanel trailing = new JPanel(new FlowLayout(FlowLayout.LEFT, GuiTheme.SPACE_SM, 0));
        trailing.setOpaque(false);
        JButton searchButton = GuiTheme.quietButton("جستجو");
        searchButton.addActionListener(event -> reloadProducts());
        searchField.addActionListener(event -> reloadProducts());
        sortBox.addActionListener(event -> reloadProducts());
        filtersButton.addActionListener(event -> toggleFilters());
        trailing.add(filtersButton);
        trailing.add(sortBox);
        trailing.add(searchButton);

        row.add(searchField, BorderLayout.CENTER);
        row.add(trailing, BorderLayout.WEST);

        filtersPanel.setOpaque(false);
        filtersPanel.setVisible(false);
        filtersPanel.setBorder(new EmptyBorder(GuiTheme.SPACE_SM, 0, 0, 0));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridy = 0;
        gbc.gridx = 0;
        filtersPanel.add(GuiTheme.muted("دسته"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        filtersPanel.add(categoryBox, gbc);
        gbc.gridx = 2;
        gbc.weightx = 0;
        filtersPanel.add(GuiTheme.muted("برند"), gbc);
        gbc.gridx = 3;
        gbc.weightx = 1;
        filtersPanel.add(brandField, gbc);
        gbc.gridy = 1;
        gbc.gridx = 0;
        gbc.weightx = 0;
        filtersPanel.add(GuiTheme.muted("حداقل قیمت"), gbc);
        gbc.gridx = 1;
        filtersPanel.add(minPriceField, gbc);
        gbc.gridx = 2;
        filtersPanel.add(GuiTheme.muted("حداکثر قیمت"), gbc);
        gbc.gridx = 3;
        filtersPanel.add(maxPriceField, gbc);
        gbc.gridy = 2;
        gbc.gridx = 0;
        filtersPanel.add(GuiTheme.muted("امتیاز"), gbc);
        gbc.gridx = 1;
        filtersPanel.add(ratingBox, gbc);
        gbc.gridx = 2;
        gbc.gridwidth = 2;
        JPanel checks = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        checks.setOpaque(false);
        checks.add(availableOnly);
        JButton apply = GuiTheme.secondaryButton("اعمال");
        apply.addActionListener(event -> reloadProducts());
        checks.add(apply);
        filtersPanel.add(checks, gbc);

        shell.add(row, BorderLayout.NORTH);
        shell.add(filtersPanel, BorderLayout.CENTER);
        return shell;
    }

    private void toggleFilters() {
        filtersOpen = !filtersOpen;
        filtersPanel.setVisible(filtersOpen);
        filtersButton.setText(filtersOpen ? "بستن فیلترها" : "فیلترها");
        revalidate();
        repaint();
    }

    private void updateGridColumns() {
        int width = Math.max(400, getWidth() - 80);
        int cols = width >= 1100 ? 3 : width >= 760 ? 2 : 1;
        GridLayout layout = (GridLayout) grid.getLayout();
        if (layout.getColumns() != cols) {
            grid.setLayout(new GridLayout(0, cols, GuiTheme.SPACE_LG, GuiTheme.SPACE_LG));
            grid.revalidate();
        }
    }

    private void reloadProducts() {
        try {
            CategoryItem category = (CategoryItem) categoryBox.getSelectedItem();
            Money min = parseMoney(minPriceField.getText());
            Money max = parseMoney(maxPriceField.getText());
            Integer rating = parseRating();
            String brand = brandField.getText().trim();
            ProductFilter filter = new ProductFilter(
                    searchField.getText(),
                    category == null ? null : category.id(),
                    min,
                    max,
                    brand.isBlank() ? null : brand,
                    rating,
                    availableOnly.isSelected());
            SortItem sortItem = (SortItem) sortBox.getSelectedItem();
            SortOrder sort = sortItem == null ? SortOrder.NEWEST : sortItem.sort();
            List<Product> products = new ArrayList<>(context.catalog().browse(filter, sort));

            canvas.removeAll();
            heroHost.removeAll();
            grid.removeAll();
            updateGridColumns();

            if (products.isEmpty()) {
                emptyLabel.setVisible(true);
                canvas.add(emptyLabel);
            } else {
                emptyLabel.setVisible(false);
                Product featured = products.get(0);
                heroHost.add(buildHero(featured), BorderLayout.CENTER);
                heroHost.setAlignmentX(Component.LEFT_ALIGNMENT);
                heroHost.setMaximumSize(new Dimension(Integer.MAX_VALUE, 420));
                canvas.add(heroHost);
                canvas.add(Box.createVerticalStrut(GuiTheme.SPACE_XL));

                List<Product> rest = products.subList(1, products.size());
                if (!rest.isEmpty()) {
                    JLabel more = GuiTheme.heading("سایر کتاب‌ها");
                    more.setAlignmentX(Component.RIGHT_ALIGNMENT);
                    more.setBorder(new EmptyBorder(0, 0, GuiTheme.SPACE_MD, 0));
                    canvas.add(more);
                    for (Product product : rest) {
                        grid.add(buildCard(product));
                    }
                    grid.setAlignmentX(Component.LEFT_ALIGNMENT);
                    canvas.add(grid);
                }
            }
            canvas.revalidate();
            canvas.repaint();
        } catch (NumberFormatException exception) {
            GuiDialogs.error(this, "قیمت را به‌صورت عدد معتبر وارد کنید.");
        } catch (IllegalArgumentException | IllegalStateException exception) {
            GuiDialogs.error(this, GuiTexts.translate(exception.getMessage()));
        }
    }

    private JPanel buildHero(Product product) {
        JPanel hero = GuiTheme.card();
        hero.setLayout(new BorderLayout(GuiTheme.SPACE_XL, GuiTheme.SPACE_MD));
        hero.setBorder(new EmptyBorder(GuiTheme.SPACE_LG, GuiTheme.SPACE_LG, GuiTheme.SPACE_LG, GuiTheme.SPACE_LG));

        ImagePlaceholder photo = new ImagePlaceholder(
                product.getDetails().images(), "بدون تصویر", 460, 360, ImagePlaceholder.Fit.COVER);
        photo.setPreferredSize(new Dimension(460, 360));
        hero.add(photo, BorderLayout.WEST);

        JPanel copy = new JPanel();
        copy.setOpaque(false);
        copy.setLayout(new BoxLayout(copy, BoxLayout.Y_AXIS));
        JLabel eyebrow = GuiTheme.muted(product.getDetails().category().name());
        eyebrow.setAlignmentX(Component.RIGHT_ALIGNMENT);
        JLabel name = GuiTheme.display(product.getDetails().name());
        name.setAlignmentX(Component.RIGHT_ALIGNMENT);
        String description = product.getDetails().description().isBlank()
                ? "انتخابی از مجموعه کتاب‌های فروشگاه"
                : product.getDetails().description();
        JLabel desc = GuiTheme.muted(description);
        desc.setAlignmentX(Component.RIGHT_ALIGNMENT);
        JLabel price = GuiTheme.price(product.getDetails().price().toString() + " واحد");
        price.setAlignmentX(Component.RIGHT_ALIGNMENT);
        GuiTheme.StatusBadge stock = product.getStock() > 0
                ? GuiTheme.statusBadge(GuiTexts.stockStatus(product.getStock()),
                GuiTheme.success(), GuiTheme.successSoft())
                : GuiTheme.statusBadge(GuiTexts.stockStatus(product.getStock()),
                GuiTheme.danger(), GuiTheme.dangerSoft());
        stock.setAlignmentX(Component.RIGHT_ALIGNMENT);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, GuiTheme.SPACE_SM, 0));
        actions.setOpaque(false);
        actions.setAlignmentX(Component.RIGHT_ALIGNMENT);
        JButton details = GuiTheme.ghostButton("مشاهده جزئیات");
        JButton buy = GuiTheme.primaryButton("افزودن به سبد");
        details.addActionListener(event -> openProduct(product.getId()));
        buy.addActionListener(event -> addToCart(product.getId()));
        buy.setEnabled(product.getStock() > 0);
        actions.add(details);
        actions.add(buy);

        copy.add(eyebrow);
        copy.add(Box.createVerticalStrut(GuiTheme.SPACE_SM));
        copy.add(name);
        copy.add(Box.createVerticalStrut(GuiTheme.SPACE_MD));
        copy.add(desc);
        copy.add(Box.createVerticalStrut(GuiTheme.SPACE_LG));
        copy.add(price);
        copy.add(Box.createVerticalStrut(GuiTheme.SPACE_SM));
        copy.add(stock);
        copy.add(Box.createVerticalStrut(GuiTheme.SPACE_LG));
        copy.add(actions);
        copy.add(Box.createVerticalGlue());
        hero.add(copy, BorderLayout.CENTER);
        return hero;
    }

    private JPanel buildCard(Product product) {
        JPanel card = GuiTheme.card();
        card.setLayout(new BorderLayout(0, GuiTheme.SPACE_SM));
        card.setBorder(new EmptyBorder(GuiTheme.SPACE_SM, GuiTheme.SPACE_SM, GuiTheme.SPACE_MD, GuiTheme.SPACE_SM));
        card.add(new ImagePlaceholder(product.getDetails().images(), "بدون تصویر", 280, 300,
                ImagePlaceholder.Fit.COVER), BorderLayout.CENTER);

        JPanel meta = new JPanel();
        meta.setOpaque(false);
        meta.setLayout(new BoxLayout(meta, BoxLayout.Y_AXIS));
        meta.setBorder(new EmptyBorder(GuiTheme.SPACE_SM, GuiTheme.SPACE_SM, 0, GuiTheme.SPACE_SM));
        JLabel name = GuiTheme.heading(product.getDetails().name());
        name.setAlignmentX(Component.RIGHT_ALIGNMENT);
        JLabel price = GuiTheme.price(product.getDetails().price().toString() + " واحد");
        price.setFont(GuiTheme.HEADING);
        price.setAlignmentX(Component.RIGHT_ALIGNMENT);
        GuiTheme.StatusBadge stock = product.getStock() > 0
                ? GuiTheme.statusBadge(GuiTexts.stockStatus(product.getStock()),
                GuiTheme.success(), GuiTheme.successSoft())
                : GuiTheme.statusBadge(GuiTexts.stockStatus(product.getStock()),
                GuiTheme.danger(), GuiTheme.dangerSoft());
        stock.setAlignmentX(Component.RIGHT_ALIGNMENT);
        JButton add = GuiTheme.primaryButton("افزودن به سبد");
        add.setAlignmentX(Component.RIGHT_ALIGNMENT);
        add.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        add.addActionListener(event -> addToCart(product.getId()));
        add.setEnabled(product.getStock() > 0);
        JButton details = GuiTheme.quietButton("جزئیات");
        details.setAlignmentX(Component.RIGHT_ALIGNMENT);
        details.addActionListener(event -> openProduct(product.getId()));

        meta.add(name);
        meta.add(Box.createVerticalStrut(6));
        meta.add(price);
        meta.add(Box.createVerticalStrut(8));
        meta.add(stock);
        meta.add(Box.createVerticalStrut(10));
        meta.add(add);
        meta.add(Box.createVerticalStrut(4));
        meta.add(details);
        card.add(meta, BorderLayout.SOUTH);
        return card;
    }

    private void addToCart(String productId) {
        if (!GuiDialogs.ensureLogin(this, context)) {
            return;
        }
        context.runService(() -> {
            context.carts().addProduct(productId, 1);
            context.notifyChanged();
            GuiDialogs.info(this, "محصول به سبد خرید اضافه شد.");
        }, message -> GuiDialogs.error(this, message));
    }

    private Money parseMoney(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        return new Money(new BigDecimal(text.trim()));
    }

    private Integer parseRating() {
        return switch (ratingBox.getSelectedIndex()) {
            case 1 -> 1;
            case 2 -> 2;
            case 3 -> 3;
            case 4 -> 4;
            case 5 -> 5;
            default -> null;
        };
    }

    private record CategoryItem(String id, String label) {
        @Override
        public String toString() {
            return label;
        }
    }

    private record SortItem(SortOrder sort, String label) {
        @Override
        public String toString() {
            return label;
        }
    }
}
