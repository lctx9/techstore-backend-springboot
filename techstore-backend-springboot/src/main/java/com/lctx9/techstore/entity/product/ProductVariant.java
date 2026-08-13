package com.lctx9.techstore.entity.product;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.lctx9.techstore.entity.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "product_variants")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductVariant extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    @JsonIgnore
    private Product product;

    @Column(nullable = false, unique = true)
    private String sku;

    @Column(name = "attributes_json", columnDefinition = "TEXT")
    private String attributesJson; // e.g. {"color": "black", "storage": "256GB"}

    @Column(nullable = false)
    private BigDecimal price;
}
