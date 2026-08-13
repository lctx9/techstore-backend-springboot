package com.lctx9.techstore.entity.promotion;

import com.lctx9.techstore.entity.common.BaseEntity;
import com.lctx9.techstore.entity.product.ProductVariant;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "flash_sales")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FlashSale extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "variant_id", nullable = false)
    private ProductVariant productVariant;

    @Column(nullable = false)
    private BigDecimal flashPrice;

    @Column(nullable = false)
    private int quantityLimit;

    @Column(nullable = false)
    private int quantitySold;

    @Column(nullable = false)
    private LocalDateTime startTime;

    @Column(nullable = false)
    private LocalDateTime endTime;

    @Version
    private Long version;
}
