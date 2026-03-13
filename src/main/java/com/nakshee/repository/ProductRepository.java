package com.nakshee.repository;

import com.nakshee.model.Product;
import com.nakshee.model.Category;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.util.*;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    Page<Product> findByCategoryAndActiveTrue(Category category, Pageable pageable);

    Page<Product> findByActiveTrue(Pageable pageable);

    List<Product> findByFeaturedTrueAndActiveTrue();

    List<Product> findByNewArrivalTrueAndActiveTrue();

    List<Product> findByOnSaleTrueAndActiveTrue();

    Optional<Product> findBySlug(String slug);

    @Query("SELECT p FROM Product p WHERE p.active = true AND " +
           "(LOWER(p.name) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
           "LOWER(p.description) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
           "LOWER(p.color) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
           "LOWER(p.fabric) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
           "LOWER(p.category.name) LIKE LOWER(CONCAT('%', :q, '%')))")
    Page<Product> search(@Param("q") String query, Pageable pageable);

    @Query("SELECT p FROM Product p WHERE p.active = true " +
           "AND p.category = :category " +
           "AND (:minPrice IS NULL OR p.price >= :minPrice) " +
           "AND (:maxPrice IS NULL OR p.price <= :maxPrice)")
    Page<Product> findByCategoryWithFilters(
            @Param("category") Category category,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            Pageable pageable);

    List<Product> findTop8ByCategoryAndActiveTrue(Category category);

    @Query("SELECT p FROM Product p WHERE p.active = true AND p.id != :id AND p.category = :category ORDER BY p.createdAt DESC")
    List<Product> findRelatedProducts(@Param("id") Long id, @Param("category") Category category, Pageable pageable);
}
