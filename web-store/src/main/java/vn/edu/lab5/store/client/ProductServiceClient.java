package vn.edu.lab5.store.client;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class ProductServiceClient {
    private static final ParameterizedTypeReference<List<Product>> PRODUCTS = new ParameterizedTypeReference<>() {};
    private static final ParameterizedTypeReference<List<Category>> CATEGORIES = new ParameterizedTypeReference<>() {};

    private final RestTemplate rest;
    private final String baseUrl;

    public ProductServiceClient(RestTemplate rest,
                                @Value("${product.service.url}") String baseUrl) {
        this.rest = rest;
        this.baseUrl = baseUrl;
    }

    public List<Product> findAll() {
        List<Product> products = rest.exchange(baseUrl + "/api/products", HttpMethod.GET, null, PRODUCTS).getBody();
        return products == null ? List.of() : products;
    }

    public Product findById(Long id) {
        return rest.getForObject(baseUrl + "/api/products/{id}", Product.class, id);
    }

    public List<Category> categories() {
        List<Category> categories = rest.exchange(baseUrl + "/api/categories", HttpMethod.GET, null, CATEGORIES).getBody();
        return categories == null ? List.of() : categories;
    }

    public Product save(ProductInput input) {
        ProductWrite body = new ProductWrite(input.sku(), input.name(), input.description(),
                input.price(), input.stock(), input.categoryId());
        if (input.id() == null) {
            return rest.postForObject(baseUrl + "/api/products", body, Product.class);
        }
        rest.put(baseUrl + "/api/products/{id}", body, input.id());
        return findById(input.id());
    }

    public void delete(Long id) {
        rest.delete(baseUrl + "/api/products/{id}", id);
    }

    public record Product(Long id, String sku, String name, String description,
                          BigDecimal price, Integer stock, Long categoryId, String categoryName) {}
    public record Category(Long id, String name, String description) {}
    public record ProductInput(Long id, String sku, String name, String description,
                               BigDecimal price, Integer stock, Long categoryId) {}
    public record ProductWrite(String sku, String name, String description,
                               BigDecimal price, Integer stock, Long categoryId) {}
}
