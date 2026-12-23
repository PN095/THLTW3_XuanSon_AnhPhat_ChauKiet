package vn.edu.lab1.order.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Component
public class UserClient {
    private final RestTemplate restTemplate;
    private final String userServiceUrl;

    public UserClient(RestTemplate restTemplate,
                      @Value("${user.service.url:http://USER-SERVICE}") String userServiceUrl) {
        this.restTemplate = restTemplate;
        this.userServiceUrl = userServiceUrl;
    }

    public UserDetails getUser(Long userId) {
        try {
            UserDetails user = restTemplate.getForObject(
                    userServiceUrl + "/api/users/{id}", UserDetails.class, userId);
            if (user == null) {
                throw new UserServiceUnavailableException("User Service trả về dữ liệu rỗng");
            }
            return user;
        } catch (HttpClientErrorException.NotFound exception) {
            throw new UserNotFoundException(userId);
        } catch (RestClientException exception) {
            throw new UserServiceUnavailableException(
                    "Không thể lấy khách hàng " + userId + " từ User Service", exception);
        }
    }

    public record UserDetails(Long id, String fullName, String email, String phone) {
    }
}
