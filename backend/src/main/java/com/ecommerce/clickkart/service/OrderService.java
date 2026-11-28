package com.ecommerce.clickkart.service;

import com.ecommerce.clickkart.dto.OrderDto;
import com.ecommerce.clickkart.dto.OrderRequest;
import com.ecommerce.clickkart.entity.CartItem;
import com.ecommerce.clickkart.entity.Order;
import com.ecommerce.clickkart.entity.OrderItem;
import com.ecommerce.clickkart.entity.OrderStatus;
import com.ecommerce.clickkart.entity.Product;
import com.ecommerce.clickkart.entity.User;
import com.ecommerce.clickkart.exception.BadRequestException;
import com.ecommerce.clickkart.exception.ResourceNotFoundException;
import com.ecommerce.clickkart.repository.CartItemRepository;
import com.ecommerce.clickkart.repository.OrderRepository;
import com.ecommerce.clickkart.repository.ProductRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;

    public OrderService(OrderRepository orderRepository, CartItemRepository cartItemRepository,
                        ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
    }

    /**
     * Turns the user's cart into an order in ONE transaction: checks stock, reduces stock,
     * snapshots prices and empties the cart. Payment is simulated - no payment data is handled.
     * Prices always come from the database, never from the client.
     */
    @Transactional
    public OrderDto place(User user, OrderRequest req) {
        List<CartItem> cart = cartItemRepository.findByUserIdOrderByIdAsc(user.getId());
        if (cart.isEmpty()) {
            throw new BadRequestException("Your cart is empty");
        }

        Order order = new Order();
        order.setUser(user);
        order.setShippingName(req.shippingName().trim());
        order.setPhone(req.phone());
        order.setAddress(req.address().trim());
        order.setPaymentMethod(req.paymentMethod());

        BigDecimal subtotal = BigDecimal.ZERO;
        for (CartItem ci : cart) {
            Product p = ci.getProduct();
            if (p.getStock() < ci.getQuantity()) {
                throw new BadRequestException(p.getStock() <= 0
                        ? p.getName() + " is out of stock"
                        : "Only " + p.getStock() + " left in stock for " + p.getName());
            }
            p.setStock(p.getStock() - ci.getQuantity());
            productRepository.save(p);
            order.addItem(new OrderItem(p.getId(), p.getName(), p.getImageUrl(), p.getPrice(), ci.getQuantity()));
            subtotal = subtotal.add(p.getPrice().multiply(BigDecimal.valueOf(ci.getQuantity())));
        }
        BigDecimal shipping = Pricing.shipping(subtotal);
        order.setSubtotal(subtotal);
        order.setShippingFee(shipping);
        order.setTotal(subtotal.add(shipping));

        Order saved = orderRepository.save(order);
        cartItemRepository.deleteByUserId(user.getId());
        return Mapper.toDto(saved);
    }

    @Transactional(readOnly = true)
    public List<OrderDto> listMine(User user) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(user.getId()).stream().map(Mapper::toDto).toList();
    }

    @Transactional(readOnly = true)
    public OrderDto getMine(User user, Long id) {
        return Mapper.toDto(findMine(user, id));
    }

    @Transactional
    public OrderDto cancelMine(User user, Long id) {
        Order order = findMine(user, id);
        if (order.getStatus() != OrderStatus.PLACED) {
            throw new BadRequestException("Only orders that are still 'PLACED' can be cancelled");
        }
        cancelAndRestock(order);
        return Mapper.toDto(orderRepository.save(order));
    }

    @Transactional(readOnly = true)
    public List<OrderDto> listAll() {
        return orderRepository.findAllByOrderByCreatedAtDesc().stream().map(Mapper::toDto).toList();
    }

    @Transactional
    public OrderDto updateStatus(Long id, OrderStatus status) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order " + id + " not found"));
        if (order.getStatus() == OrderStatus.CANCELLED && status != OrderStatus.CANCELLED) {
            throw new BadRequestException("A cancelled order cannot be reopened");
        }
        if (status == OrderStatus.CANCELLED && order.getStatus() != OrderStatus.CANCELLED) {
            cancelAndRestock(order);
        } else {
            order.setStatus(status);
        }
        return Mapper.toDto(orderRepository.save(order));
    }

    private Order findMine(User user, Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order " + id + " not found"));
        // Someone else's order looks exactly like a missing one.
        if (!order.getUser().getId().equals(user.getId())) {
            throw new ResourceNotFoundException("Order " + id + " not found");
        }
        return order;
    }

    private void cancelAndRestock(Order order) {
        for (OrderItem item : order.getItems()) {
            productRepository.findById(item.getProductId()).ifPresent(p -> {
                p.setStock(p.getStock() + item.getQuantity());
                productRepository.save(p);
            });
        }
        order.setStatus(OrderStatus.CANCELLED);
    }
}
