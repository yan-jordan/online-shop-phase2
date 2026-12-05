package shop.gui.panel;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import shop.gui.GuiDialogs;
import shop.gui.GuiTexts;
import shop.gui.GuiTheme;
import shop.gui.MainFrame;
import shop.gui.ShopContext;
import shop.model.Category;
import shop.model.Money;
import shop.model.Product;
import shop.model.ProductDetails;
import shop.model.StockChange;

public final class AdminInventoryPanel extends JPanel {
    private final ShopContext context;
    private final MainFrame frame;
    private final DefaultTableModel productModel = new DefaultTableModel(
            new String[] {"محصول", "قیمت", "موجودی", "فعال", "دسته", "برند"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable productTable = new JTable(productModel);
    private final DefaultTableModel historyModel = new DefaultTableModel(
            new String[] {"محصول", "تغییر", "موجودی بعد"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable historyTable = new JTable(historyModel);
    private final JComboBox<ProductItem> productBox = new JComboBox<>();
    private final JSpinner stockDelta = new JSpinner(new SpinnerNumberModel(1, -100000, 100000, 1));
    private final JTextField categoryName = GuiTheme.field(16);
    private final JTextField nameField = GuiTheme.field(16);
    private final JTextArea descriptionField = GuiTheme.area(3, 20);
    private final JTextField brandField = GuiTheme.field(12);
    private final JTextField priceField = GuiTheme.ltrField(10);
    private final JTextField imagesField = GuiTheme.ltrField(20);
    private final JSpinner stockField = new JSpinner(new SpinnerNumberModel(1, 0, 100000, 1));
    private final JComboBox<CategoryItem> categoryBox = new JComboBox<>();
    private String editingProductId;

    public AdminInventoryPanel(ShopContext context, MainFrame frame) {
        this.context = context;
        this.frame = frame;
        setOpaque(false);
        setLayout(new BorderLayout(GuiTheme.SPACE_LG, GuiTheme.SPACE_LG));
        setBorder(new javax.swing.border.EmptyBorder(
                GuiTheme.SPACE_LG, GuiTheme.SPACE_XL, GuiTheme.SPACE_XL, GuiTheme.SPACE_XL));

        GuiTheme.styleTable(productTable);
        GuiTheme.styleTable(historyTable);
        GuiTheme.styleCombo(productBox);
        GuiTheme.styleCombo(categoryBox);

        JPanel top = new JPanel(new BorderLayout(12, 12));
        top.setOpaque(false);
        top.add(buildStockCard(), BorderLayout.NORTH);
        top.add(buildProductForm(), BorderLayout.CENTER);

        JPanel tables = new JPanel(new BorderLayout(12, 12));
        tables.setOpaque(false);
        JPanel inventoryCard = GuiTheme.card();
        inventoryCard.setLayout(new BorderLayout(8, 8));
        inventoryCard.add(GuiTheme.heading("موجودی محصولات"), BorderLayout.NORTH);
        inventoryCard.add(new JScrollPane(productTable), BorderLayout.CENTER);
        JPanel historyCard = GuiTheme.card();
        historyCard.setLayout(new BorderLayout(8, 8));
        historyCard.add(GuiTheme.heading("تاریخچه تغییر موجودی"), BorderLayout.NORTH);
        historyCard.add(new JScrollPane(historyTable), BorderLayout.CENTER);
        historyCard.setPreferredSize(new Dimension(100, 180));
        tables.add(inventoryCard, BorderLayout.CENTER);
        tables.add(historyCard, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);
        add(tables, BorderLayout.CENTER);
    }

    public void applyTheme() {
        setOpaque(false);
        GuiTheme.styleTable(productTable);
        GuiTheme.styleTable(historyTable);
        GuiTheme.styleCombo(productBox);
        GuiTheme.styleCombo(categoryBox);
        GuiTheme.styleField(categoryName);
        GuiTheme.styleField(nameField);
        GuiTheme.styleField(brandField);
        GuiTheme.styleField(priceField);
        GuiTheme.styleField(imagesField);
        descriptionField.setBackground(GuiTheme.surface());
        descriptionField.setForeground(GuiTheme.text());
        GuiTheme.applyTree(this);
        refresh();
    }

    public void refresh() {
        if (!context.isAdmin()) {
            return;
        }
        try {
            productModel.setRowCount(0);
            productBox.removeAllItems();
            categoryBox.removeAllItems();
            for (Category category : context.products().listCategories()) {
                categoryBox.addItem(new CategoryItem(category));
            }
            List<Product> products = context.products().inventory();
            for (Product product : products) {
                productModel.addRow(new Object[] {
                        product.getDetails().name(),
                        product.getDetails().price().toString(),
                        product.getStock(),
                        product.isActive() ? "بله" : "خیر",
                        product.getDetails().category().name(),
                        product.getDetails().brand()
                });
                productBox.addItem(new ProductItem(product));
            }
            historyModel.setRowCount(0);
            for (StockChange change : context.products().stockHistory()) {
                String productName = change.productId();
                try {
                    productName = context.products().get(change.productId()).getDetails().name();
                } catch (RuntimeException ignored) {
                }
                historyModel.addRow(new Object[] {
                        productName,
                        change.difference(),
                        change.stockAfter()
                });
            }
            if (editingProductId != null) {
                for (int i = 0; i < productBox.getItemCount(); i++) {
                    if (editingProductId.equals(productBox.getItemAt(i).id())) {
                        productBox.setSelectedIndex(i);
                        break;
                    }
                }
            }
        } catch (IllegalArgumentException | IllegalStateException exception) {
            GuiDialogs.error(this, GuiTexts.translate(exception.getMessage()));
        }
    }

    private JPanel buildStockCard() {
        JPanel card = GuiTheme.card();
        card.setLayout(new BorderLayout(8, 8));
        card.add(GuiTheme.heading("تغییر موجودی و دسته‌بندی"), BorderLayout.NORTH);
        JPanel row = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        row.setOpaque(false);
        JButton change = GuiTheme.primaryButton("اعمال تغییر موجودی");
        change.addActionListener(event -> changeStock());
        JButton addCategory = GuiTheme.secondaryButton("افزودن دسته");
        addCategory.addActionListener(event -> addCategory());
        row.add(change);
        row.add(stockDelta);
        row.add(productBox);
        row.add(GuiTheme.label("محصول"));
        row.add(addCategory);
        row.add(categoryName);
        row.add(GuiTheme.label("نام دسته"));
        card.add(row, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildProductForm() {
        JPanel card = GuiTheme.card();
        card.setLayout(new BorderLayout(8, 8));
        card.add(GuiTheme.heading("ایجاد / ویرایش محصول"), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        addField(form, gbc, 0, "نام", nameField, "برند", brandField);
        addField(form, gbc, 1, "قیمت", priceField, "موجودی اولیه", stockField);
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;
        form.add(GuiTheme.label("دسته"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        form.add(categoryBox, gbc);
        gbc.gridx = 2;
        gbc.weightx = 0;
        form.add(GuiTheme.label("مسیر تصویر (اختیاری)"), gbc);
        gbc.gridx = 3;
        gbc.weightx = 1;
        form.add(imagesField, gbc);
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 0;
        form.add(GuiTheme.label("توضیح"), gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 3;
        gbc.weightx = 1;
        form.add(new JScrollPane(descriptionField), gbc);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        JButton create = GuiTheme.primaryButton("ایجاد محصول");
        JButton load = GuiTheme.secondaryButton("بارگذاری برای ویرایش");
        JButton saveEdit = GuiTheme.secondaryButton("ذخیره ویرایش");
        JButton deactivate = GuiTheme.dangerButton("غیرفعال‌سازی");
        JButton clear = GuiTheme.secondaryButton("پاک کردن فرم");
        create.addActionListener(event -> createProduct());
        load.addActionListener(event -> loadSelected());
        saveEdit.addActionListener(event -> saveEdit());
        deactivate.addActionListener(event -> deactivate());
        clear.addActionListener(event -> clearForm());
        actions.add(create);
        actions.add(load);
        actions.add(saveEdit);
        actions.add(deactivate);
        actions.add(clear);

        card.add(form, BorderLayout.CENTER);
        card.add(actions, BorderLayout.SOUTH);
        return card;
    }

    private void addField(JPanel form, GridBagConstraints gbc, int row,
            String label1, java.awt.Component field1, String label2, java.awt.Component field2) {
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

    private void changeStock() {
        ProductItem selected = (ProductItem) productBox.getSelectedItem();
        if (selected == null) {
            GuiDialogs.error(this, "یک محصول را انتخاب کنید.");
            return;
        }
        context.runService(() -> {
            context.products().changeStock(selected.id(), (Integer) stockDelta.getValue());
            context.notifyChanged();
            refresh();
            frame.refreshCurrent();
            GuiDialogs.info(this, "موجودی به‌روزرسانی شد.");
        }, message -> GuiDialogs.error(this, message));
    }

    private void addCategory() {
        context.runService(() -> {
            context.products().addCategory(categoryName.getText());
            categoryName.setText("");
            refresh();
            GuiDialogs.info(this, "دسته‌بندی افزوده شد.");
        }, message -> GuiDialogs.error(this, message));
    }

    private void createProduct() {
        try {
            ProductDetails details = readDetails();
            context.runService(() -> {
                context.products().create(details, (Integer) stockField.getValue());
                clearForm();
                context.notifyChanged();
                refresh();
                GuiDialogs.info(this, "محصول ایجاد شد.");
            }, message -> GuiDialogs.error(this, message));
        } catch (NumberFormatException exception) {
            GuiDialogs.error(this, "قیمت را به‌صورت عدد معتبر وارد کنید.");
        } catch (IllegalArgumentException exception) {
            GuiDialogs.error(this, GuiTexts.translate(exception.getMessage()));
        }
    }

    private void loadSelected() {
        ProductItem selected = (ProductItem) productBox.getSelectedItem();
        if (selected == null) {
            GuiDialogs.error(this, "یک محصول را انتخاب کنید.");
            return;
        }
        Product product = context.products().get(selected.id());
        editingProductId = product.getId();
        nameField.setText(product.getDetails().name());
        descriptionField.setText(product.getDetails().description());
        brandField.setText(product.getDetails().brand());
        priceField.setText(product.getDetails().price().toString());
        imagesField.setText(String.join(",", product.getDetails().images()));
        stockField.setValue(product.getStock());
        for (int i = 0; i < categoryBox.getItemCount(); i++) {
            if (categoryBox.getItemAt(i).category().id().equals(product.getDetails().category().id())) {
                categoryBox.setSelectedIndex(i);
                break;
            }
        }
    }

    private void saveEdit() {
        if (editingProductId == null) {
            GuiDialogs.error(this, "ابتدا یک محصول را برای ویرایش بارگذاری کنید.");
            return;
        }
        try {
            ProductDetails details = readDetails();
            context.runService(() -> {
                context.products().edit(editingProductId, details);
                clearForm();
                context.notifyChanged();
                refresh();
                GuiDialogs.info(this, "محصول ویرایش شد.");
            }, message -> GuiDialogs.error(this, message));
        } catch (NumberFormatException exception) {
            GuiDialogs.error(this, "قیمت را به‌صورت عدد معتبر وارد کنید.");
        } catch (IllegalArgumentException exception) {
            GuiDialogs.error(this, GuiTexts.translate(exception.getMessage()));
        }
    }

    private void deactivate() {
        ProductItem selected = (ProductItem) productBox.getSelectedItem();
        if (selected == null) {
            GuiDialogs.error(this, "یک محصول را انتخاب کنید.");
            return;
        }
        if (!GuiDialogs.confirm(this, "این محصول غیرفعال شود؟")) {
            return;
        }
        context.runService(() -> {
            context.products().deactivate(selected.id());
            context.notifyChanged();
            refresh();
            GuiDialogs.info(this, "محصول غیرفعال شد.");
        }, message -> GuiDialogs.error(this, message));
    }

    private ProductDetails readDetails() {
        CategoryItem categoryItem = (CategoryItem) categoryBox.getSelectedItem();
        if (categoryItem == null) {
            throw new IllegalArgumentException("Category not found");
        }
        String imagesText = imagesField.getText().trim();
        List<String> images = imagesText.isBlank() ? List.of() : List.of(imagesText.split(","));
        return new ProductDetails(
                nameField.getText(),
                descriptionField.getText(),
                brandField.getText(),
                new Money(new BigDecimal(priceField.getText().trim())),
                categoryItem.category(),
                images);
    }

    private void clearForm() {
        editingProductId = null;
        nameField.setText("");
        descriptionField.setText("");
        brandField.setText("");
        priceField.setText("");
        imagesField.setText("");
        stockField.setValue(1);
    }

    private record ProductItem(Product product) {
        String id() {
            return product.getId();
        }

        @Override
        public String toString() {
            return product.getDetails().name() + " [" + product.getStock() + "]";
        }
    }

    private record CategoryItem(Category category) {
        @Override
        public String toString() {
            return category.name();
        }
    }
}
