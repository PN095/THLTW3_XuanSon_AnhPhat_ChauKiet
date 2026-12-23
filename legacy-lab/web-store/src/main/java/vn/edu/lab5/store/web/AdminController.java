package vn.edu.lab5.store.web;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;
import vn.edu.lab5.store.client.OrderServiceClient;
import vn.edu.lab5.store.client.ProductServiceClient;
import vn.edu.lab5.store.client.UserServiceClient;
import vn.edu.lab5.store.domain.StoreAccount;
import vn.edu.lab5.store.domain.StoreOrderMetadata;
import vn.edu.lab5.store.repository.StoreAccountRepository;
import vn.edu.lab5.store.repository.StoreOrderMetadataRepository;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private static final List<String> ORDER_STATUSES =
            List.of("RECEIVED", "CONFIRMED", "PREPARING", "DELIVERED", "CANCELLED");

    private final ProductServiceClient products;
    private final UserServiceClient users;
    private final OrderServiceClient orders;
    private final StoreAccountRepository accounts;
    private final StoreOrderMetadataRepository metadata;

    public AdminController(ProductServiceClient products, UserServiceClient users,
                           OrderServiceClient orders, StoreAccountRepository accounts,
                           StoreOrderMetadataRepository metadata) {
        this.products = products;
        this.users = users;
        this.orders = orders;
        this.accounts = accounts;
        this.metadata = metadata;
    }

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("carCount", products.findAll().size());
        model.addAttribute("customerCount", users.findAll().size());
        model.addAttribute("orderCount", orders.findAll().size());
        model.addAttribute("accountCount", accounts.count());
        model.addAttribute("recentOrders", orders.findAll().stream()
                .sorted((a, b) -> b.createdAt().compareTo(a.createdAt())).limit(5).toList());
        return "admin/dashboard";
    }

    @GetMapping("/cars")
    public String cars(Model model) {
        model.addAttribute("cars", products.findAll());
        return "admin/cars";
    }

    @GetMapping("/cars/new")
    public String newCar(Model model) {
        model.addAttribute("form", new ProductForm(null, "", "", "", BigDecimal.ZERO, 0, null));
        model.addAttribute("categories", products.categories());
        return "admin/car-form";
    }

    @GetMapping("/cars/{id}/edit")
    public String editCar(@PathVariable Long id, Model model) {
        ProductServiceClient.Product car = products.findById(id);
        model.addAttribute("form", new ProductForm(car.id(), car.sku(), car.name(),
                car.description(), car.price(), car.stock(), car.categoryId()));
        model.addAttribute("categories", products.categories());
        return "admin/car-form";
    }

    @PostMapping("/cars/save")
    public String saveCar(@Valid @ModelAttribute("form") ProductForm form,
                          BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("categories", products.categories());
            return "admin/car-form";
        }
        try {
            products.save(new ProductServiceClient.ProductInput(form.id(), form.sku(),
                    form.name(), form.description(), form.price(), form.stock(), form.categoryId()));
            return "redirect:/admin/cars?saved";
        } catch (org.springframework.web.client.HttpClientErrorException |
                 org.springframework.web.client.HttpServerErrorException exception) {
            model.addAttribute("categories", products.categories());
            model.addAttribute("error", "Không lưu được xe. Kiểm tra SKU, danh mục và dữ liệu nhập.");
            return "admin/car-form";
        }
    }

    @PostMapping("/cars/{id}/delete")
    public String deleteCar(@PathVariable Long id) {
        products.delete(id);
        return "redirect:/admin/cars?deleted";
    }

    @GetMapping("/orders")
    public String orders(Model model) {
        List<OrderServiceClient.Order> allOrders = orders.findAll().stream()
                .sorted((a, b) -> b.createdAt().compareTo(a.createdAt())).toList();
        Map<Long, StoreOrderMetadata> details = metadata.findAllByOrderByCreatedAtDesc().stream()
                .collect(Collectors.toMap(StoreOrderMetadata::getOrderId, Function.identity()));
        model.addAttribute("orders", allOrders);
        model.addAttribute("metadata", details);
        model.addAttribute("statuses", ORDER_STATUSES);
        return "admin/orders";
    }

    @PostMapping("/orders/{id}/status")
    public String updateOrderStatus(@PathVariable Long id, String status) {
        if (!ORDER_STATUSES.contains(status)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Trạng thái đơn không hợp lệ.");
        }
        StoreOrderMetadata details = metadata.findByOrderId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Không tìm thấy đơn hàng do cửa hàng tạo."));
        details.setStatus(status);
        metadata.save(details);
        return "redirect:/admin/orders?updated";
    }

    @GetMapping("/customers")
    public String customers(Model model) {
        model.addAttribute("customers", users.findAll());
        return "admin/customers";
    }

    @PostMapping("/customers/{id}/delete")
    public String deleteCustomer(@PathVariable Long id) {
        users.delete(id);
        return "redirect:/admin/customers?deleted";
    }

    @PostMapping("/customers/{id}/edit")
    public String editCustomer(@PathVariable Long id, String fullName, String email, String phone) {
        users.update(id, new UserServiceClient.CustomerInput(fullName, email, phone));
        return "redirect:/admin/customers?updated";
    }

    @GetMapping("/accounts")
    public String accounts(Model model) {
        model.addAttribute("accounts", accounts.findAllByOrderByCreatedAtDesc());
        return "admin/accounts";
    }

    @PostMapping("/accounts/{id}/toggle")
    public String toggleAccount(@PathVariable Long id) {
        StoreAccount account = accounts.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        account.setEnabled(!account.isEnabled());
        accounts.save(account);
        return "redirect:/admin/accounts?updated";
    }

    public record ProductForm(Long id,
                             @NotBlank @Size(max = 80) String sku,
                             @NotBlank @Size(max = 180) String name,
                             @Size(max = 255) String description,
                             @NotNull @DecimalMin("0.01") BigDecimal price,
                             @NotNull @Min(0) Integer stock,
                             @NotNull Long categoryId) {}
}
