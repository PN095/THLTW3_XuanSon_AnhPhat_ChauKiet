package vn.edu.lab5.store.web;

import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import vn.edu.lab5.store.client.ProductServiceClient;

@Controller
public class CatalogController {
    private final ProductServiceClient products;

    public CatalogController(ProductServiceClient products) {
        this.products = products;
    }

    @GetMapping("/")
    public String home(Model model) {
        List<ProductServiceClient.Product> inventory = products.findAll();
        model.addAttribute("featuredCars", inventory.stream().limit(3).toList());
        model.addAttribute("carCount", inventory.size());
        return "home";
    }

    @GetMapping("/cars")
    public String cars(@RequestParam(required = false) String q,
                       @RequestParam(required = false) Long category,
                       Model model) {
        List<ProductServiceClient.Product> inventory = products.findAll();
        if (q != null && !q.isBlank()) {
            String query = q.toLowerCase();
            inventory = inventory.stream()
                    .filter(car -> car.name().toLowerCase().contains(query)
                            || car.sku().toLowerCase().contains(query)
                            || (car.description() != null && car.description().toLowerCase().contains(query)))
                    .toList();
        }
        if (category != null) {
            inventory = inventory.stream().filter(car -> category.equals(car.categoryId())).toList();
        }
        model.addAttribute("cars", inventory);
        model.addAttribute("categories", products.categories());
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("selectedCategory", category);
        return "cars";
    }

    @GetMapping("/cars/{id}")
    public String carDetails(@PathVariable Long id, Model model) {
        model.addAttribute("car", products.findById(id));
        return "car-detail";
    }
}
