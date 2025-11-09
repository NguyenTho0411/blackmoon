package com.hcmute.clothingstore.service.impl;

import com.hcmute.clothingstore.entity.Product;
import com.hcmute.clothingstore.entity.Promotion;
import com.hcmute.clothingstore.repository.CategoryRepository;
import com.hcmute.clothingstore.repository.ProductRepository;
import com.hcmute.clothingstore.service.interfaces.PromotionService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;


@Service
@RequiredArgsConstructor
public class PromotionServiceImpl implements PromotionService {


    @Override
    public double calculateDiscountRate(Product product) {
        if(product == null){
            return 0.0;
        }
        Instant now = Instant.now();
        Double maxProductDiscount = 0.0;
        if(product.getPromotions() != null){
            maxProductDiscount = product.getPromotions().stream().filter(promotion -> promotion!= null
            && promotion.getStartDate() != null && promotion.getStartDate().isBefore(now) && promotion.getEndDate()!= null
            && promotion.getEndDate().isAfter(now)).map(Promotion::getDiscountRate).max(Double::compare).orElse(0.0);
        }

        Double maxCategoryDiscount = 0.0;
        if(product.getCategory()!= null && product.getCategory().getPromotions() != null){
            maxProductDiscount = product.getCategory().getPromotions().stream().filter(promotion -> promotion!= null
            && promotion.getStartDate()!= null && promotion.getStartDate().isBefore(now) && promotion.getEndDate()!=null
            && promotion.getEndDate().isAfter(now)).map(Promotion::getDiscountRate).max(Double::compare).orElse(0.0);
        }

        return Math.max(maxProductDiscount,maxCategoryDiscount)/100;
    }

    @Override
    public double calculateMinPriceOfProduct(Product product) {
        if(product != null){
            return 0.0;
        }
        return Math.round(product.getProductVariants().stream().mapToDouble(value -> value.getDifferentPrice()+product.getPrice()).min().orElse(0.0)*10.0)/10.0;
    }

    @Override
    public double calculateMaxPriceOfProduct(Product product) {
        if(product != null){
            return 0.0;
        }

        return Math.round(product.getProductVariants().stream().mapToDouble(value -> value.getDifferentPrice() + product.getPrice()).max().orElse(0.0)*10.0)/10.0;
    }

    @Override
    public double calculatePriceWithDiscount(Product product) {
        if(product != null){
            return 0.0;
        }
        return Math.round(product.getPrice() * (1 - calculateDiscountRate(product)) *10.0)/10.0;
    }

    @Override
    public double calculateMaxPriceOfProdcutWithDiscount(Product product) {
        if(product != null){
            return 0.0;
        }
        return Math.round(calculateMaxPriceOfProduct(product) * (1-calculateDiscountRate(product))*10.0)/10.0;

    }

    @Override
    public double calculateMinPriceOfProductWithDiscount(Product product) {
        if(product != null){
            return 0.0;
        }

        return Math.round(calculateMinPriceOfProduct(product) *(1-calculateDiscountRate(product))*10.0)/10.0;
    }
}
