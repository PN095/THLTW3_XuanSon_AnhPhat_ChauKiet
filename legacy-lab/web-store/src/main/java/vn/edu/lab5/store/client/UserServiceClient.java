package vn.edu.lab5.store.client;

import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class UserServiceClient {
    private static final ParameterizedTypeReference<List<Customer>> CUSTOMERS = new ParameterizedTypeReference<>() {};

    private final RestTemplate rest;
    private final String baseUrl;

    public UserServiceClient(RestTemplate rest, @Value("${user.service.url}") String baseUrl) {
        this.rest = rest;
        this.baseUrl = baseUrl;
    }

    public List<Customer> findAll() {
        List<Customer> customers = rest.exchange(baseUrl + "/api/users", HttpMethod.GET, null, CUSTOMERS).getBody();
        return customers == null ? List.of() : customers;
    }

    public Customer findById(Long id) {
        return rest.getForObject(baseUrl + "/api/users/{id}", Customer.class, id);
    }

    public Customer create(CustomerInput input) {
        return rest.postForObject(baseUrl + "/api/users", input, Customer.class);
    }

    public void update(Long id, CustomerInput input) {
        rest.put(baseUrl + "/api/users/{id}", input, id);
    }

    public void delete(Long id) {
        rest.delete(baseUrl + "/api/users/{id}", id);
    }

    public record Customer(Long id, String fullName, String email, String phone) {}
    public record CustomerInput(String fullName, String email, String phone) {}
}
