package shop.service;

public interface ProductReader {
    shop.model.Product get(String id);
    shop.model.Product view(String id);
}
