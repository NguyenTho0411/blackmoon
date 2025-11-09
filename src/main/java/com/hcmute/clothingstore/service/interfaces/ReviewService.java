package com.hcmute.clothingstore.service.interfaces;

import com.hcmute.clothingstore.dto.request.ReviewDTO;
import com.hcmute.clothingstore.dto.response.PagninationResponse;
import com.hcmute.clothingstore.dto.response.ReviewResponse;
import com.hcmute.clothingstore.entity.Review;
import com.hcmute.clothingstore.entity.User;
import org.springframework.data.jpa.domain.Specification;

import java.awt.print.Pageable;

public interface ReviewService {

    PagninationResponse getReviews(Specification<Review> specification, Pageable pageable);


    ReviewResponse publishReview(ReviewDTO reviewDTO);

    void deleteReview(Long id);
    Long calculateUserReview(User user);

    Double calcualteTotalSpend(User user);

}
