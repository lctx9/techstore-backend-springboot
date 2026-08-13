package com.lctx9.techstore.repository.promotion;

import com.lctx9.techstore.entity.promotion.FlashSale;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface FlashSaleRepository extends JpaRepository<FlashSale, Long> {
    
    @Query("SELECT fs FROM FlashSale fs WHERE fs.productVariant.id = :variantId " +
           "AND :now BETWEEN fs.startTime AND fs.endTime " +
           "AND fs.quantitySold < fs.quantityLimit")
    Optional<FlashSale> findActiveByVariantId(@Param("variantId") Long variantId, @Param("now") LocalDateTime now);

    @Query("SELECT fs FROM FlashSale fs WHERE :now BETWEEN fs.startTime AND fs.endTime")
    List<FlashSale> findAllActive(@Param("now") LocalDateTime now);
}
