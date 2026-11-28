package com.ecommerce.clickkart.controller;

import com.ecommerce.clickkart.dto.CategoryCount;
import com.ecommerce.clickkart.dto.PageResponse;
import com.ecommerce.clickkart.dto.ProductDto;
import com.ecommerce.clickkart.dto.ProductRequest;
import com.ecommerce.clickkart.dto.ReviewDto;
import com.ecommerce.clickkart.dto.ReviewRequest;
import com.ecommerce.clickkart.service.CurrentUserService;
import com.ecommerce.clickkart.service.ProductService;
import com.ecommerce.clickkart.service.ReviewService;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ProductController {

    private final ProductService productService;
    private final ReviewService reviewService;
    private final CurrentUserService currentUser;

    public ProductController(ProductService productService, ReviewService reviewService,
                             CurrentUserService currentUser) {
        this.productService = productService;
        this.reviewService = reviewService;
        this.currentUser = currentUser;
    }

    @GetMapping("/products")
    public PageResponse<ProductDto> search(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Double minRating,
            @RequestParam(required = false) Boolean inStock,
            @RequestParam(defaultValue = "featured") String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        return productService.search(q, category, brand, minPrice, maxPrice, minRating, inStock, sort, page, size);
    }

    @GetMapping("/products/{id}")
    public ProductDto get(@PathVariable Long id) {
        return productService.get(id);
    }

    @GetMapping("/categories")
    public List<CategoryCount> categories() {
        return productService.categories();
    }

    @GetMapping("/brands")
    public List<String> brands(@RequestParam(required = false) String category) {
        return productService.brands(category);
    }

    @PostMapping("/products")
    @ResponseStatus(HttpStatus.CREATED)
    public ProductDto create(@Valid @RequestBody ProductRequest request) {
        return productService.create(request);
    }

    @PutMapping("/products/{id}")
    public ProductDto update(@PathVariable Long id, @Valid @RequestBody ProductRequest request) {
        return productService.update(id, request);
    }

    @DeleteMapping("/products/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        productService.delete(id);
    }

    @GetMapping("/products/{id}/reviews")
    public List<ReviewDto> reviews(@PathVariable Long id) {
        return reviewService.list(id);
    }

    @PostMapping("/products/{id}/reviews")
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewDto addReview(@PathVariable Long id, @Valid @RequestBody ReviewRequest request,
                               Authentication auth) {
        return reviewService.addOrUpdate(currentUser.require(auth), id, request);
    }
}
