package com.hcmute.clothingstore.service.impl;

import com.hcmute.clothingstore.dto.request.ReviewDTO;
import com.hcmute.clothingstore.dto.response.PagninationResponse;
import com.hcmute.clothingstore.dto.response.ReviewResponse;
import com.hcmute.clothingstore.entity.CustomerAccount;
import com.hcmute.clothingstore.entity.Order;
import com.hcmute.clothingstore.entity.Review;
import com.hcmute.clothingstore.entity.User;
import com.hcmute.clothingstore.enumerated.EOrderStatus;
import com.hcmute.clothingstore.enumerated.PaymentStatus;
import com.hcmute.clothingstore.exception.ResourceNotFoundException;
import com.hcmute.clothingstore.repository.ReviewRepository;
import com.hcmute.clothingstore.service.interfaces.ReviewService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.awt.print.Pageable;


@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {


    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public PagninationResponse getReviews(Specification<Review> specification, Pageable pageable) {
        return null;
    }

    @Override
    public ReviewResponse publishReview(ReviewDTO reviewDTO) {
        Long id =reviewDTO.getReviewId();
        Review review = reviewRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Review","Id",id));
        review.setPublished(reviewDTO.getIsPublished());
        reviewRepository.save(review);
        return modelMapper.map(review,ReviewResponse.class);
    }

    @Override
    public void deleteReview(Long id) {
        Review review = reviewRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Review","id",id));
    reviewRepository.delete(review);
    }

    @Override
    public Long calculateUserReview(User user) {
        CustomerAccount customerAccount = user.getCustomerAccount();
        return customerAccount.getReview().stream().filter(item -> item.isPublished()).count();
    }

    @Override
    public Double calcualteTotalSpend(User user) {
        CustomerAccount customerAccount = new CustomerAccount();
        return customerAccount.getOrders().stream().filter(order -> order.getOrderStatus() == EOrderStatus.DELIVERED  && order.getPaymentStatus() == PaymentStatus.SUCCESS).mapToDouble(Order::getFinalTotal).sum();
    }
}
