package vn.iotstar.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.repository.CategoryRepository;
import vn.iotstar.repository.ProductRepository;
import vn.iotstar.service.IStorageService;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Date;
import java.util.List;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedSampleData(
            CategoryRepository categoryRepository,
            ProductRepository productRepository,
            IStorageService storageService) {
        return args -> {
            storageService.init();
            if (categoryRepository.count() > 0) {
                return;
            }

            writePlaceholderSvg(storageService, "cat-laptop.svg", "#0f4c81", "LAP");
            writePlaceholderSvg(storageService, "cat-phone.svg", "#0d9488", "PHN");
            writePlaceholderSvg(storageService, "cat-fashion.svg", "#7c3aed", "FSH");
            writePlaceholderSvg(storageService, "cat-accessory.svg", "#d97706", "ACC");

            Category laptop = new Category(null, "Laptop", "cat-laptop.svg", null);
            Category phone = new Category(null, "Điện thoại", "cat-phone.svg", null);
            Category fashion = new Category(null, "Thời trang", "cat-fashion.svg", null);
            Category accessory = new Category(null, "Phụ kiện công nghệ", "cat-accessory.svg", null);
            List<Category> savedCategories = categoryRepository.saveAll(List.of(laptop, phone, fashion, accessory));

            writePlaceholderSvg(storageService, "prod-thinkpad.svg", "#1e293b", "T14");
            writePlaceholderSvg(storageService, "prod-vivobook.svg", "#1d4ed8", "ASUS");
            writePlaceholderSvg(storageService, "prod-iphone.svg", "#0f766e", "IP16");
            writePlaceholderSvg(storageService, "prod-galaxy.svg", "#0369a1", "S24");
            writePlaceholderSvg(storageService, "prod-jacket.svg", "#6d28d9", "JKT");
            writePlaceholderSvg(storageService, "prod-mouse.svg", "#b45309", "MX3");

            long now = System.currentTimeMillis();
            productRepository.saveAll(List.of(
                    buildProduct("ThinkPad T14 Gen 4", 12, 24500000, "prod-thinkpad.svg",
                            "Laptop doanh nhân bền bỉ, Core i7, RAM 16GB, SSD 512GB.", 5.0,
                            new Date(now - 500000), (short) 1, savedCategories.get(0)),
                    buildProduct("ASUS Vivobook 15 OLED", 20, 16900000, "prod-vivobook.svg",
                            "Màn hình OLED 15.6 inch sắc nét, mỏng nhẹ cho sinh viên.", 8.0,
                            new Date(now - 400000), (short) 1, savedCategories.get(0)),
                    buildProduct("iPhone 16 Pro 256GB", 15, 28900000, "prod-iphone.svg",
                            "Chip A18 Pro, khung Titan, camera 48MP ProRAW.", 3.0,
                            new Date(now - 300000), (short) 1, savedCategories.get(1)),
                    buildProduct("Samsung Galaxy S24", 18, 18490000, "prod-galaxy.svg",
                            "Màn hình Dynamic AMOLED 2X 120Hz, Galaxy AI.", 10.0,
                            new Date(now - 200000), (short) 1, savedCategories.get(1)),
                    buildProduct("Áo khoác Denim Classic", 40, 690000, "prod-jacket.svg",
                            "Chất liệu cotton denim dày dặn, form regular unisex.", 15.0,
                            new Date(now - 100000), (short) 1, savedCategories.get(2)),
                    buildProduct("Chuột Logitech MX Master 3S", 30, 2290000, "prod-mouse.svg",
                            "Cảm biến 8000 DPI, click êm, kết nối đa thiết bị Bluetooth/Bolt.", 0.0,
                            new Date(now), (short) 1, savedCategories.get(3))
            ));
        };
    }

    private Product buildProduct(
            String name, int qty, double price, String image, String desc,
            double discount, Date date, short status, Category category) {
        Product p = new Product();
        p.setProductName(name);
        p.setQuantity(qty);
        p.setUnitPrice(price);
        p.setImages(image);
        p.setDescription(desc);
        p.setDiscount(discount);
        p.setCreateDate(date);
        p.setStatus(status);
        p.setCategory(category);
        return p;
    }

    private void writePlaceholderSvg(IStorageService storageService, String filename, String bg, String label) {
        try {
            Path target = storageService.load(filename);
            if (!Files.exists(target)) {
                String svg = """
                        <svg xmlns="http://www.w3.org/2000/svg" width="160" height="160" viewBox="0 0 160 160">
                          <rect width="160" height="160" rx="20" fill="%s"/>
                          <text x="50%%" y="54%%" dominant-baseline="middle" text-anchor="middle"
                                fill="#ffffff" font-family="Segoe UI, Arial, sans-serif" font-size="40" font-weight="700">%s</text>
                        </svg>
                        """.formatted(bg, label);
                Files.writeString(target, svg, StandardCharsets.UTF_8);
            }
        } catch (Exception ignored) {
            // Non-fatal: UI still shows fallback icon when image is absent.
        }
    }
}
