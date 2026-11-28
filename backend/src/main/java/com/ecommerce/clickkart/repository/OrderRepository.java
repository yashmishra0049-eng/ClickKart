package com.ecommerce.clickkart.repository;

import com.ecommerce.clickkart.entity.Order;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<Order> findAllByOrderByCreatedAtDesc();

    @Query("select coalesce(sum(o.total), 0) from CustomerOrder o "
            + "where o.status <> com.ecommerce.clickkart.entity.OrderStatus.CANCELLED")
    BigDecimal totalRevenue();
}
