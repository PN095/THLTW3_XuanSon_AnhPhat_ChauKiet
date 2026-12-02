package vn.edu.lab1.order.client;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class UserClient {
    private final RestClient restClient;

    public UserClient(@Qualifier("userRestClient") RestClient userRestClient) {
        this.restClient = userRestClient;
    }

    public UserDetails getUser(Long userId) {
        try {
            UserDetails user = restClient.get()
                    .uri("/api/users/{id}", userId)
                    .retrieve()
                    .body(UserDetails.class);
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
