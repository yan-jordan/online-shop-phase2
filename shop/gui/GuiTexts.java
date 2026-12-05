package shop.gui;

import java.util.LinkedHashMap;
import java.util.Map;
import shop.model.OrderStatus;
import shop.model.PaymentStatus;
import shop.model.SortOrder;

public final class GuiTexts {
    private static final Map<String, String> ERRORS = new LinkedHashMap<>();

    static {
        ERRORS.put("Login required", "ابتدا وارد حساب کاربری شوید");
        ERRORS.put("Incorrect login or password", "ایمیل/تلفن یا رمز عبور نادرست است");
        ERRORS.put("Login already registered", "این حساب قبلاً ثبت شده است");
        ERRORS.put("Enter a valid email or phone", "ایمیل یا شماره تلفن معتبر وارد کنید");
        ERRORS.put("Admin required", "دسترسی مدیر لازم است");
        ERRORS.put("Cart is empty", "سبد خرید خالی است");
        ERRORS.put("Order already paid", "این سفارش قبلاً پرداخت شده است");
        ERRORS.put("Purchase required", "برای ثبت نظر یا امتیاز باید این محصول را خریده باشید");
        ERRORS.put("Product not found", "محصول پیدا نشد");
        ERRORS.put("Product unavailable or insufficient stock", "موجودی کافی نیست یا محصول در دسترس نیست");
        ERRORS.put("Address not found in your account", "آدرس در حساب شما پیدا نشد");
        ERRORS.put("Order not found in your account", "سفارش در حساب شما پیدا نشد");
        ERRORS.put("Product not in cart", "این محصول در سبد خرید نیست");
        ERRORS.put("Quantity must be positive", "تعداد باید بیشتر از صفر باشد");
        ERRORS.put("Category not found", "دسته‌بندی پیدا نشد");
        ERRORS.put("Product is inactive", "این محصول غیرفعال است");
        ERRORS.put("Account not found", "حساب کاربری پیدا نشد");
        ERRORS.put("Invalid recovery token", "کد بازیابی نامعتبر است");
        ERRORS.put("Duplicate payment result", "نتیجه پرداخت تکراری است");
        ERRORS.put("Payment data mismatch", "اطلاعات پرداخت همخوانی ندارد");
        ERRORS.put("Search text too long", "متن جستجو بیش از حد طولانی است");
        ERRORS.put("Invalid price range", "بازه قیمت نامعتبر است");
        ERRORS.put("Rating must be 1 to 5", "امتیاز باید بین ۱ تا ۵ باشد");
        ERRORS.put("Insufficient stock", "موجودی کافی نیست");
        ERRORS.put("Negative stock", "موجودی نمی‌تواند منفی باشد");
        ERRORS.put("Empty order", "سفارش خالی است");
        ERRORS.put("Invalid or inactive category", "دسته‌بندی نامعتبر یا غیرفعال است");
        ERRORS.put("Unknown command", "دستور ناشناخته است");
        ERRORS.put("Name is required", "نام الزامی است");
        ERRORS.put("Password is required", "رمز عبور الزامی است");
        ERRORS.put("Login is required", "ایمیل یا تلفن الزامی است");
        ERRORS.put("Receiver is required", "نام گیرنده الزامی است");
        ERRORS.put("Phone is required", "شماره تلفن الزامی است");
        ERRORS.put("City is required", "شهر الزامی است");
        ERRORS.put("Street is required", "خیابان الزامی است");
        ERRORS.put("Product name is required", "نام محصول الزامی است");
        ERRORS.put("Review is required", "متن نظر الزامی است");
        ERRORS.put("Review too long", "متن نظر بیش از حد طولانی است");
        ERRORS.put("Amount must be nonnegative", "مبلغ نمی‌تواند منفی باشد");
        ERRORS.put("Password hashing unavailable", "امکان رمزنگاری رمز عبور وجود ندارد");
    }

    private GuiTexts() {
    }

    public static String translate(String message) {
        if (message == null || message.isBlank()) {
            return "خطایی رخ داد. لطفاً دوباره تلاش کنید.";
        }
        String mapped = ERRORS.get(message);
        if (mapped != null) {
            return mapped;
        }
        for (Map.Entry<String, String> entry : ERRORS.entrySet()) {
            if (message.startsWith(entry.getKey()) || message.contains(entry.getKey())) {
                return entry.getValue();
            }
        }
        if (message.endsWith(" is required")) {
            return "لطفاً همه فیلدهای ضروری را تکمیل کنید.";
        }
        return "خطا: " + message;
    }

    public static String sortLabel(SortOrder sort) {
        return switch (sort) {
            case CHEAPEST -> "ارزان‌ترین";
            case MOST_EXPENSIVE -> "گران‌ترین";
            case NEWEST -> "جدیدترین";
            case POPULAR -> "محبوب‌ترین";
            case TOP_RATED -> "بالاترین امتیاز";
        };
    }

    public static String orderStatus(OrderStatus status) {
        return switch (status) {
            case PENDING -> "در انتظار پرداخت";
            case PAID -> "پرداخت‌شده";
        };
    }

    public static String paymentStatus(PaymentStatus status) {
        return switch (status) {
            case SUCCESS -> "موفق";
            case FAILED -> "ناموفق";
        };
    }

    public static String stockStatus(int stock) {
        if (stock <= 0) {
            return "ناموجود";
        }
        return "موجود (" + stock + ")";
    }
}
