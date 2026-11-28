package com.ecommerce.clickkart.service;

import com.ecommerce.clickkart.dto.ProductDto;
import com.ecommerce.clickkart.entity.Product;
import com.ecommerce.clickkart.entity.User;
import com.ecommerce.clickkart.entity.WishlistItem;
import com.ecommerce.clickkart.exception.ResourceNotFoundException;
import com.ecommerce.clickkart.repository.ProductRepository;
import com.ecommerce.clickkart.repository.WishlistRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WishlistService {

    private final WishlistRepository wishlistRepository;
    private final ProductRepository productRepository;

    public WishlistService(WishlistRepository wishlistRepository, ProductRepository productRepository) {
        this.wishlistRepository = wishlistRepository;
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public List<ProductDto> list(User user) {
        return build(user);
    }

    @Transactional
    public List<ProductDto> add(User user, Long productId) {
        if (wishlistRepository.findByUserIdAndProductId(user.getId(), productId).isEmpty()) {
            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new ResourceNotFoundException("Product " + productId + " not found"));
            wishlistRepository.save(new WishlistItem(user, product));
        }
        return build(user);
    }

    @Transactional
    public List<ProductDto> remove(User user, Long productId) {
        wishlistRepository.findByUserIdAndProductId(user.getId(), productId).ifPresent(wishlistRepository::delete);
        return build(user);
    }

    private List<ProductDto> build(User user) {
        return wishlistRepository.findByUserIdOrderByCreatedAtDesc(user.getId()).stream()
                .map(w -> Mapper.toDto(w.getProduct())).toList();
    }
}
