package com.ecommerce.clickkart.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "products", indexes = {
        @Index(name = "idx_product_category", columnList = "category"),
        @Index(name = "idx_product_brand", columnList = "brand")
})
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Optimistic locking: protects stock from concurrent orders. */
    @Version
    private Long version;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(length = 2000)
    private String description;

    @Column(length = 100)
    private String brand;

    @Column(nullable = false, length = 100)
    private String category;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    /** Maximum retail price, used to show the discount. */
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal mrp;

    /** Derived from price/mrp on every save; stored so the catalogue can be sorted by discount in SQL. */
    @Column(nullable = false)
    private int discountPercent;

    @Column(nullable = false)
    private int stock;

    @Column(length = 1000)
    private String imageUrl;

    @Column(nullable = false)
    private double ratingAvg;

    @Column(nullable = false)
    private int ratingCount;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    public Product() {
    }

    @PrePersist
    @PreUpdate
    void computeDiscount() {
        if (mrp == null || price == null || mrp.signum() <= 0 || mrp.compareTo(price) <= 0) {
            discountPercent = 0;
            return;
        }
        discountPercent = mrp.subtract(price).multiply(BigDecimal.valueOf(100))
                .divide(mrp, 0, java.math.RoundingMode.HALF_UP).intValue();
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public BigDecimal getMrp() { return mrp; }
    public void setMrp(BigDecimal mrp) { this.mrp = mrp; }
    public int getDiscountPercent() { return discountPercent; }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public double getRatingAvg() { return ratingAvg; }
    public void setRatingAvg(double ratingAvg) { this.ratingAvg = ratingAvg; }
    public int getRatingCount() { return ratingCount; }
    public void setRatingCount(int ratingCount) { this.ratingCount = ratingCount; }
    public Instant getCreatedAt() { return createdAt; }
}
