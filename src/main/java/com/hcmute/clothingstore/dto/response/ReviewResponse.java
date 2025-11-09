package com.hcmute.clothingstore.dto.response;


import com.hcmute.clothingstore.dto.request.UserDTO;
import com.hcmute.clothingstore.enumerated.EColor;
import com.hcmute.clothingstore.enumerated.ESize;
import lombok.Builder;
import lombok.Data;

import java.awt.*;
import java.time.Instant;
import java.util.List;

@Data
@Builder
public class ReviewResponse {


    private Long reviewId;

    private String description;

    private Double rating;

    private List<String> imageUrl;

    private String videoUrls;

    private Instant createdAt;

    private boolean isPublished;

    private UserReviewDTO userDTO;

    private ProductVariantDTO productVariantDTO;

    private String orderCode;


    @Builder
    @Data
    public static  class UserReviewDTO{
        private Long id;

        private String firstName;


        private String lastName;

        private String email;

        private String phoneNumber;

        private Double totalSpend;

        private Long totalReview;
    }


    @Data
    @Builder
    public static class ProductVariantDTO{
        private Long id;

        private String productName;

        private EColor color;

        private ESize size;

        private Double price;

        private String imageUrl;
    }
}
