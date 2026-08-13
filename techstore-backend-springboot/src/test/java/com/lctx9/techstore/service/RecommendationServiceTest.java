package com.lctx9.techstore.service;

import com.lctx9.techstore.dto.response.product.ProductResponse;
import com.lctx9.techstore.entity.order.Order;
import com.lctx9.techstore.entity.order.OrderItem;
import com.lctx9.techstore.entity.product.Brand;
import com.lctx9.techstore.entity.product.Category;
import com.lctx9.techstore.entity.product.Product;
import com.lctx9.techstore.entity.product.ProductVariant;
import com.lctx9.techstore.entity.user.User;
import com.lctx9.techstore.repository.product.BrandRepository;
import com.lctx9.techstore.repository.product.CategoryRepository;
import com.lctx9.techstore.repository.order.OrderRepository;
import com.lctx9.techstore.repository.product.ProductRepository;
import com.lctx9.techstore.repository.product.ProductVariantRepository;
import com.lctx9.techstore.repository.user.UserRepository;
import com.lctx9.techstore.service.recommendation.RecommendationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class RecommendationServiceTest {

    @Autowired
    private RecommendationService recommendationService;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductVariantRepository variantRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private BrandRepository brandRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OrderRepository orderRepository;

    private Product productA;
    private Product productB;
    private Product productC;

    @BeforeEach
    void setUp() {
        Category category = categoryRepository.save(Category.builder()
                .name("LaptopsForRecTest")
                .slug("laptops-for-rec-test")
                .build());

        Brand brand = brandRepository.save(Brand.builder()
                .name("AppleForRecTest")
                .build());

        productA = productRepository.save(Product.builder()
                .name("MacBook Pro 14 Rec")
                .basePrice(BigDecimal.valueOf(1999))
                .category(category)
                .brand(brand)
                .active(true)
                .build());

        productB = productRepository.save(Product.builder()
                .name("MacBook Air 13 Rec")
                .basePrice(BigDecimal.valueOf(1099))
                .category(category)
                .brand(brand)
                .active(true)
                .build());

        productC = productRepository.save(Product.builder()
                .name("iPad Pro Rec")
                .basePrice(BigDecimal.valueOf(799))
                .category(category)
                .brand(brand)
                .active(true)
                .build());

        ProductVariant varA = variantRepository.save(ProductVariant.builder()
                .product(productA)
                .sku("MBP14-REC")
                .price(BigDecimal.valueOf(1999))
                .build());

        ProductVariant varB = variantRepository.save(ProductVariant.builder()
                .product(productB)
                .sku("MBA13-REC")
                .price(BigDecimal.valueOf(1099))
                .build());

        ProductVariant varC = variantRepository.save(ProductVariant.builder()
                .product(productC)
                .sku("IPAD-REC")
                .price(BigDecimal.valueOf(799))
                .build());

        User user = userRepository.save(User.builder()
                .email("buyer_rec@techstore.com")
                .password("password")
                .role(com.lctx9.techstore.entity.user.Role.CUSTOMER)
                .active(true)
                .build());

        Order order = Order.builder()
                .user(user)
                .shippingAddress("123 Street")
                .status(com.lctx9.techstore.entity.order.OrderStatus.CONFIRMED)
                .totalAmount(BigDecimal.valueOf(3098))
                .build();

        OrderItem item1 = OrderItem.builder()
                .order(order)
                .productVariant(varA)
                .quantity(1)
                .price(BigDecimal.valueOf(1999))
                .build();

        OrderItem item2 = OrderItem.builder()
                .order(order)
                .productVariant(varB)
                .quantity(1)
                .price(BigDecimal.valueOf(1099))
                .build();

        order.setItems(List.of(item1, item2));
        orderRepository.save(order);
    }

    @Test
    void getSimilarProducts_ReturnsSimilarProducts() {
        List<ProductResponse> recommendations = recommendationService.getSimilarProducts(productA.getId(), 5);
        assertNotNull(recommendations);
        assertFalse(recommendations.isEmpty());
        assertTrue(recommendations.stream().anyMatch(p -> p.getId().equals(productB.getId())));
        assertTrue(recommendations.stream().anyMatch(p -> p.getId().equals(productC.getId())));
        assertFalse(recommendations.stream().anyMatch(p -> p.getId().equals(productA.getId())));
    }

    @Test
    void getFrequentlyBoughtTogether_ReturnsBoughtTogetherProducts() {
        List<ProductResponse> recommendations = recommendationService.getFrequentlyBoughtTogether(productA.getId(), 5);
        assertNotNull(recommendations);
        assertEquals(1, recommendations.size());
        assertEquals(productB.getId(), recommendations.getFirst().getId());
    }
}
