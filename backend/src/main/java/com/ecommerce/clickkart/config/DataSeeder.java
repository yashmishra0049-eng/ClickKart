package com.ecommerce.clickkart.config;

import com.ecommerce.clickkart.entity.Product;
import com.ecommerce.clickkart.entity.Role;
import com.ecommerce.clickkart.entity.User;
import com.ecommerce.clickkart.repository.ProductRepository;
import com.ecommerce.clickkart.repository.UserRepository;
import java.math.BigDecimal;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Creates demo data on startup so a fresh clone is usable immediately.
 *
 * <ul>
 *   <li>Products are added only when the catalogue is empty (safe to restart).</li>
 *   <li>The admin account is created only when ADMIN_PASSWORD is configured and the e-mail
 *       is not taken yet, so no credentials are ever hardcoded for production.</li>
 *   <li>Disable everything with SEED_DATA=false.</li>
 * </ul>
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final boolean enabled;
    private final String adminEmail;
    private final String adminPassword;

    public DataSeeder(ProductRepository productRepository, UserRepository userRepository,
                      PasswordEncoder passwordEncoder,
                      @Value("${app.seed.enabled:true}") boolean enabled,
                      @Value("${app.admin.email:}") String adminEmail,
                      @Value("${app.admin.password:}") String adminPassword) {
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.enabled = enabled;
        this.adminEmail = adminEmail == null ? "" : adminEmail.trim().toLowerCase();
        this.adminPassword = adminPassword == null ? "" : adminPassword;
    }

    @Override
    public void run(String... args) {
        if (!enabled) {
            return;
        }
        seedAdmin();
        seedProducts();
    }

    private void seedAdmin() {
        if (adminPassword.isBlank() || adminEmail.isBlank()) {
            log.info("No ADMIN_PASSWORD configured - skipping admin creation.");
            return;
        }
        if (userRepository.existsByEmail(adminEmail)) {
            return;
        }
        userRepository.save(new User("Admin", adminEmail, passwordEncoder.encode(adminPassword), Role.ADMIN));
        log.info("Created admin account {}", adminEmail);
    }

    private void seedProducts() {
        if (productRepository.count() > 0) {
            return;
        }
        List<Product> products = List.of(
                p("Noise-Cancelling Wireless Headphones", "SonicWave", "Electronics", "4999", "7999", 40, 4.4, 1280,
                        "Over-ear Bluetooth headphones with active noise cancellation and 40-hour battery life."),
                p("Smart Fitness Band 6", "FitPulse", "Electronics", "1799", "2999", 120, 4.1, 3410,
                        "AMOLED display, heart-rate and SpO2 tracking, 14-day battery, water resistant."),
                p("Portable Bluetooth Speaker", "BoomBox", "Electronics", "1299", "2499", 75, 4.3, 2190,
                        "Compact 20W speaker with deep bass, IPX7 waterproofing and 12-hour playtime."),
                p("USB-C Fast Charger 65W", "VoltEdge", "Electronics", "1499", "1999", 200, 4.5, 870,
                        "GaN charger that powers laptops, tablets and phones with one compact brick."),
                p("Mechanical Gaming Keyboard", "KeyForge", "Electronics", "2999", "4499", 55, 4.2, 640,
                        "Hot-swappable switches, per-key RGB lighting and a durable aluminium frame."),
                p("Men's Slim Fit Cotton Shirt", "UrbanThread", "Fashion", "699", "1499", 150, 4.0, 960,
                        "Breathable cotton shirt with a modern slim fit, ideal for office and casual wear."),
                p("Women's Running Shoes", "StrideX", "Fashion", "1999", "3499", 90, 4.3, 1520,
                        "Lightweight mesh upper with cushioned sole for all-day comfort."),
                p("Classic Denim Jacket", "UrbanThread", "Fashion", "1799", "2999", 60, 4.2, 430,
                        "Timeless denim jacket with a soft inner lining and durable stitching."),
                p("Non-Stick Cookware Set (5 pcs)", "ChefMate", "Home & Kitchen", "2199", "3999", 45, 4.4, 1180,
                        "PFOA-free non-stick set with induction-compatible base and cool-touch handles."),
                p("Stainless Steel Water Bottle 1L", "HydroLife", "Home & Kitchen", "499", "899", 300, 4.5, 4120,
                        "Double-wall insulated bottle keeps drinks cold for 24h and hot for 12h."),
                p("Robot Vacuum Cleaner", "CleanBot", "Home & Kitchen", "12999", "19999", 18, 4.1, 560,
                        "Smart mapping, strong suction and app control for hands-free cleaning."),
                p("Vitamin C Face Serum", "GlowLab", "Beauty", "399", "799", 220, 4.2, 2740,
                        "Brightening serum with 10% vitamin C and hyaluronic acid for glowing skin."),
                p("Matte Lipstick Set (4 shades)", "GlowLab", "Beauty", "599", "1199", 140, 4.0, 890,
                        "Long-lasting, smudge-proof matte finish in four everyday shades."),
                p("Atomic Habits", "Penguin", "Books", "399", "799", 250, 4.7, 9800,
                        "A practical guide to building good habits and breaking bad ones."),
                p("The Psychology of Money", "Jaico", "Books", "299", "399", 180, 4.6, 7400,
                        "Timeless lessons on wealth, greed and happiness."),
                p("Organic Rolled Oats 1kg", "NatureFirst", "Groceries", "189", "299", 400, 4.3, 3200,
                        "Whole-grain rolled oats, high in fibre, perfect for a healthy breakfast."),
                p("Cold-Pressed Almonds 500g", "NatureFirst", "Groceries", "449", "699", 160, 4.4, 1650,
                        "Premium California almonds, rich in protein and healthy fats."),
                p("Yoga Mat 6mm Anti-Slip", "FlexFit", "Sports", "599", "1299", 130, 4.3, 2080,
                        "Extra-thick, non-slip yoga mat with carry strap for home and studio use."),
                p("Adjustable Dumbbell Set 20kg", "IronCore", "Sports", "2499", "3999", 35, 4.2, 710,
                        "Space-saving adjustable dumbbells for full-body strength training."),
                p("Building Blocks Creative Set (500 pcs)", "BrickJoy", "Toys", "899", "1599", 85, 4.5, 1330,
                        "Colourful, child-safe blocks that spark imagination and motor skills."),
                p("Remote Control Racing Car", "SpeedyToys", "Toys", "1199", "1999", 0, 4.0, 520,
                        "High-speed rechargeable RC car with shock-absorbing suspension (currently out of stock)."));
        productRepository.saveAll(products);
        log.info("Seeded {} demo products", products.size());
    }

    private static Product p(String name, String brand, String category, String price, String mrp,
                             int stock, double rating, int ratingCount, String description) {
        Product product = new Product();
        product.setName(name);
        product.setBrand(brand);
        product.setCategory(category);
        product.setPrice(new BigDecimal(price));
        product.setMrp(new BigDecimal(mrp));
        product.setStock(stock);
        product.setRatingAvg(rating);
        product.setRatingCount(ratingCount);
        product.setDescription(description);
        return product;
    }
}
