package shop.service;

public interface ProductSearch {
    java.util.List<shop.model.Product> search(shop.model.ProductFilter filter);
}
