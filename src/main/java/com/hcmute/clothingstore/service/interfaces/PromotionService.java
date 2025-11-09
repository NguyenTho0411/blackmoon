package com.hcmute.clothingstore.service.interfaces;

import com.hcmute.clothingstore.entity.Product;

public interface PromotionService {

    double calculateDiscountRate(Product product);

    double calculateMinPriceOfProduct(Product product);


    double calculateMaxPriceOfProduct(Product product);


    double calculatePriceWithDiscount(Product product);

    double calculateMaxPriceOfProdcutWithDiscount(Product product);


    double calculateMinPriceOfProductWithDiscount(Product product);
}
