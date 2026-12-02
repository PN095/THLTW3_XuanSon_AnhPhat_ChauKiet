package vn.edu.lab1.order.client;

import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;

@Component
public class ProductClient {
    private final RestClient restClient;

    public ProductClient(@Qualifier("productRestClient") RestClient productRestClient) {
        this.restClient = productRestClient;
    }

    public ProductDetails getProduct(Long productId) {
        try {
            ProductDetails product = restClient.get()
                    .uri("/api/products/{id}", productId)
                    .retrieve()
                    .body(ProductDetails.class);
            if (product == null) {
                throw new ProductServiceUnavailableException("Product Service trả về dữ liệu rỗng");
            }
            return product;
        } catch (HttpClientErrorException.NotFound exception) {
            throw new ProductNotFoundException(productId);
        } catch (RestClientException exception) {
            throw new ProductServiceUnavailableException(
                    "Không thể lấy sản phẩm " + productId + " từ Product Service", exception);
        }
    }

    public record ProductDetails(Long id, String sku, String name, String description, BigDecimal price,
                                 Integer stock, Long categoryId, String categoryName) {
    }
}
