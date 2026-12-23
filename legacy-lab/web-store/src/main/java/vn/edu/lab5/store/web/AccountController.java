package vn.edu.lab5.store.web;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import vn.edu.lab5.store.client.OrderServiceClient;
import vn.edu.lab5.store.domain.StoreAccount;
import vn.edu.lab5.store.domain.StoreOrderMetadata;
import vn.edu.lab5.store.repository.StoreAccountRepository;
import vn.edu.lab5.store.repository.StoreOrderMetadataRepository;

@Controller
public class AccountController {
    private final StoreAccountRepository accounts;
    private final OrderServiceClient orders;
    private final StoreOrderMetadataRepository metadata;

    public AccountController(StoreAccountRepository accounts, OrderServiceClient orders,
                             StoreOrderMetadataRepository metadata) {
        this.accounts = accounts;
        this.orders = orders;
        this.metadata = metadata;
    }

    @GetMapping("/account/orders")
    public String orders(Authentication authentication, Model model) {
        StoreAccount account = accounts.findByEmailIgnoreCase(authentication.getName()).orElseThrow();
        List<OrderServiceClient.Order> customerOrders = orders.findAll().stream()
                .filter(order -> order.userId().equals(account.getCustomerId()))
                .sorted((first, second) -> second.createdAt().compareTo(first.createdAt()))
                .toList();
        Map<Long, StoreOrderMetadata> orderDetails = metadata
                .findByAccountIdOrderByCreatedAtDesc(account.getId()).stream()
                .collect(Collectors.toMap(StoreOrderMetadata::getOrderId, Function.identity()));
        model.addAttribute("account", account);
        model.addAttribute("orders", customerOrders);
        model.addAttribute("metadata", orderDetails);
        return "account-orders";
    }
}
