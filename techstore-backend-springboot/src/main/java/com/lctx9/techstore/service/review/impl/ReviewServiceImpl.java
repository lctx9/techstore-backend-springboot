package com.lctx9.techstore.service.review.impl;

import com.lctx9.techstore.dto.request.review.ReviewRequest;
import com.lctx9.techstore.dto.response.review.ReviewResponse;
import com.lctx9.techstore.entity.product.Product;
import com.lctx9.techstore.entity.review.Review;
import com.lctx9.techstore.entity.user.User;
import com.lctx9.techstore.exception.BadRequestException;
import com.lctx9.techstore.exception.ResourceNotFoundException;
import com.lctx9.techstore.repository.order.OrderRepository;
import com.lctx9.techstore.repository.product.ProductRepository;
import com.lctx9.techstore.repository.review.ReviewRepository;
import com.lctx9.techstore.service.review.ReviewService;
import com.lctx9.techstore.service.user.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final UserService userService;

    public ReviewServiceImpl(
            ReviewRepository reviewRepository,
            ProductRepository productRepository,
            OrderRepository orderRepository,
            UserService userService) {
        this.reviewRepository = reviewRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.userService = userService;
    }

    @Override
    @Transactional
    public ReviewResponse addReview(String email, Long productId, ReviewRequest request) {
        Product product = productRepository.findActiveById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        boolean hasPurchased = orderRepository.hasPurchasedProduct(email, productId);
        if (!hasPurchased) {
            throw new BadRequestException("You can only review products you have purchased and received.");
        }

        User user = userService.getUserByEmail(email);

        Review review = Review.builder()
                .product(product)
                .user(user)
                .rating(request.getRating())
                .comment(request.getComment())
                .build();

        Review saved = reviewRepository.save(review);
        return mapToReviewResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReviewResponse> getProductReviews(Long productId, Pageable pageable) {
        if (!productRepository.existsById(productId)) {
            throw new ResourceNotFoundException("Product not found");
        }
        return reviewRepository.findByProductId(productId, pageable).map(this::mapToReviewResponse);
    }

    private ReviewResponse mapToReviewResponse(Review review) {
        if (review == null) return null;
        return ReviewResponse.builder()
                .id(review.getId())
                .productId(review.getProduct().getId())
                .userEmail(review.getUser().getEmail())
                .rating(review.getRating())
                .comment(review.getComment())
                .createdAt(review.getCreatedAt())
                .updatedAt(review.getUpdatedAt())
                .build();
    }
}
