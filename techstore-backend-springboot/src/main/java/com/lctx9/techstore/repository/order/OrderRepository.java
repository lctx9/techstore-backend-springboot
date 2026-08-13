package com.lctx9.techstore.repository.order;

import com.lctx9.techstore.entity.order.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    Page<Order> findByUserId(Long userId, Pageable pageable);
    Page<Order> findByUserEmail(String email, Pageable pageable);
    Optional<Order> findByIdAndUserEmail(Long id, String email);

    @Query("SELECT COUNT(o) > 0 FROM Order o JOIN o.items i " +
           "WHERE o.user.email = :email AND o.status = com.lctx9.techstore.entity.order.OrderStatus.DELIVERED AND i.productVariant.product.id = :productId")
    boolean hasPurchasedProduct(@Param("email") String email, @Param("productId") Long productId);
}
