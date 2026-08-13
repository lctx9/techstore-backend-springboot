package com.lctx9.techstore.service.review;

import com.lctx9.techstore.dto.request.review.ReviewRequest;
import com.lctx9.techstore.dto.response.review.ReviewResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ReviewService {
    ReviewResponse addReview(String email, Long productId, ReviewRequest request);
    Page<ReviewResponse> getProductReviews(Long productId, Pageable pageable);
}
