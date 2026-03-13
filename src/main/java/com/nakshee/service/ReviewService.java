package com.nakshee.service;

import com.nakshee.model.*;
import com.nakshee.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ProductService productService;

    public Review addReview(User user, Product product, int rating, String title, String comment) {
        if (reviewRepository.existsByProductAndUser(product, user)) {
            throw new RuntimeException("You have already reviewed this product");
        }
        Review review = Review.builder()
                .user(user).product(product)
                .rating(rating).title(title).comment(comment)
                .approved(true).build();
        Review saved = reviewRepository.save(review);
        List<Review> all = reviewRepository.findByProductAndApprovedTrue(product);
        productService.updateAverageRating(product, all);
        return saved;
    }

    public List<Review> getByProduct(Product product) {
        return reviewRepository.findByProductAndApprovedTrue(product);
    }
}
