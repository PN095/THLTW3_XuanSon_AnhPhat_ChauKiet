package vn.edu.lab1.order.client;

public class ProductNotFoundException extends RuntimeException {
    public ProductNotFoundException(Long productId) {
        super("Không tìm thấy sản phẩm " + productId);
    }
}
