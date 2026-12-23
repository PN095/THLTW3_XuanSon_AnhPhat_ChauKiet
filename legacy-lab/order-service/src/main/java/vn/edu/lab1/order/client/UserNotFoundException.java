package vn.edu.lab1.order.client;

public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(Long userId) {
        super("Không tìm thấy khách hàng " + userId);
    }
}
