package vn.edu.lab1.product;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import vn.edu.lab1.product.domain.Category;
import vn.edu.lab1.product.domain.Product;
import vn.edu.lab1.product.repository.CategoryRepository;
import vn.edu.lab1.product.repository.ProductRepository;

import java.math.BigDecimal;

@SpringBootApplication
public class ProductServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(ProductServiceApplication.class, args);
    }

    @Bean
    CommandLineRunner seedData(CategoryRepository categories, ProductRepository products) {
        return args -> {
            Category porsche = category(categories, "Porsche", "Xe thể thao hạng sang Porsche");
            Category bmw = category(categories, "BMW", "Xe sang thể thao BMW");
            Category audi = category(categories, "Audi", "Xe sang công nghệ Đức Audi");
            Category mercedes = category(categories, "Mercedes-Benz", "Xe sang Mercedes-Benz");

            seedProduct(products, "POR-911-CAR", "Porsche 911 Carrera",
                    "Coupe thể thao, động cơ boxer tăng áp.", "9500000000", 2, porsche);
            seedProduct(products, "BMW-320I-M", "BMW 320i M Sport",
                    "Sedan thể thao, động cơ TwinPower Turbo.", "1899000000", 4, bmw);
            seedProduct(products, "AUD-A6-45", "Audi A6 45 TFSI",
                    "Sedan hạng sang, động cơ 2.0L tăng áp.", "2799000000", 3, audi);
            seedProduct(products, "MB-C200-AV", "Mercedes-Benz C 200 Avantgarde",
                    "Sedan hạng sang, động cơ 1.5L tăng áp.", "1789000000", 5, mercedes);
            seedProduct(products, "BMW-X5-XDRIVE", "BMW X5 xDrive40i",
                    "SUV hạng sang, động cơ 3.0L TwinPower Turbo.", "4299000000", 2, bmw);
        };
    }

    private static Category category(CategoryRepository categories, String name, String description) {
        return categories.findByName(name).orElseGet(() -> categories.save(new Category(name, description)));
    }

    private static void seedProduct(ProductRepository products, String sku, String name,
                                    String description, String price, int stock, Category category) {
        if (products.findBySku(sku).isEmpty()) {
            products.save(new Product(sku, name, description, new BigDecimal(price), stock, category));
        }
    }
}
