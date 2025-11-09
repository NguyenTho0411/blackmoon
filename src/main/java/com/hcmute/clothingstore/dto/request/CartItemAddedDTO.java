package com.hcmute.clothingstore.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
@AllArgsConstructor
public class CartItemAddedDTO {

    @NotNull(message = "Product Variants is not null!")
    private Long productVariantId;


    @NotNull(message = "Quantity is not null")
    @Min(value = 1,message = "The minimum value is 1")
    private Integer quantity;
}
