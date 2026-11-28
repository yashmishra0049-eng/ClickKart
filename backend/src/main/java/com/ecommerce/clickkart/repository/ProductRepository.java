package com.ecommerce.clickkart.repository;

import com.ecommerce.clickkart.entity.Product;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {

    @Query("select p.category, count(p) from Product p group by p.category order by p.category")
    List<Object[]> countByCategory();

    @Query("select distinct p.brand from Product p where p.brand is not null order by p.brand")
    List<String> findAllBrands();

    @Query("select distinct p.brand from Product p where p.brand is not null and p.category = :category order by p.brand")
    List<String> findBrandsByCategory(@Param("category") String category);

    long countByStockLessThanEqual(int stock);
}
