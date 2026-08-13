package com.lctx9.techstore.repository.product;

import com.lctx9.techstore.entity.product.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    @Query("SELECT p FROM Product p WHERE p.id = :id AND p.deletedAt IS NULL")
    Optional<Product> findActiveById(@Param("id") Long id);

    @Query("SELECT p FROM Product p WHERE p.deletedAt IS NULL AND p.active = true")
    Page<Product> findAllActive(Pageable pageable);

    @Query("SELECT p FROM Product p WHERE p.deletedAt IS NULL " +
           "AND (:categoryId IS NULL OR p.category.id = :categoryId) " +
           "AND (:brandId IS NULL OR p.brand.id = :brandId) " +
           "AND (:search IS NULL OR LOWER(CAST(p.name AS String)) LIKE LOWER(CONCAT('%', CAST(:search AS String), '%')))")
    Page<Product> searchProducts(
            @Param("categoryId") Long categoryId,
            @Param("brandId") Long brandId,
            @Param("search") String search,
            Pageable pageable
    );
    
    @Query("SELECT p FROM Product p WHERE p.deletedAt IS NULL AND p.active = true " +
           "AND p.id != :productId " +
           "AND (p.category.id = :categoryId OR p.brand.id = :brandId)")
    List<Product> findSimilarProducts(
            @Param("productId") Long productId,
            @Param("categoryId") Long categoryId,
            @Param("brandId") Long brandId,
            Pageable pageable
    );

    @Query(value = "SELECT p.* FROM products p " +
           "JOIN product_variants pv ON pv.product_id = p.id " +
           "WHERE p.deleted_at IS NULL AND p.is_active = true AND pv.id IN (" +
           "  SELECT oi_other.variant_id FROM order_items oi_target " +
           "  JOIN order_items oi_other ON oi_target.order_id = oi_other.order_id " +
           "  JOIN product_variants pv_target ON oi_target.variant_id = pv_target.id " +
           "  WHERE pv_target.product_id = :productId AND pv_target.product_id != pv.product_id" +
           ") " +
           "GROUP BY p.id " +
           "ORDER BY COUNT(p.id) DESC", nativeQuery = true)
    List<Product> findFrequentlyBoughtTogether(@Param("productId") Long productId, Pageable pageable);
    
    // For admin to list everything (including soft deleted or inactive ones)
    Page<Product> findAll(Pageable pageable);
}
