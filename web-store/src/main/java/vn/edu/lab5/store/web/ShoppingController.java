package vn.edu.lab5.store.web;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import vn.edu.lab5.store.client.OrderServiceClient;
import vn.edu.lab5.store.client.ProductServiceClient;
import vn.edu.lab5.store.domain.StoreAccount;
import vn.edu.lab5.store.domain.StoreOrderMetadata;
import vn.edu.lab5.store.repository.StoreAccountRepository;
import vn.edu.lab5.store.repository.StoreOrderMetadataRepository;

@Controller
public class ShoppingController {
    private static final String CART_SESSION_KEY = "autodeutschCart";

    private final ProductServiceClient products;
    private final OrderServiceClient orders;
    private final StoreAccountRepository accounts;
    private final StoreOrderMetadataRepository orderMetadata;

    public ShoppingController(ProductServiceClient products, OrderServiceClient orders,
                              StoreAccountRepository accounts,
                              StoreOrderMetadataRepository orderMetadata) {
        this.products = products;
        this.orders = orders;
        this.accounts = accounts;
        this.orderMetadata = orderMetadata;
    }

    @PostMapping("/cart/add/{id}")
    public String addToCart(@PathVariable Long id, @RequestParam(defaultValue = "1") int quantity,
                            HttpSession session) {
        if (quantity < 1 || quantity > 10) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Số lượng phải từ 1 đến 10.");
        }
        ProductServiceClient.Product car = products.findById(id);
        if (car.stock() == null || car.stock() < quantity) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Xe không đủ số lượng trong kho.");
        }
        Map<Long, Integer> cart = cart(session);
        int nextQuantity = cart.getOrDefault(id, 0) + quantity;
        if (nextQuantity > car.stock()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Số lượng vượt quá xe hiện có.");
        }
        cart.put(id, nextQuantity);
        return "redirect:/cart";
    }

    @GetMapping("/cart")
    public String cart(HttpSession session, Model model) {
        model.addAttribute("items", cartItems(session));
        model.addAttribute("total", cartTotal(session));
        return "cart";
    }

    @PostMapping("/cart/items/{id}")
    public String updateCartItem(@PathVariable Long id, @RequestParam int quantity, HttpSession session) {
        Map<Long, Integer> cart = cart(session);
        if (quantity <= 0) {
            cart.remove(id);
        } else {
            ProductServiceClient.Product car = products.findById(id);
            if (car.stock() == null || quantity > car.stock()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Số lượng vượt quá xe hiện có.");
            }
            cart.put(id, Math.min(quantity, 10));
        }
        return "redirect:/cart";
    }

    @GetMapping("/checkout")
    public String checkout(HttpSession session, Model model, Authentication authentication) {
        if (cart(session).isEmpty()) {
            return "redirect:/cart";
        }
        StoreAccount account = currentAccount(authentication);
        model.addAttribute("items", cartItems(session));
        model.addAttribute("total", cartTotal(session));
        model.addAttribute("account", account);
        model.addAttribute("form", new CheckoutForm("", "COD"));
        return "checkout";
    }

    @PostMapping("/checkout")
    public String checkout(@Valid @ModelAttribute("form") CheckoutForm form,
                           BindingResult result, HttpSession session,
                           Authentication authentication, Model model) {
        List<CartItem> items = cartItems(session);
        StoreAccount account = currentAccount(authentication);
        if (items.isEmpty()) {
            return "redirect:/cart";
        }
        if (result.hasErrors()) {
            model.addAttribute("items", items);
            model.addAttribute("total", cartTotal(session));
            model.addAttribute("account", account);
            return "checkout";
        }
        if (!form.paymentMethod().equals("COD")) {
            model.addAttribute("error", "Phương thức thanh toán hiện hỗ trợ thanh toán khi nhận xe (COD).");
            model.addAttribute("items", items);
            model.addAttribute("total", cartTotal(session));
            model.addAttribute("account", account);
            return "checkout";
        }
        List<OrderServiceClient.CreateOrderItem> orderItems = items.stream()
                .map(item -> new OrderServiceClient.CreateOrderItem(item.car().id(), item.quantity()))
                .toList();
        OrderServiceClient.Order created = orders.create(
                new OrderServiceClient.CreateOrder(account.getCustomerId(), orderItems));
        orderMetadata.save(new StoreOrderMetadata(created.id(), account.getId(),
                form.deliveryAddress().trim(), form.paymentMethod()));
        cart(session).clear();
        return "redirect:/account/orders?placed=" + created.id();
    }

    private StoreAccount currentAccount(Authentication authentication) {
        return accounts.findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }

    @SuppressWarnings("unchecked")
    private Map<Long, Integer> cart(HttpSession session) {
        Object existing = session.getAttribute(CART_SESSION_KEY);
        if (existing instanceof Map<?, ?>) {
            return (Map<Long, Integer>) existing;
        }
        Map<Long, Integer> created = new LinkedHashMap<>();
        session.setAttribute(CART_SESSION_KEY, created);
        return created;
    }

    private List<CartItem> cartItems(HttpSession session) {
        List<CartItem> items = new ArrayList<>();
        List<ProductServiceClient.Product> inventory = products.findAll();
        for (Map.Entry<Long, Integer> entry : cart(session).entrySet()) {
            inventory.stream()
                    .filter(car -> car.id().equals(entry.getKey()))
                    .findFirst()
                    .ifPresent(car -> items.add(new CartItem(car, entry.getValue(),
                            car.price().multiply(BigDecimal.valueOf(entry.getValue())))));
        }
        return items;
    }

    private BigDecimal cartTotal(HttpSession session) {
        return cartItems(session).stream().map(CartItem::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public record CartItem(ProductServiceClient.Product car, int quantity, BigDecimal lineTotal) {}
    public record CheckoutForm(@NotBlank @Size(max = 500) String deliveryAddress, String paymentMethod) {}
}
