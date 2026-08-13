package com.lctx9.techstore.service;

import com.lctx9.techstore.dto.request.review.ReviewRequest;
import com.lctx9.techstore.dto.response.review.ReviewResponse;
import com.lctx9.techstore.entity.product.Product;
import com.lctx9.techstore.entity.review.Review;
import com.lctx9.techstore.entity.user.User;
import com.lctx9.techstore.exception.BadRequestException;
import com.lctx9.techstore.repository.order.OrderRepository;
import com.lctx9.techstore.repository.product.ProductRepository;
import com.lctx9.techstore.repository.review.ReviewRepository;
import com.lctx9.techstore.service.review.impl.ReviewServiceImpl;
import com.lctx9.techstore.service.user.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    @Mock
    private ReviewRepository reviewRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private UserService userService;

    @InjectMocks
    private ReviewServiceImpl reviewService;

    private ReviewRequest reviewRequest;

    @BeforeEach
    void setUp() {
        reviewRequest = ReviewRequest.builder()
                .rating(5)
                .comment("Excellent product!")
                .build();
    }

    @Test
    void addReview_Success_WhenUserHasPurchasedProduct() {
        // Arrange
        String email = "customer@example.com";
        Long productId = 1L;
        Product product = new Product();
        product.setId(productId);
        User user = new User();
        user.setEmail(email);

        when(productRepository.findActiveById(productId)).thenReturn(Optional.of(product));
        when(orderRepository.hasPurchasedProduct(email, productId)).thenReturn(true);
        when(userService.getUserByEmail(email)).thenReturn(user);

        Review savedReview = Review.builder()
                .product(product)
                .user(user)
                .rating(reviewRequest.getRating())
                .comment(reviewRequest.getComment())
                .build();
        savedReview.setId(10L);

        when(reviewRepository.save(any(Review.class))).thenReturn(savedReview);

        // Act
        ReviewResponse response = reviewService.addReview(email, productId, reviewRequest);

        // Assert
        assertNotNull(response);
        assertEquals(10L, response.getId());
        assertEquals(productId, response.getProductId());
        assertEquals(email, response.getUserEmail());
        assertEquals(5, response.getRating());
        assertEquals("Excellent product!", response.getComment());

        verify(reviewRepository, times(1)).save(any(Review.class));
    }

    @Test
    void addReview_ThrowsBadRequestException_WhenUserHasNotPurchasedProduct() {
        // Arrange
        String email = "customer@example.com";
        Long productId = 1L;
        Product product = new Product();
        product.setId(productId);

        when(productRepository.findActiveById(productId)).thenReturn(Optional.of(product));
        when(orderRepository.hasPurchasedProduct(email, productId)).thenReturn(false);

        // Act & Assert
        assertThrows(BadRequestException.class, () -> reviewService.addReview(email, productId, reviewRequest));
        verify(reviewRepository, never()).save(any(Review.class));
    }
}
