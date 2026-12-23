package vn.edu.shared.events;

import java.math.BigDecimal;
import java.time.Instant;

public record OrderCreatedMessage(Long orderId, Long userId, String customerName,
                                  String customerEmail, BigDecimal total, Instant createdAt) {
}
