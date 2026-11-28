package com.ecommerce.clickkart.service;

import com.ecommerce.clickkart.dto.CategoryCount;
import com.ecommerce.clickkart.dto.PageResponse;
import com.ecommerce.clickkart.dto.ProductDto;
import com.ecommerce.clickkart.dto.ProductRequest;
import com.ecommerce.clickkart.entity.Product;
import com.ecommerce.clickkart.exception.ResourceNotFoundException;
import com.ecommerce.clickkart.repository.CartItemRepository;
import com.ecommerce.clickkart.repository.ProductRepository;
import com.ecommerce.clickkart.repository.ReviewRepository;
import com.ecommerce.clickkart.repository.WishlistRepository;
import jakarta.persistence.criteria.Predicate;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CartItemRepository cartItemRepository;
    private final WishlistRepository wishlistRepository;
    private final ReviewRepository reviewRepository;

    public ProductService(ProductRepository productRepository, CartItemRepository cartItemRepository,
                          WishlistRepository wishlistRepository, ReviewRepository reviewRepository) {
        this.productRepository = productRepository;
        this.cartItemRepository = cartItemRepository;
        this.wishlistRepository = wishlistRepository;
        this.reviewRepository = reviewRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<ProductDto> search(String q, String category, String brand, BigDecimal minPrice,
                                           BigDecimal maxPrice, Double minRating, Boolean inStock,
                                           String sort, int page, int size) {

        Specification<Product> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (q != null && !q.isBlank()) {
                String like = "%" + q.trim().toLowerCase(Locale.ROOT) + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("name")), like),
                        cb.like(cb.lower(root.get("brand")), like),
                        cb.like(cb.lower(root.get("category")), like)));
            }
            if (category != null && !category.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("category")), category.trim().toLowerCase(Locale.ROOT)));
            }
            if (brand != null && !brand.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("brand")), brand.trim().toLowerCase(Locale.ROOT)));
            }
            if (minPrice != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.<BigDecimal>get("price"), minPrice));
            }
            if (maxPrice != null) {
                predicates.add(cb.lessThanOrEqualTo(root.<BigDecimal>get("price"), maxPrice));
            }
            if (minRating != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.<Double>get("ratingAvg"), minRating));
            }
            if (Boolean.TRUE.equals(inStock)) {
                predicates.add(cb.greaterThan(root.<Integer>get("stock"), 0));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 60);
        Page<Product> result = productRepository.findAll(spec, PageRequest.of(safePage, safeSize, sortFor(sort)));
        return PageResponse.of(result.map(Mapper::toDto));
    }

    private Sort sortFor(String sort) {
        String s = sort == null ? "featured" : sort.toLowerCase(Locale.ROOT);
        return switch (s) {
            case "newest" -> Sort.by(Sort.Direction.DESC, "id");
            case "price_asc" -> Sort.by(Sort.Direction.ASC, "price").and(Sort.by(Sort.Direction.ASC, "id"));
            case "price_desc" -> Sort.by(Sort.Direction.DESC, "price").and(Sort.by(Sort.Direction.ASC, "id"));
            case "rating" -> Sort.by(Sort.Direction.DESC, "ratingAvg", "ratingCount").and(Sort.by(Sort.Direction.ASC, "id"));
            case "discount" -> Sort.by(Sort.Direction.DESC, "discountPercent").and(Sort.by(Sort.Direction.ASC, "id"));
            default -> Sort.by(Sort.Direction.DESC, "ratingCount").and(Sort.by(Sort.Direction.ASC, "id"));
        };
    }

    @Transactional(readOnly = true)
    public ProductDto get(Long id) {
        return Mapper.toDto(find(id));
    }

    Product find(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product " + id + " not found"));
    }

    @Transactional
    public ProductDto create(ProductRequest req) {
        Product p = new Product();
        apply(p, req);
        return Mapper.toDto(productRepository.save(p));
    }

    @Transactional
    public ProductDto update(Long id, ProductRequest req) {
        Product p = find(id);
        apply(p, req);
        return Mapper.toDto(productRepository.save(p));
    }

    @Transactional
    public void delete(Long id) {
        Product p = find(id);
        // Remove rows that point to the product; past orders keep their own snapshot of name/price.
        cartItemRepository.deleteByProductId(id);
        wishlistRepository.deleteByProductId(id);
        reviewRepository.deleteByProductId(id);
        productRepository.delete(p);
    }

    private void apply(Product p, ProductRequest req) {
        p.setName(req.name().trim());
        p.setDescription(req.description() == null ? null : req.description().trim());
        p.setBrand(req.brand() == null || req.brand().isBlank() ? null : req.brand().trim());
        p.setCategory(req.category().trim());
        p.setPrice(req.price());
        BigDecimal mrp = req.mrp();
        p.setMrp(mrp == null || mrp.compareTo(req.price()) < 0 ? req.price() : mrp);
        p.setStock(req.stock());
        p.setImageUrl(req.imageUrl() == null || req.imageUrl().isBlank() ? null : req.imageUrl().trim());
    }

    @Transactional(readOnly = true)
    public List<CategoryCount> categories() {
        return productRepository.countByCategory().stream()
                .map(row -> new CategoryCount((String) row[0], ((Number) row[1]).longValue()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<String> brands(String category) {
        if (category == null || category.isBlank()) {
            return productRepository.findAllBrands();
        }
        return productRepository.findBrandsByCategory(category.trim());
    }
}
