package com.hcmute.clothingstore.dto.request;


import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class ReviewDTO {

    @NotNull(message = "Review id must be not null")
    private Long reviewId;


    private Boolean isPublished;


}
