package com.ecommerce.clickkart.service;

import com.ecommerce.clickkart.dto.CartDto;
import com.ecommerce.clickkart.dto.CartItemDto;
import com.ecommerce.clickkart.entity.CartItem;
import com.ecommerce.clickkart.entity.Product;
import com.ecommerce.clickkart.entity.User;
import com.ecommerce.clickkart.exception.BadRequestException;
import com.ecommerce.clickkart.exception.ResourceNotFoundException;
import com.ecommerce.clickkart.repository.CartItemRepository;
import com.ecommerce.clickkart.repository.ProductRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;

    public CartService(CartItemRepository cartItemRepository, ProductRepository productRepository) {
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public CartDto get(User user) {
        return build(user);
    }

    @Transactional
    public CartDto add(User user, Long productId, int quantity) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product " + productId + " not found"));
        CartItem item = cartItemRepository.findByUserIdAndProductId(user.getId(), productId).orElse(null);
        int newQty = (item == null ? 0 : item.getQuantity()) + quantity;
        checkStock(product, newQty);
        if (item == null) {
            cartItemRepository.save(new CartItem(user, product, newQty));
        } else {
            item.setQuantity(newQty);
            cartItemRepository.save(item);
        }
        return build(user);
    }

    @Transactional
    public CartDto setQuantity(User user, Long productId, int quantity) {
        CartItem item = cartItemRepository.findByUserIdAndProductId(user.getId(), productId)
                .orElseThrow(() -> new ResourceNotFoundException("Item is not in your cart"));
        if (quantity <= 0) {
            cartItemRepository.delete(item);
        } else {
            checkStock(item.getProduct(), quantity);
            item.setQuantity(quantity);
            cartItemRepository.save(item);
        }
        return build(user);
    }

    @Transactional
    public CartDto remove(User user, Long productId) {
        cartItemRepository.findByUserIdAndProductId(user.getId(), productId).ifPresent(cartItemRepository::delete);
        return build(user);
    }

    @Transactional
    public CartDto clear(User user) {
        cartItemRepository.deleteByUserId(user.getId());
        return build(user);
    }

    private void checkStock(Product product, int wanted) {
        if (product.getStock() <= 0) {
            throw new BadRequestException(product.getName() + " is out of stock");
        }
        if (wanted > product.getStock()) {
            throw new BadRequestException("Only " + product.getStock() + " left in stock for " + product.getName());
        }
    }

    private CartDto build(User user) {
        List<CartItem> rows = cartItemRepository.findByUserIdOrderByIdAsc(user.getId());
        List<CartItemDto> items = rows.stream()
                .map(r -> new CartItemDto(Mapper.toDto(r.getProduct()), r.getQuantity(),
                        r.getProduct().getPrice().multiply(BigDecimal.valueOf(r.getQuantity()))))
                .toList();
        int totalItems = rows.stream().mapToInt(CartItem::getQuantity).sum();
        BigDecimal subtotal = items.stream().map(CartItemDto::lineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal shipping = Pricing.shipping(subtotal);
        return new CartDto(items, totalItems, subtotal, shipping, subtotal.add(shipping));
    }
}
