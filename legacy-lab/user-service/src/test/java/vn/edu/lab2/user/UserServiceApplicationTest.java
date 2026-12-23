package vn.edu.lab2.user;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "spring.rabbitmq.listener.simple.auto-startup=false",
                "spring.datasource.url=jdbc:h2:mem:users-test;DB_CLOSE_DELAY=-1",
                "spring.datasource.username=sa",
                "spring.sql.init.mode=never"
        })
class UserServiceApplicationTest {
    @Autowired
    private TestRestTemplate http;

    @Test
    void seededCustomerCanBeReadAndNewCustomerIsPersisted() {
        var seeded = http.getForEntity("/api/users/1", JsonNode.class);
        assertThat(seeded.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(seeded.getBody().get("email").asText()).isEqualTo("an@example.com");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        var request = new HttpEntity<>(Map.of(
                "fullName", "Customer Test",
                "email", "customer-test@example.com",
                "phone", "0900000010"), headers);
        var created = http.postForEntity("/api/users", request, JsonNode.class);

        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        long id = created.getBody().get("id").asLong();
        var fetched = http.exchange("/api/users/" + id, HttpMethod.GET, null, JsonNode.class);

        assertThat(fetched.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(fetched.getBody().get("fullName").asText()).isEqualTo("Customer Test");
        assertThat(fetched.getBody().get("email").asText()).isEqualTo("customer-test@example.com");
    }
}
