package com.ecommerce.clickkart.service;

import com.ecommerce.clickkart.dto.ReviewDto;
import com.ecommerce.clickkart.dto.ReviewRequest;
import com.ecommerce.clickkart.entity.Product;
import com.ecommerce.clickkart.entity.Review;
import com.ecommerce.clickkart.entity.User;
import com.ecommerce.clickkart.exception.ResourceNotFoundException;
import com.ecommerce.clickkart.repository.ProductRepository;
import com.ecommerce.clickkart.repository.ReviewRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;

    public ReviewService(ReviewRepository reviewRepository, ProductRepository productRepository) {
        this.reviewRepository = reviewRepository;
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public List<ReviewDto> list(Long productId) {
        if (!productRepository.existsById(productId)) {
            throw new ResourceNotFoundException("Product " + productId + " not found");
        }
        return reviewRepository.findByProductIdOrderByCreatedAtDesc(productId).stream().map(Mapper::toDto).toList();
    }

    /** One review per user per product; posting again edits the existing review. */
    @Transactional
    public ReviewDto addOrUpdate(User user, Long productId, ReviewRequest req) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product " + productId + " not found"));
        String comment = req.comment() == null ? null : req.comment().trim();

        Optional<Review> existing = reviewRepository.findByUserIdAndProductId(user.getId(), productId);
        double total = product.getRatingAvg() * product.getRatingCount();
        Review review;
        if (existing.isPresent()) {
            review = existing.get();
            total = total - review.getRating() + req.rating();
            review.setRating(req.rating());
            review.setComment(comment);
            review.touch();
        } else {
            review = new Review(user, product, req.rating(), comment);
            total += req.rating();
            product.setRatingCount(product.getRatingCount() + 1);
        }
        int count = Math.max(product.getRatingCount(), 1);
        product.setRatingAvg(Math.round(total / count * 10.0) / 10.0);
        productRepository.save(product);
        return Mapper.toDto(reviewRepository.save(review));
    }
}
