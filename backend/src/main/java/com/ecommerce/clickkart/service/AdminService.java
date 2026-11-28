package com.ecommerce.clickkart.service;

import com.ecommerce.clickkart.dto.StatsDto;
import com.ecommerce.clickkart.repository.OrderRepository;
import com.ecommerce.clickkart.repository.ProductRepository;
import com.ecommerce.clickkart.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminService {

    private static final int LOW_STOCK_LIMIT = 5;

    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    public AdminService(ProductRepository productRepository, UserRepository userRepository,
                        OrderRepository orderRepository) {
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
    }

    @Transactional(readOnly = true)
    public StatsDto stats() {
        return new StatsDto(productRepository.count(), userRepository.count(), orderRepository.count(),
                orderRepository.totalRevenue(), productRepository.countByStockLessThanEqual(LOW_STOCK_LIMIT));
    }
}
