package vn.edu.lab1.order;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.web.client.RestClient;
import vn.edu.lab1.order.domain.OrderEntity;
import vn.edu.lab1.order.domain.OrderItemEntity;
import vn.edu.lab1.order.repository.OrderRepository;

import java.math.BigDecimal;
import java.util.List;

@SpringBootApplication
@EnableAsync
public class OrderServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(OrderServiceApplication.class, args);
    }

    @Bean("productRestClient")
    RestClient productRestClient(RestClient.Builder builder,
                                 @org.springframework.beans.factory.annotation.Value(
                                         "${product.service.url:http://localhost:8081}") String productServiceUrl) {
        return builder.baseUrl(productServiceUrl).build();
    }

    @Bean("userRestClient")
    RestClient userRestClient(RestClient.Builder builder,
                              @org.springframework.beans.factory.annotation.Value(
                                      "${user.service.url:http://localhost:8083}") String userServiceUrl) {
        return builder.baseUrl(userServiceUrl).build();
    }

    @Bean
    CommandLineRunner seedOrders(OrderRepository orders) {
        return args -> {
            if (orders.count() == 0) {
                orders.saveAll(List.of(
                        sampleOrder(1L, "Nguyen An", "an@example.com", "0900000001",
                                1L, "POR-911-CAR", "Porsche 911 Carrera", "9500000000"),
                        sampleOrder(2L, "Tran Binh", "binh@example.com", "0900000002",
                                2L, "BMW-320I-M", "BMW 320i M Sport", "1899000000"),
                        sampleOrder(3L, "Le Chi", "chi@example.com", "0900000003",
                                3L, "AUD-A6-45", "Audi A6 45 TFSI", "2799000000"),
                        sampleOrder(4L, "Pham Dung", "dung@example.com", "0900000004",
                                4L, "MB-C200-AV", "Mercedes-Benz C 200 Avantgarde", "1789000000"),
                        sampleOrder(5L, "Hoang Giang", "giang@example.com", "0900000005",
                                5L, "BMW-X5-XDRIVE", "BMW X5 xDrive40i", "4299000000")));
            }
        };
    }

    private static OrderEntity sampleOrder(Long userId, String name, String email, String phone,
                                           Long productId, String sku, String productName, String price) {
        OrderEntity order = new OrderEntity(userId, name, email, phone);
        order.addItem(new OrderItemEntity(productId, sku, productName, new BigDecimal(price), 1));
        return order;
    }
}
