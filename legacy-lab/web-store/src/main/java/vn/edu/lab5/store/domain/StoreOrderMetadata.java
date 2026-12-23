package vn.edu.lab5.store.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "store_order_metadata")
public class StoreOrderMetadata {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long orderId;

    @Column(nullable = false)
    private Long accountId;

    @Column(nullable = false, length = 500)
    private String deliveryAddress;

    @Column(nullable = false)
    private String paymentMethod;

    @Column(nullable = false)
    private String status = "RECEIVED";

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected StoreOrderMetadata() {
    }

    public StoreOrderMetadata(Long orderId, Long accountId, String deliveryAddress, String paymentMethod) {
        this.orderId = orderId;
        this.accountId = accountId;
        this.deliveryAddress = deliveryAddress;
        this.paymentMethod = paymentMethod;
    }

    public Long getId() { return id; }
    public Long getOrderId() { return orderId; }
    public Long getAccountId() { return accountId; }
    public String getDeliveryAddress() { return deliveryAddress; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public void setStatus(String status) { this.status = status; }
}
