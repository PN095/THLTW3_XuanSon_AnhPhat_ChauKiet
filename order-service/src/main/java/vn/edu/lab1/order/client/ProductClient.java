package vn.edu.lab1.order.client;

import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;

@Component
public class ProductClient {
    private final RestTemplate restTemplate;
    private final String productServiceUrl;

    public ProductClient(RestTemplate restTemplate,
                         @Value("${product.service.url:http://PRODUCT-SERVICE}") String productServiceUrl) {
        this.restTemplate = restTemplate;
        this.productServiceUrl = productServiceUrl;
    }

    public ProductDetails getProduct(Long productId) {
        try {
            ProductDetails product = restTemplate.getForObject(
                    productServiceUrl + "/api/products/{id}", ProductDetails.class, productId);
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
